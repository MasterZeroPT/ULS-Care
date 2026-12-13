package ipca.healthcode.ulscare.ui.boxes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.MedicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class BoxesViewState(
    val active : List<Medication> = emptyList(),
    val suspended : List<Medication> = emptyList(),
    val finished : List<Medication> = emptyList(),
    val totalCount : Int = 0,
    val isLoading : Boolean = true,
)

@HiltViewModel
class BoxesViewModel @Inject constructor(
    medicationRepository : MedicationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BoxesViewState())
    val uiState : StateFlow<BoxesViewState> = _uiState

    init {
        medicationRepository.observeAll().onEach { meds ->
            _uiState.value = BoxesViewState(
                active = meds.filter { it.status == MedicationStatus.ATIVO },
                suspended = meds.filter { it.status == MedicationStatus.SUSPENSO },
                finished = meds.filter { it.status == MedicationStatus.TERMINADO },
                totalCount = meds.size,
                isLoading = false,
            )
        }.launchIn(viewModelScope)
    }
}
