package ipca.healthcode.ulscare.ui.boxes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.LOCALE_PT
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.MedicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import javax.inject.Inject

data class StockItemUi(
    val medication : Medication,
    val daysLeft : Int?,
    val endsDateLabel : String?,
    val isLow : Boolean,
)

data class StockViewState(
    val minDays : Int = 0,
    val limitingName : String = "",
    val untilDateLabel : String = "",
    val items : List<StockItemUi> = emptyList(),
)

@HiltViewModel
class StockViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val clock : AppClock,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StockViewState())
    val uiState : StateFlow<StockViewState> = _uiState

    init {
        medicationRepository.observeAll().onEach { all ->
            val active = all.filter { it.status == MedicationStatus.ATIVO }
            val regularWithDays = active.mapNotNull { med ->
                val d = med.daysRemaining() ?: return@mapNotNull null
                med to d
            }
            val limiting = regularWithDays.minByOrNull { it.second }
            val minDays = limiting?.second ?: 0
            val limitingName = limiting?.first?.activeIngredient?.split(" ")?.firstOrNull().orEmpty()
            val fmt = SimpleDateFormat("d MMM", LOCALE_PT)

            fun endDate(days : Int) : String {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = clock.nowMillis()
                    add(Calendar.DAY_OF_YEAR, days)
                }
                return fmt.format(cal.time).replace(".", "")
            }

            val uiItems = active.map { med ->
                val d = med.daysRemaining()
                StockItemUi(
                    medication = med,
                    daysLeft = d,
                    endsDateLabel = d?.let { endDate(it) },
                    isLow = d != null && d <= med.stockAlertAt,
                )
            }

            _uiState.value = StockViewState(
                minDays = minDays,
                limitingName = limitingName,
                untilDateLabel = endDate(minDays),
                items = uiItems,
            )
        }.launchIn(viewModelScope)
    }

    fun adjustStock(medicationId : String, delta : Int) {
        viewModelScope.launch {
            medicationRepository.adjustStock(medicationId, delta)
        }
    }
}
