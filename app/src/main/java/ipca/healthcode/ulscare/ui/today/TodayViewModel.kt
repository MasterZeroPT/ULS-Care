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
import ipca.healthcode.ulscare.toHeaderDate
import ipca.healthcode.ulscare.ui.components.MonthDaySummary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import kotlin.math.roundToInt

data class TodayViewState(
    val greetingTitle : String = "",
    val headerDate : String = "",
    val nowMinutes : Int = 0,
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
    val activeRegularMeds : List<Medication> = emptyList(),
    val monthIntakesByDate : Map<String, List<Intake>> = emptyMap(),
    val isLoading : Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val intakeRepository : IntakeRepository,
    private val appointmentRepository : AppointmentRepository,
    private val settingsRepository : SettingsRepository,
    private val glossaryRepository : GlossaryRepository,
    private val clock : AppClock,
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(TodayViewState())
    val uiState : StateFlow<TodayViewState> = _uiState

    init {
        val timeFlow = combine(clock.minuteTicks(), refreshTrigger) { _, _ -> clock.nowMillis() }
        val activeDay = timeFlow.map { clock.dateKey(it) }.distinctUntilChanged()

        activeDay.flatMapLatest { todayStr ->
            val thirtyFiveDaysAgo = clock.pastDates(35).lastOrNull() ?: todayStr
            val contextFlow = combine(appointmentRepository.observeAll(), timeFlow) { apts, now -> apts to now }
            combine(
                settingsRepository.settings,
                medicationRepository.observeAll(),
                intakeRepository.observeDosesForDate(todayStr),
                intakeRepository.observeFromDate(thirtyFiveDaysAgo),
                contextFlow,
            ) { settings, allMeds, todayDoses, recentIntakes, (appointments, nowMillis) ->
                val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
                val baseGreet = greeting(hour)
                val title = if (settings.name.isBlank()) "$baseGreet!" else "$baseGreet, ${settings.name}!"
                val nowMins = clock.minutesOfDay(nowMillis)

                val activeMeds = allMeds.filter { it.status == MedicationStatus.ATIVO }
                val activeRegular = activeMeds.filter { !it.asNeeded }
                val activeRegularIds = activeRegular.map { it.id }.toSet()
                val doneToday = todayDoses.count { it.intake?.status == IntakeStatus.TOMADA }
                val totalToday = todayDoses.size
                val next = IntakeRepository.nextDose(todayDoses, nowMins)

                // Adesão dos últimos 7 dias respeitando caixas ativas regulares e data de criação.
                val weekDates = listOf(todayStr) + clock.pastDates(6)
                val weekTaken = recentIntakes.count {
                    it.date in weekDates &&
                        it.medicationId in activeRegularIds &&
                        it.status == IntakeStatus.TOMADA
                }
                val weekExpected = weekDates.sumOf { d -> expectedDosesOn(d, activeRegular) }.coerceAtLeast(1)
                val weekPct = ((weekTaken * 100f) / weekExpected).roundToInt().coerceIn(0, 100)

                val minDays = activeRegular.mapNotNull { it.daysRemaining() }.minOrNull() ?: 0

                _uiState.value = TodayViewState(
                    greetingTitle = title,
                    headerDate = Date(nowMillis).toHeaderDate(),
                    nowMinutes = nowMins,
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
                    activeRegularMeds = activeRegular,
                    monthIntakesByDate = recentIntakes.groupBy { it.date },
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
        val activeIds = state.activeRegularMeds.map { it.id }.toSet()

        val days = (1..maxDay).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            val key = fmt.format(Date(cal.timeInMillis))
            val isToday = key == todayStr
            val isFuture = key > todayStr
            val expected = expectedDosesOn(key, state.activeRegularMeds)
            val takenCount = state.monthIntakesByDate[key]
                ?.count { it.medicationId in activeIds && it.status == IntakeStatus.TOMADA }
                ?: 0
            val ratio = when {
                isFuture -> null
                expected == 0 && takenCount == 0 -> null
                expected == 0 -> 1f
                else -> (takenCount.toFloat() / expected).coerceIn(0f, 1f)
            }
            MonthDaySummary(dayOfMonth = day, ratio = ratio, isToday = isToday, isFuture = isFuture)
        }
        return leadingBlanks to days
    }

    private fun expectedDosesOn(dateKey : String, activeRegular : List<Medication>) : Int =
        activeRegular
            .filter { med -> clock.dateKey(med.createdAt) <= dateKey }
            .sumOf { it.times.size }
}
