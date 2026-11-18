package ipca.healthcode.ulscare.ui.medication

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import ipca.healthcode.ulscare.TAG
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.userCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MedicationsViewState(
    val patientId : String? = null,
    val medications : List<Medication> = emptyList(),
    val isLoading : Boolean = false,
    val error : String? = null
)

class MedicationsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MedicationsViewState())
    val uiState : StateFlow<MedicationsViewState> = _uiState.asStateFlow()

    // patientId == null -> as caixas do próprio utilizador
    // patientId != null -> as caixas de quem o cuidador acompanha (regras do Firestore verificam a autorização)
    fun fetchMedications(patientId : String? = null) {
        val currentUser = Firebase.auth.currentUser ?: return
        val ownerId = patientId ?: currentUser.uid
        _uiState.value = _uiState.value.copy(
            patientId = ownerId,
            isLoading = true,
            error = null
        )

        userCollection(ownerId, "medications")
            .whereEqualTo("status", MedicationStatus.ATIVO.name)
            .addSnapshotListener { value, e ->
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Sem autorização ou sem ligação. ${e.localizedMessage}"
                    )
                    return@addSnapshotListener
                }
                val medications = ArrayList<Medication>()
                for (doc in value!!) {
                    val medication = doc.toObject(Medication::class.java)
                    medication.id = doc.id
                    medications.add(medication)
                }
                _uiState.value = _uiState.value.copy(
                    medications = medications.sortedBy { it.name },
                    isLoading = false,
                    error = null
                )
            }
    }

    // Lista para levar à consulta (inclui suplementos e chás registados)
    fun consultationList() : String {
        val lines = _uiState.value.medications.map { medication ->
            "- ${medication.name ?: ""} ${medication.dose ?: ""} (${medication.momentsLabel()})"
        }
        return "A minha lista de medicamentos, suplementos e chás:\n" + lines.joinToString("\n")
    }
}
