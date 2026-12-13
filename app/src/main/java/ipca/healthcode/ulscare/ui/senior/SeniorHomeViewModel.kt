package ipca.healthcode.ulscare.ui.senior

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.greeting
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import ipca.healthcode.ulscare.toHeaderDate
import ipca.healthcode.ulscare.toMinutesOfDay
import ipca.healthcode.ulscare.ui.theme.boxColorLabelPt
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

data class SeniorHomeViewState(
    val greetingTitle : String = "",
    val headerDate : String = "",
    val currentDose : DoseOccurrence? = null,
    val takenCount : Int = 0,
    val totalCount : Int = 0,
    val allDoneToday : Boolean = false,
    val hasAnyMedication : Boolean = false,
    val speechSummary : String = "",
    val isLoading : Boolean = true,
)

// Ecrã «Início» do perfil Sénior: mostra uma toma de cada vez, sem sobrecarga visual.
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SeniorHomeViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val intakeRepository : IntakeRepository,
    private val settingsRepository : SettingsRepository,
    private val clock : AppClock,
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(SeniorHomeViewState())
    val uiState : StateFlow<SeniorHomeViewState> = _uiState

    init {
        val timeFlow = combine(clock.minuteTicks(), refreshTrigger) { _, _ -> clock.nowMillis() }
        val activeDay = timeFlow.map { clock.dateKey(it) }.distinctUntilChanged()

        activeDay.flatMapLatest { todayStr ->
            combine(
                settingsRepository.settings,
                medicationRepository.observeAll(),
                intakeRepository.observeDosesForDate(todayStr),
                timeFlow,
            ) { settings, allMeds, todayDoses, nowMillis ->
                val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
                val baseGreet = greeting(hour)
                val title = if (settings.name.isBlank()) "$baseGreet!" else "$baseGreet, ${settings.name}!"
                val nowMins = clock.minutesOfDay(nowMillis)
                val next = IntakeRepository.nextDose(todayDoses, nowMins)
                val taken = todayDoses.count { it.intake?.status == IntakeStatus.TOMADA }
                val total = todayDoses.size
                val allDone = total > 0 && todayDoses.all { it.intake?.status == IntakeStatus.TOMADA }

                _uiState.value = SeniorHomeViewState(
                    greetingTitle = title,
                    headerDate = Date(nowMillis).toHeaderDate(),
                    currentDose = next,
                    takenCount = taken,
                    totalCount = total,
                    allDoneToday = allDone,
                    hasAnyMedication = allMeds.isNotEmpty(),
                    speechSummary = buildSpeechSummary(title, next, allDone, allMeds.isEmpty()),
                    isLoading = false,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun refreshNow() {
        refreshTrigger.value += 1
    }

    fun markTaken(dose : DoseOccurrence) {
        viewModelScope.launch {
            intakeRepository.register(
                medicationId = dose.medication.id,
                date = dose.date,
                time = dose.time,
                status = IntakeStatus.TOMADA,
            )
        }
    }

    fun undoDose(dose : DoseOccurrence) {
        viewModelScope.launch {
            intakeRepository.undo(
                medicationId = dose.medication.id,
                date = dose.date,
                time = dose.time,
            )
        }
    }

    fun snooze20Min(dose : DoseOccurrence) {
        viewModelScope.launch {
            intakeRepository.snooze20Min(
                medicationId = dose.medication.id,
                date = dose.date,
                time = dose.time,
            )
        }
    }

    companion object {
        fun momentHeadingForTime(timeHHmm : String) : String {
            val mins = timeHHmm.toMinutesOfDay() ?: return "Próxima toma"
            return when {
                mins < 12 * 60 -> "Toma da manhã"
                mins < 16 * 60 -> "Toma do almoço"
                mins < 21 * 60 -> "Toma da noite"
                else -> "Toma ao deitar"
            }
        }

        private fun buildSpeechSummary(
            title : String,
            dose : DoseOccurrence?,
            allDone : Boolean,
            empty : Boolean,
        ) : String {
            if (empty) {
                return "$title Ainda não tem caixas registadas. Peça a um familiar ou toque em adicionar caixa."
            }
            if (dose == null) {
                return "$title Não tem tomas agendadas para hoje."
            }
            val med = dose.medication
            val name = med.activeIngredient.ifBlank { med.name }
            val color = boxColorLabelPt(med.colorHex)
            return when {
                allDone && dose.intake?.status == IntakeStatus.TOMADA ->
                    "$title Tudo tomado por agora. A última toma foi $name ${med.strength} às ${dose.time}."
                dose.intake?.status == IntakeStatus.TOMADA ->
                    "$title A toma das ${dose.time} de $name já foi registada como tomada."
                else ->
                    "$title ${momentHeadingForTime(dose.time)}, às ${dose.time}. " +
                        "$name ${med.strength}, $color. ${med.dose}."
            }
        }
    }
}
