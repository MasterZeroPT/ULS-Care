package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.ChecklistItem
import ipca.healthcode.ulscare.repositories.ChecklistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SurgeryViewState(
    val checkedMap : Map<String, Boolean> = emptyMap(),
) {
    val doneCount : Int
        get() = listOf("fasting", "shower", "companion", "metals").count { checkedMap[it] == true }
}

@HiltViewModel
class SurgeryViewModel @Inject constructor(
    private val checklistRepository : ChecklistRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SurgeryViewState())
    val uiState : StateFlow<SurgeryViewState> = _uiState

    init {
        checklistRepository.observeList(ChecklistItem.LIST_PREOP).onEach { map ->
            _uiState.value = SurgeryViewState(checkedMap = map)
        }.launchIn(viewModelScope)
    }

    fun toggle(itemId : String, checked : Boolean) {
        viewModelScope.launch {
            checklistRepository.setChecked(ChecklistItem.LIST_PREOP, itemId, checked)
        }
    }
}
