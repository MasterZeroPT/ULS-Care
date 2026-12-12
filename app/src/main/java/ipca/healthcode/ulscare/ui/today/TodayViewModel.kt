package ipca.healthcode.ulscare.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.LOCALE_PT
import ipca.healthcode.ulscare.greeting
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.CarePlace
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import ipca.healthcode.ulscare.ui.components.MonthDaySummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import kotlin.math.roundToInt

data class TodayViewState(
    val greetingTitle : String = "",
    val todayDone : Int = 0,
    val todayTotal : Int = 0,
    val weekPct : Int = 0,
    val daysInHome : Int = 0,
    val nextDose : DoseOccurrence? = null,
    val todayDoses : List<DoseOccurrence> = emptyList(),
    val stockTiles : List<Medication> = emptyList(),
    val nextAppointment : Appointment? = null,
    val firstPlace : CarePlace? = null,
    val hasAnyMedication : Boolean = false,
    val monthIntakesByDate : Map<String, List<Intake>> = emptyMap(),
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val intakeRepository : IntakeRepository,
    private val appointmentRepository : AppointmentRepository,
    private val settingsRepository : SettingsRepository,
    private val glossaryRepository : GlossaryRepository,
    private val clock : AppClock,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayViewState())
    val uiState : StateFlow<TodayViewState> = _uiState

    init {
        val thirtyDaysAgo = clock.pastDates(35).lastOrNull() ?: clock.todayDate()
        combine(
            settingsRepository.settings,
            medicationRepository.observeAll(),
            intakeRepository.observeTodayDoses(),
            intakeRepository.observeFromDate(thirtyDaysAgo),
            appointmentRepository.observeAll(),
        ) { settings, allMeds, todayDoses, recentIntakes, appointments ->
            val hour = Calendar.getInstance().apply { timeInMillis = clock.nowMillis() }.get(Calendar.HOUR_OF_DAY)
            val baseGreet = greeting(hour)
            val title = if (settings.name.isBlank()) "$baseGreet!" else "$baseGreet, ${settings.name}!"

            val activeMeds = allMeds.filter { it.status == MedicationStatus.ATIVO }
            val activeRegular = activeMeds.filter { !it.asNeeded }
            val doneToday = todayDoses.count { it.intake?.status == IntakeStatus.TOMADA }
            val totalToday = todayDoses.size
            val next = IntakeRepository.nextDose(todayDoses, clock.minutesOfDay())

            // Adesão dos últimos 7 dias (incluindo hoje)
            val weekDates = listOf(clock.todayDate()) + clock.pastDates(6)
            val expectedPerDay = activeRegular.sumOf { it.times.size }
            val weekTaken = recentIntakes.count { it.date in weekDates && it.status == IntakeStatus.TOMADA }
            val weekExpected = (expectedPerDay * weekDates.size).coerceAtLeast(1)
            val weekPct = ((weekTaken * 100f) / weekExpected).roundToInt().coerceIn(0, 100)

            val minDays = activeRegular.mapNotNull { it.daysRemaining() }.minOrNull() ?: 0

            _uiState.value = TodayViewState(
                greetingTitle = title,
                todayDone = doneToday,
                todayTotal = totalToday,
                weekPct = weekPct,
                daysInHome = minDays,
                nextDose = next,
                todayDoses = todayDoses,
                stockTiles = activeRegular.take(2),
                nextAppointment = appointments.firstOrNull(),
                firstPlace = glossaryRepository.carePlaces().firstOrNull(),
                hasAnyMedication = allMeds.isNotEmpty(),
                monthIntakesByDate = recentIntakes.groupBy { it.date },
            )
        }.launchIn(viewModelScope)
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

    fun monthGrid(year : Int, month : Int) : Pair<Int, List<MonthDaySummary>> {
        val state = _uiState.value
        val todayStr = clock.todayDate()
        val cal = Calendar.getInstance().apply {
            set(year, month, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val leadingBlanks = (dow - Calendar.MONDAY + 7) % 7
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val fmt = SimpleDateFormat("yyyy-MM-dd", LOCALE_PT)
        val totalExpected = state.todayTotal.coerceAtLeast(1)

        val days = (1..maxDay).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            val key = fmt.format(Date(cal.timeInMillis))
            val isToday = key == todayStr
            val isFuture = key > todayStr
            val takenCount = state.monthIntakesByDate[key]?.count { it.status == IntakeStatus.TOMADA } ?: 0
            val ratio = when {
                isFuture -> null
                isToday -> takenCount.toFloat() / totalExpected
                takenCount > 0 -> (takenCount.toFloat() / totalExpected).coerceAtMost(1f)
                else -> 0f
            }
            MonthDaySummary(dayOfMonth = day, ratio = ratio, isToday = isToday, isFuture = isFuture)
        }
        return leadingBlanks to days
    }
}
