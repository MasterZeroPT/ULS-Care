package ipca.healthcode.ulscare.ui.scan

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.NextDose
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Leaflet
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.nextDose
import ipca.healthcode.ulscare.registerIntake
import ipca.healthcode.ulscare.startOfToday
import ipca.healthcode.ulscare.userCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ScanViewState(
    val nextDose : NextDose? = null,
    val code : String? = null,
    val leaflet : Leaflet? = null,
    val matched : Medication? = null,
    val isRightBox : Boolean = false,
    val registered : Boolean = false,
    val message : String? = null,
    val isLoading : Boolean = false
)

// GTIN de 14 dígitos a partir do DataMatrix GS1 ("01" + GTIN + ...) ou do EAN-13
fun gtinFrom(raw : String) : String? {
    val clean = raw.removePrefix("]d2").replace("\u001D", "")
    if (clean.length == 13 && clean.all { it.isDigit() }) return "0$clean"
    if (clean.startsWith("01") && clean.length >= 16) return clean.substring(2, 16)
    return null
}

class ScanViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ScanViewState())
    val uiState : StateFlow<ScanViewState> = _uiState.asStateFlow()

    private var medications : List<Medication> = emptyList()

    // Toma pendente: é com ela que a caixa vai ser comparada
    fun fetchNextDose() {
        val currentUser = Firebase.auth.currentUser ?: return
        userCollection(currentUser.uid, "medications")
            .whereEqualTo("status", MedicationStatus.ATIVO.name)
            .get()
            .addOnSuccessListener { result ->
                medications = result.documents.mapNotNull { doc ->
                    doc.toObject(Medication::class.java)?.apply { id = doc.id }
                }
                userCollection(currentUser.uid, "intakes")
                    .whereGreaterThanOrEqualTo("registeredAt", startOfToday())
                    .get()
                    .addOnSuccessListener { intakes ->
                        val today = intakes.documents.mapNotNull { it.toObject(Intake::class.java) }
                        _uiState.value = _uiState.value.copy(nextDose = nextDose(medications, today))
                    }
            }
    }

    // Chamado pela câmara sempre que o ML Kit lê um código
    fun onCode(raw : String) {
        if (_uiState.value.code != null || _uiState.value.isLoading) return
        val gtin = gtinFrom(raw)
        if (gtin == null) {
            _uiState.value = _uiState.value.copy(message = "Código lido, mas não é de um medicamento.")
            return
        }
        _uiState.value = _uiState.value.copy(code = gtin, isLoading = true, message = null)

        // Nome e dosagem oficiais (Infarmed / Infomed) a partir do código da caixa
        Firebase.firestore.collection("leaflets")
            .whereEqualTo("gtin", gtin)
            .limit(1)
            .get()
            .addOnSuccessListener { result ->
                val leaflet = result.documents.firstOrNull()?.toObject(Leaflet::class.java)
                if (leaflet == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = "Não reconheci esta caixa. Use \"Ler o texto da caixa\"."
                    )
                    return@addOnSuccessListener
                }
                val matched = medications.firstOrNull { medication ->
                    val text = "${medication.name} ${medication.activeIngredient}".lowercase()
                    leaflet.key != null && text.contains(leaflet.key!!)
                }
                val next = _uiState.value.nextDose
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    leaflet = leaflet,
                    matched = matched,
                    isRightBox = matched != null && next != null && matched.id == next.medication.id
                )
            }
            .addOnFailureListener { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, message = e.localizedMessage)
            }
    }

    fun registerTaken() {
        val currentUser = Firebase.auth.currentUser ?: return
        val next = _uiState.value.nextDose ?: return
        if (!_uiState.value.isRightBox) return
        registerIntake(
            patientId = currentUser.uid,
            medicationId = next.medication.id ?: return,
            medicationName = next.medication.name ?: "",
            time = next.time,
            status = IntakeStatus.TOMADA
        )
        _uiState.value = _uiState.value.copy(registered = true)
    }

    fun scanAgain() {
        _uiState.value = _uiState.value.copy(code = null, leaflet = null, matched = null,
            isRightBox = false, registered = false, message = null)
    }
}
