package ipca.healthcode.ulscare.ui.senior

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.ResultWrapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SeniorHelpViewState(
    val pendingQuestionsCount : Int = 0,
    val careTeamLabel : String = "USF Barcelos Saúde",
    val careTeamPhone : String = DEFAULT_CARE_TEAM_PHONE,
    val lastSavedQuestion : String? = null,
    val error : String? = null,
) {
    companion object {
        const val SNS24_PHONE = "808242424"
        const val SNS24_DISPLAY = "808 24 24 24"
        const val EMERGENCY_PHONE = "112"
        const val DEFAULT_CARE_TEAM_PHONE = "253800100"
        const val DEFAULT_CARE_TEAM_DISPLAY = "253 800 100"
    }
}

@HiltViewModel
class SeniorHelpViewModel @Inject constructor(
    private val questionRepository : QuestionRepository,
    appointmentRepository : AppointmentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SeniorHelpViewState())
    val uiState : StateFlow<SeniorHelpViewState> = _uiState

    init {
        combine(
            questionRepository.observeAll(),
            appointmentRepository.observeAll(),
        ) { questions, appointments ->
            val pending = questions.count { !it.done }
            val nextApt = appointments.firstOrNull { it.contact.isNotBlank() }
            val phoneDigits = nextApt?.contact?.filter { it.isDigit() || it == '+' }.orEmpty()
            val teamLabel = nextApt?.place?.substringBefore("·")?.trim().orEmpty()
                .ifBlank { "USF Barcelos Saúde" }
            _uiState.value = _uiState.value.copy(
                pendingQuestionsCount = pending,
                careTeamLabel = teamLabel,
                careTeamPhone = phoneDigits.ifBlank { SeniorHelpViewState.DEFAULT_CARE_TEAM_PHONE },
            )
        }.launchIn(viewModelScope)
    }

    fun saveVoiceQuestion(text : String, byVoice : Boolean = true, onSaved : (String) -> Unit = {}) {
        val clean = text.trim()
        if (clean.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Fale ou escreva a sua dúvida antes de guardar.")
            return
        }
        viewModelScope.launch {
            when (val res = questionRepository.add(
                text = clean,
                context = if (byVoice) "Gravada por voz · Perfil Sénior" else "Registada em Ajuda · Perfil Sénior",
                byVoice = byVoice,
            )) {
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(lastSavedQuestion = clean, error = null)
                    onSaved(clean)
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(error = res.message)
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(lastSavedQuestion = null, error = null)
    }
}
