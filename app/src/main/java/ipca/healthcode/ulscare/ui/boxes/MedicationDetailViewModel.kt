package ipca.healthcode.ulscare.ui.boxes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MedicationDetailViewState(
    val medication : Medication? = null,
    val intakes : List<Intake> = emptyList(),
    val confirmFinish : Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MedicationDetailViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val intakeRepository : IntakeRepository,
) : ViewModel() {

    private val idFlow = MutableStateFlow<String?>(null)
    private val confirmFinishFlow = MutableStateFlow(false)
    private val _uiState = MutableStateFlow(MedicationDetailViewState())
    val uiState : StateFlow<MedicationDetailViewState> = _uiState

    init {
        idFlow.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(MedicationDetailViewState())
            else combine(
                medicationRepository.observeById(id),
                intakeRepository.observeByMedication(id),
                confirmFinishFlow,
            ) { med, intakes, confirm ->
                MedicationDetailViewState(
                    medication = med,
                    intakes = intakes.take(15),
                    confirmFinish = confirm,
                )
            }
        }
            .onEach { _uiState.value = it }
            .launchIn(viewModelScope)
    }

    fun load(medicationId : String) {
        idFlow.value = medicationId
    }

    fun requestFinishConfirmation(show : Boolean) {
        confirmFinishFlow.value = show
    }

    fun suspend() {
        val id = idFlow.value ?: return
        viewModelScope.launch { medicationRepository.suspendMedication(id) }
    }

    fun resume() {
        val id = idFlow.value ?: return
        viewModelScope.launch { medicationRepository.resumeMedication(id) }
    }

    fun finish() {
        val id = idFlow.value ?: return
        confirmFinishFlow.value = false
        viewModelScope.launch { medicationRepository.finishMedication(id) }
    }
}
