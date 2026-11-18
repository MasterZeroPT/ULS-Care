package ipca.healthcode.ulscare.ui.home

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import ipca.healthcode.ulscare.NextDose
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.nextDose
import ipca.healthcode.ulscare.registerIntake
import ipca.healthcode.ulscare.startOfToday
import ipca.healthcode.ulscare.userCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HomeViewState(
    val medications : List<Medication> = emptyList(),
    val todayIntakes : List<Intake> = emptyList(),
    val nextDose : NextDose? = null,
    val lastAnswer : IntakeStatus? = null,
    val isLoading : Boolean = false,
    val error : String? = null
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeViewState())
    val uiState : StateFlow<HomeViewState> = _uiState.asStateFlow()

    fun fetchToday() {
        val currentUser = Firebase.auth.currentUser ?: return
        _uiState.value = _uiState.value.copy(isLoading = true)

        userCollection(currentUser.uid, "medications")
            .whereEqualTo("status", MedicationStatus.ATIVO.name)
            .addSnapshotListener { value, e ->
                if (e != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.localizedMessage
                    )
                    return@addSnapshotListener
                }
                val medications = ArrayList<Medication>()
                for (doc in value!!) {
                    val medication = doc.toObject(Medication::class.java)
                    medication.id = doc.id
                    medications.add(medication)
                }
                updateState(medications = medications)
            }

        userCollection(currentUser.uid, "intakes")
            .whereGreaterThanOrEqualTo("registeredAt", startOfToday())
            .addSnapshotListener { value, e ->
                if (e != null) return@addSnapshotListener
                val intakes = ArrayList<Intake>()
                for (doc in value!!) {
                    val intake = doc.toObject(Intake::class.java)
                    intake.id = doc.id
                    intakes.add(intake)
                }
                updateState(intakes = intakes)
            }
    }

    private fun updateState(
        medications : List<Medication> = _uiState.value.medications,
        intakes : List<Intake> = _uiState.value.todayIntakes
    ) {
        _uiState.value = _uiState.value.copy(
            medications = medications,
            todayIntakes = intakes,
            nextDose = nextDose(medications, intakes),
            isLoading = false,
            error = null
        )
    }

    fun answer(status : IntakeStatus) {
        val currentUser = Firebase.auth.currentUser ?: return
        val dose = _uiState.value.nextDose ?: return
        registerIntake(
            patientId = currentUser.uid,
            medicationId = dose.medication.id!!,
            medicationName = dose.medication.name ?: "",
            time = dose.time,
            status = status
        )
        _uiState.value = _uiState.value.copy(lastAnswer = status)
    }
}
