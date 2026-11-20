package ipca.healthcode.ulscare.ui.medication

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.ai.AiClient
import ipca.healthcode.ulscare.ai.MedicationAi
import ipca.healthcode.ulscare.ai.Topic
import ipca.healthcode.ulscare.models.CareLink
import ipca.healthcode.ulscare.models.Leaflet
import ipca.healthcode.ulscare.models.User
import ipca.healthcode.ulscare.models.UserProfile
import ipca.healthcode.ulscare.models.CarePermission
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.TAG
import ipca.healthcode.ulscare.registerIntake
import ipca.healthcode.ulscare.startOfToday
import ipca.healthcode.ulscare.userCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MedicationDetailViewState(
    val medication : Medication? = null,
    val todayIntakes : List<Intake> = emptyList(),
    val isOwner : Boolean = true,
    val canRegister : Boolean = true,
    val topics : List<Topic> = emptyList(),
    val explanationNote : String? = null,
    val isExplaining : Boolean = false,
    val isLoading : Boolean = false,
    val error : String? = null
)

class MedicationDetailViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MedicationDetailViewState())
    val uiState : StateFlow<MedicationDetailViewState> = _uiState.asStateFlow()

    private var patientId : String? = null
    private var medicationId : String? = null

    fun fetchMedication(patientId : String, medicationId : String) {
        val currentUser = Firebase.auth.currentUser ?: return
        this.patientId = patientId
        this.medicationId = medicationId
        val isOwner = currentUser.uid == patientId
        _uiState.value = _uiState.value.copy(
            isOwner = isOwner,
            canRegister = isOwner,
            isLoading = true,
            error = null
        )

        userCollection(patientId, "medications")
            .document(medicationId)
            .addSnapshotListener { value, e ->
                if (e != null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.localizedMessage)
                    return@addSnapshotListener
                }
                val medication = value?.toObject(Medication::class.java)
                medication?.id = value!!.id
                _uiState.value = _uiState.value.copy(medication = medication, isLoading = false)
            }

        userCollection(patientId, "intakes")
            .whereEqualTo("medicationId", medicationId)
            .whereGreaterThanOrEqualTo("registeredAt", startOfToday())
            .addSnapshotListener { value, e ->
                if (e != null) return@addSnapshotListener
                val intakes = ArrayList<Intake>()
                for (doc in value!!) {
                    val intake = doc.toObject(Intake::class.java)
                    intake.id = doc.id
                    intakes.add(intake)
                }
                _uiState.value = _uiState.value.copy(todayIntakes = intakes)
            }

        // O cuidador só regista tomas se o utente lhe deu essa permissão.
        if (!isOwner) {
            val email = currentUser.email ?: return
            Firebase.firestore.collection("careLinks")
                .document(CareLink.documentId(patientId, email))
                .get()
                .addOnSuccessListener { doc ->
                    val link = doc.toObject(CareLink::class.java)
                    _uiState.value = _uiState.value.copy(
                        canRegister = link?.can(CarePermission.REGISTAR_TOMAS) == true
                    )
                }
        }
    }

    fun register(time : String, status : IntakeStatus) {
        val medication = _uiState.value.medication ?: return
        if (!_uiState.value.canRegister) return
        registerIntake(
            patientId = patientId!!,
            medicationId = medicationId!!,
            medicationName = medication.name ?: "",
            time = time,
            status = status
        )
    }

    // "Deixei de tomar" não apaga: o plano passa a TERMINADO e fica no histórico.
    fun stop() {
        if (!_uiState.value.isOwner) return
        userCollection(patientId!!, "medications")
            .document(medicationId!!)
            .update("status", MedicationStatus.TERMINADO.name)
    }

    // "Explicar a minha medicação" sem chat (RAG):
    // 1) vai buscar o texto validado do folheto à coleção "leaflets" (Infarmed / Infomed);
    // 2) o servidor de IA (MedGemma) só o reescreve em linguagem simples para o perfil ativo;
    // 3) sem servidor ou sem rede, mostra o texto validado tal como está.
    // Ao servidor só vai o folheto (público): nunca o nome nem outros dados da pessoa.
    fun explain() {
        val medication = _uiState.value.medication ?: return
        val currentUser = Firebase.auth.currentUser ?: return
        _uiState.value = _uiState.value.copy(isExplaining = true, topics = emptyList(), explanationNote = null)

        val key = (medication.activeIngredient ?: medication.name ?: "")
            .trim().lowercase().split(" ").first()

        Firebase.firestore.collection("leaflets")
            .whereEqualTo("key", key)
            .limit(1)
            .get()
            .addOnSuccessListener { result ->
                val doc = result.documents.firstOrNull()
                val leaflet = doc?.toObject(Leaflet::class.java)
                if (leaflet == null) {
                    _uiState.value = _uiState.value.copy(
                        isExplaining = false,
                        explanationNote = "Ainda não temos o folheto validado deste medicamento. Pergunte ao seu farmacêutico."
                    )
                    return@addOnSuccessListener
                }
                Firebase.firestore.collection("users").document(currentUser.uid).get()
                    .addOnCompleteListener { task ->
                        val profile = task.result?.toObject(User::class.java)?.profile
                            ?.let { p -> UserProfile.entries.find { it.name == p } }
                            ?: UserProfile.SENIOR
                        rewrite(leaflet, profile, forCaregiver = !_uiState.value.isOwner)
                    }
            }
            .addOnFailureListener { e ->
                _uiState.value = _uiState.value.copy(isExplaining = false, explanationNote = e.localizedMessage)
            }
    }

    private fun rewrite(leaflet : Leaflet, profile : UserProfile, forCaregiver : Boolean) {
        val source = "Fonte: ${leaflet.source ?: "Folheto Informativo (Infomed)"}."
        // Para crianças os conteúdos são fixos e validados: nunca há geração por IA.
        if (!AiClient.isConfigured || (profile == UserProfile.CRIANCA && !forCaregiver)) {
            _uiState.value = _uiState.value.copy(
                isExplaining = false,
                topics = MedicationAi.leafletTopics(leaflet),
                explanationNote = "Texto validado do folheto. $source"
            )
            return
        }
        viewModelScope.launch {
            try {
                val json = AiClient.chat(
                    system = MedicationAi.explainSystemPrompt(profile, forCaregiver),
                    user = leaflet.fullText(),
                    json = true
                )
                _uiState.value = _uiState.value.copy(
                    isExplaining = false,
                    topics = MedicationAi.parseTopics(json),
                    explanationNote = "Folheto oficial reescrito em linguagem simples. $source Não substitui o médico ou o farmacêutico."
                )
            } catch (e : Exception) {
                Log.w(TAG, "Servidor de IA indisponível", e)
                _uiState.value = _uiState.value.copy(
                    isExplaining = false,
                    topics = MedicationAi.leafletTopics(leaflet),
                    explanationNote = "Sem ligação ao servidor de IA: mostramos o texto validado do folheto. $source"
                )
            }
        }
    }
}
