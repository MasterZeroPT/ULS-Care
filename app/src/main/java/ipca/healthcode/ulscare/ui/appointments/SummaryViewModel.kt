package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SummaryViewState(
    val activeMedications : List<Medication> = emptyList(),
    val pendingQuestions : List<Question> = emptyList(),
    val nextAppointment : Appointment? = null,
    val allergiesInput : String = "",
    val supplementsInput : String = "",
) {
    val allergiesDisplay : String
        get() = allergiesInput.trim().ifBlank { "Não indicado" }

    val supplementsDisplay : List<String>
        get() = supplementsInput
            .split(",", ";", "\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
}

@HiltViewModel
class SummaryViewModel @Inject constructor(
    medicationRepository : MedicationRepository,
    questionRepository : QuestionRepository,
    appointmentRepository : AppointmentRepository,
    private val settingsRepository : SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SummaryViewState())
    val uiState : StateFlow<SummaryViewState> = _uiState

    init {
        combine(
            medicationRepository.observeActive(),
            questionRepository.observeAll(),
            appointmentRepository.observeAll(),
            settingsRepository.allergiesNote,
            settingsRepository.supplementsNote,
        ) { activeMeds, questions, appointments, allergies, supplements ->
            _uiState.value = SummaryViewState(
                activeMedications = activeMeds,
                pendingQuestions = questions.filter { !it.done },
                nextAppointment = appointments.firstOrNull(),
                allergiesInput = allergies,
                supplementsInput = supplements,
            )
        }.launchIn(viewModelScope)
    }

    fun saveClinicalNotes(allergies : String, supplements : String) {
        viewModelScope.launch {
            settingsRepository.setAllergiesNote(allergies)
            settingsRepository.setSupplementsNote(supplements)
        }
    }
}
