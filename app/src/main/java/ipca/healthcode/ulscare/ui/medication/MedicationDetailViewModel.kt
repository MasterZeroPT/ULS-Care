package ipca.healthcode.ulscare.ui.medication

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.models.CareLink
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.google.firebase.ai.type.ServerException

data class MedicationDetailViewState(
    val medication : Medication? = null,
    val todayIntakes : List<Intake> = emptyList(),
    val isOwner : Boolean = true,
    val canRegister : Boolean = true,
    val explanation : String? = null,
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

    // Explicação em linguagem simples com o Gemini (Firebase AI Logic).
    // Só se envia o nome e o princípio ativo: nunca o nome da pessoa nem outros dados.
    fun explain() {
        val medication = _uiState.value.medication ?: return
        _uiState.value = _uiState.value.copy(isExplaining = true, explanation = null)

        val prompt = """
            Explica em português de Portugal, em 3 frases curtas e simples, para uma pessoa idosa,
            para que serve habitualmente este medicamento: ${medication.name}
            (princípio ativo: ${medication.activeIngredient ?: "desconhecido"}).
            Não dês doses, não sugiras parar ou mudar o tratamento e termina com:
            "Confirme sempre com o seu médico ou farmacêutico."
            Se não conheceres o medicamento, diz apenas que não tens essa informação.
        """.trimIndent()

        viewModelScope.launch {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-3.8-flash")
            // o serviço às vezes está ocupado: tenta 3 vezes, esperando 2 s e 4 s
            for (attempt in 1..3) {
                try {
                    val response = model.generateContent(prompt)
                    _uiState.value = _uiState.value.copy(
                        explanation = response.text,
                        isExplaining = false
                    )
                    return@launch
                } catch (e : ServerException) {
                    Log.w(TAG, "Gemini ocupado (tentativa $attempt)", e)
                    delay(2000L * attempt)
                } catch (e : Exception) {
                    Log.w(TAG, "Erro no Gemini", e)
                    _uiState.value = _uiState.value.copy(
                        explanation = "Não foi possível obter a explicação. Precisa de Internet.",
                        isExplaining = false
                    )
                    return@launch
                }
            }
            _uiState.value = _uiState.value.copy(
                explanation = "O serviço está ocupado. Tente outra vez daqui a pouco.",
                isExplaining = false
            )
        }
    }
}
