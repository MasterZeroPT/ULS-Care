package ipca.healthcode.ulscare.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.LOCALE_PT
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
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

data class HistoryDayBadge(
    val dayName : String,
    val dayNum : Int,
    val dateKey : String,
    val done : Int,
    val total : Int,
    val isToday : Boolean,
    val isFuture : Boolean,
)

data class HistoryViewState(
    val monthLabel : String = "",
    val weekDays : List<HistoryDayBadge> = emptyList(),
    val todayDoses : List<DoseOccurrence> = emptyList(),
    val prnMedications : List<Medication> = emptyList(),
    val activeRegularMeds : List<Medication> = emptyList(),
    val monthIntakesByDate : Map<String, List<Intake>> = emptyMap(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val intakeRepository : IntakeRepository,
    private val clock : AppClock,
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(HistoryViewState())
    val uiState : StateFlow<HistoryViewState> = _uiState

    init {
        val timeFlow = combine(clock.minuteTicks(), refreshTrigger) { _, _ -> clock.nowMillis() }
        val activeDay = timeFlow.map { clock.dateKey(it) }.distinctUntilChanged()

        activeDay.flatMapLatest { todayStr ->
            val thirtyFiveDaysAgo = clock.pastDates(35).lastOrNull() ?: todayStr
            combine(
                medicationRepository.observeAll(),
                intakeRepository.observeDosesForDate(todayStr),
                intakeRepository.observeFromDate(thirtyFiveDaysAgo),
                timeFlow,
            ) { allMeds, todayDoses, recentIntakes, nowMillis ->
                val monthFormat = SimpleDateFormat("MMMM yyyy", LOCALE_PT)
                val monthLabel = monthFormat.format(Date(nowMillis)).replaceFirstChar { it.uppercase() }

                val activeMeds = allMeds.filter { it.status == MedicationStatus.ATIVO }
                val activeRegular = activeMeds.filter { !it.asNeeded }
                val byDate = recentIntakes.groupBy { it.date }
                val weekDays = buildCurrentWeek(nowMillis, todayStr, activeRegular, byDate)

                _uiState.value = HistoryViewState(
                    monthLabel = monthLabel,
                    weekDays = weekDays,
                    todayDoses = todayDoses,
                    prnMedications = activeMeds.filter { it.asNeeded },
                    activeRegularMeds = activeRegular,
                    monthIntakesByDate = byDate,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun refreshNow() {
        refreshTrigger.value += 1
    }

    fun setDoseState(dose : DoseOccurrence, status : IntakeStatus?) {
        viewModelScope.launch {
            if (status == null) {
                intakeRepository.undo(dose.medication.id, dose.date, dose.time)
            } else {
                intakeRepository.register(
                    medicationId = dose.medication.id,
                    date = dose.date,
                    time = dose.time,
                    status = status,
                )
            }
        }
    }

    fun monthGrid(year : Int, month : Int) : Pair<Int, List<MonthDaySummary>> {
        val state = _uiState.value
        val todayStr = clock.todayDate()
        val cal = Calendar.getInstance().apply {
            set(year, month, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val leadingBlanks = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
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

    private fun buildCurrentWeek(
        nowMillis : Long,
        todayKey : String,
        activeRegular : List<Medication>,
        byDate : Map<String, List<Intake>>,
    ) : List<HistoryDayBadge> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val offsetToMonday = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
        cal.add(Calendar.DAY_OF_YEAR, -offsetToMonday)
        val dayFormat = SimpleDateFormat("EEE", LOCALE_PT)
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", LOCALE_PT)
        val activeIds = activeRegular.map { it.id }.toSet()

        return (0 until 7).map {
            val dayDate = cal.time
            val key = keyFormat.format(dayDate)
            val name = dayFormat.format(dayDate).replace(".", "").take(3).replaceFirstChar { it.uppercase() }
            val num = cal.get(Calendar.DAY_OF_MONTH)
            val done = byDate[key]
                ?.count { it.medicationId in activeIds && it.status == IntakeStatus.TOMADA }
                ?: 0
            val total = expectedDosesOn(key, activeRegular)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            HistoryDayBadge(
                dayName = name,
                dayNum = num,
                dateKey = key,
                done = done,
                total = total,
                isToday = key == todayKey,
                isFuture = key > todayKey,
            )
        }
    }
}
