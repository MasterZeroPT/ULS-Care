package ipca.healthcode.ulscare.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotTakenViewState(
    val medicationLabel : String = "Medicação",
    val questionText : String = "",
    val error : String? = null,
)

@HiltViewModel
class NotTakenViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val intakeRepository : IntakeRepository,
    private val questionRepository : QuestionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotTakenViewState())
    val uiState : StateFlow<NotTakenViewState> = _uiState

    fun load(medicationId : String, time : String) {
        viewModelScope.launch {
            val med = medicationRepository.getByIdOnce(medicationId)
            val label = if (med != null) {
                "${med.activeIngredient.ifBlank { med.name }} ${med.strength}".trim() + " ($time)"
            } else {
                "Toma das $time"
            }
            _uiState.value = _uiState.value.copy(medicationLabel = label)
        }
    }

    fun updateQuestionText(text : String) {
        _uiState.value = _uiState.value.copy(questionText = text, error = null)
    }

    fun recordMissed(medicationId : String, date : String, time : String, reason : String, onDone : () -> Unit) {
        viewModelScope.launch {
            intakeRepository.register(
                medicationId = medicationId,
                date = date,
                time = time,
                status = IntakeStatus.NAO_TOMADA,
                reason = reason,
            )
            onDone()
        }
    }

    fun saveDoubtAndOpenQuestions(medicationId : String, date : String, time : String, onDone : () -> Unit) {
        val label = _uiState.value.medicationLabel
        val text = _uiState.value.questionText.trim().ifBlank {
            "Tive uma dúvida sobre a toma de $label e preferi não tomar."
        }
        viewModelScope.launch {
            val key = Intake.key(medicationId, date, time)
            intakeRepository.register(
                medicationId = medicationId,
                date = date,
                time = time,
                status = IntakeStatus.DUVIDA,
                reason = "Dúvida registada",
            )
            questionRepository.add(
                text = text,
                context = label,
                intakeId = key,
            )
            onDone()
        }
    }
}
