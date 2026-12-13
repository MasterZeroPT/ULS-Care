package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.ChecklistItem
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.ChecklistRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import javax.inject.Inject

data class AppointmentsViewState(
    val appointments : List<Appointment> = emptyList(),
    val pendingQuestionsCount : Int = 0,
    val consultReadyCount : Int = 0,
    val preOpReadyCount : Int = 0,
    val isLoading : Boolean = true,
)

@HiltViewModel
class AppointmentsViewModel @Inject constructor(
    appointmentRepository : AppointmentRepository,
    questionRepository : QuestionRepository,
    checklistRepository : ChecklistRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentsViewState())
    val uiState : StateFlow<AppointmentsViewState> = _uiState

    init {
        combine(
            appointmentRepository.observeAll(),
            questionRepository.observeAll(),
            checklistRepository.observeList(ChecklistItem.LIST_CONSULT),
            checklistRepository.observeList(ChecklistItem.LIST_PREOP),
        ) { appointments, questions, consultMap, preOpMap ->
            _uiState.value = AppointmentsViewState(
                appointments = appointments,
                pendingQuestionsCount = questions.count { !it.done },
                consultReadyCount = consultMap.values.count { it },
                preOpReadyCount = preOpMap.values.count { it },
                isLoading = false,
            )
        }.launchIn(viewModelScope)
    }
}
