package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import javax.inject.Inject

data class SummaryViewState(
    val activeMedications : List<Medication> = emptyList(),
    val pendingQuestions : List<Question> = emptyList(),
    val nextAppointment : Appointment? = null,
    val supplements : List<String> = Seed.demoSupplements,
    val allergies : String = Seed.DEMO_ALLERGIES,
)

@HiltViewModel
class SummaryViewModel @Inject constructor(
    medicationRepository : MedicationRepository,
    questionRepository : QuestionRepository,
    appointmentRepository : AppointmentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SummaryViewState())
    val uiState : StateFlow<SummaryViewState> = _uiState

    init {
        combine(
            medicationRepository.observeActive(),
            questionRepository.observeAll(),
            appointmentRepository.observeAll(),
        ) { activeMeds, questions, appointments ->
            _uiState.value = SummaryViewState(
                activeMedications = activeMeds,
                pendingQuestions = questions.filter { !it.done },
                nextAppointment = appointments.firstOrNull(),
                supplements = Seed.demoSupplements,
                allergies = Seed.DEMO_ALLERGIES,
            )
        }.launchIn(viewModelScope)
    }
}
