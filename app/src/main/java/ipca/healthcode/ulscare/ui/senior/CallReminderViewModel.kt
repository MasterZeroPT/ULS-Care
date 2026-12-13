package ipca.healthcode.ulscare.ui.senior

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.toLongDate
import ipca.healthcode.ulscare.ui.theme.boxColorLabelPt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class CallReminderViewState(
    val dateLabel : String = "",
    val timeLabel : String = "",
    val medicationId : String = "",
    val dateKey : String = "",
    val doseTime : String = "",
    val medicationTitle : String = "",
    val doseLine : String = "",
    val speechText : String = "",
    val isReady : Boolean = false,
)

// Ecrã de lembrete estilo chamada do perfil Sénior (mockup claro-senior-call.png).
// Regra de segurança (Diagrama 04): tocar em «Atender» abre o Início sem marcar a toma como tomada.
@HiltViewModel
class CallReminderViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val intakeRepository : IntakeRepository,
    private val clock : AppClock,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallReminderViewState())
    val uiState : StateFlow<CallReminderViewState> = _uiState

    fun load(medicationId : String?, date : String?, time : String?) {
        viewModelScope.launch {
            val nowMillis = clock.nowMillis()
            val todayKey = date?.takeIf { it.isNotBlank() } ?: clock.todayDate()
            val dateLabel = Date(nowMillis).toLongDate()

            var resolvedMed : Medication? = medicationId?.takeIf { it.isNotBlank() }?.let {
                medicationRepository.getByIdOnce(it)
            }
            var resolvedTime : String = time?.takeIf { it.isNotBlank() }.orEmpty()

            if (resolvedMed == null) {
                val doses = intakeRepository.observeDosesForDate(todayKey).first()
                val next = IntakeRepository.nextDose(doses, clock.minutesOfDay(nowMillis))
                    ?: doses.firstOrNull()
                if (next != null) {
                    resolvedMed = next.medication
                    if (resolvedTime.isBlank()) resolvedTime = next.time
                }
            }
            if (resolvedMed == null) {
                resolvedMed = medicationRepository.getActiveOnce().firstOrNull()
            }
            if (resolvedTime.isBlank()) {
                resolvedTime = resolvedMed?.times?.firstOrNull() ?: clock.nowTime()
            }

            if (resolvedMed == null) {
                _uiState.value = CallReminderViewState(
                    dateLabel = dateLabel,
                    timeLabel = resolvedTime,
                    dateKey = todayKey,
                    doseTime = resolvedTime,
                    medicationTitle = "Lembrete de medicação",
                    doseLine = "Verifique as suas caixas na aplicação",
                    speechText = "Lembrete de medicação da aplicação Os meus cuidados. " +
                        "Não é uma chamada telefónica. Toque em atender para abrir o início.",
                    isReady = true,
                )
                return@launch
            }

            val name = resolvedMed.activeIngredient.ifBlank { resolvedMed.name }
            val title = listOf(name, resolvedMed.strength).filter { it.isNotBlank() }.joinToString(" ")
            val boxColor = boxColorLabelPt(resolvedMed.colorHex)
            val doseDetail = listOf(resolvedMed.dose, boxColor.replaceFirstChar { it.uppercase() })
                .filter { it.isNotBlank() }
                .joinToString(" · ")

            val speech = "Lembrete de medicação das $resolvedTime. " +
                "$title. ${resolvedMed.dose}. $boxColor. " +
                "Não é uma chamada telefónica, é a aplicação Os meus cuidados. " +
                "Toque no botão verde para ver a toma, ou no botão laranja para lembrar mais tarde."

            _uiState.value = CallReminderViewState(
                dateLabel = dateLabel,
                timeLabel = resolvedTime,
                medicationId = resolvedMed.id,
                dateKey = todayKey,
                doseTime = resolvedTime,
                medicationTitle = title,
                doseLine = doseDetail,
                speechText = speech,
                isReady = true,
            )
        }
    }

    fun snooze20Min(onDone : () -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            if (state.medicationId.isNotBlank() && state.dateKey.isNotBlank() && state.doseTime.isNotBlank()) {
                intakeRepository.snooze20Min(
                    medicationId = state.medicationId,
                    date = state.dateKey,
                    time = state.doseTime,
                )
            }
            onDone()
        }
    }
}
