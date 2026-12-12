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

data class FallsViewState(
    val checkedMap : Map<String, Boolean> = emptyMap(),
) {
    val doneCount : Int
        get() = listOf("rugs", "nightlight", "shoes", "rails").count { checkedMap[it] == true }
}

@HiltViewModel
class FallsViewModel @Inject constructor(
    private val checklistRepository : ChecklistRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FallsViewState())
    val uiState : StateFlow<FallsViewState> = _uiState

    init {
        checklistRepository.observeList(ChecklistItem.LIST_FALLS).onEach { map ->
            _uiState.value = FallsViewState(checkedMap = map)
        }.launchIn(viewModelScope)
    }

    fun toggle(itemId : String, checked : Boolean) {
        viewModelScope.launch {
            checklistRepository.setChecked(ChecklistItem.LIST_FALLS, itemId, checked)
        }
    }
}
