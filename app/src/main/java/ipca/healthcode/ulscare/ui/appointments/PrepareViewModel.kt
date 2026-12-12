package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.ChecklistItem
import ipca.healthcode.ulscare.repositories.ChecklistRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PrepareViewState(
    val checkedMap : Map<String, Boolean> = emptyMap(),
    val pendingQuestionsCount : Int = 0,
) {
    val doneCount : Int
        get() = listOf("meds", "supplements", "docs", "questions").count { checkedMap[it] == true }
}

@HiltViewModel
class PrepareViewModel @Inject constructor(
    private val checklistRepository : ChecklistRepository,
    questionRepository : QuestionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrepareViewState())
    val uiState : StateFlow<PrepareViewState> = _uiState

    init {
        combine(
            checklistRepository.observeList(ChecklistItem.LIST_CONSULT),
            questionRepository.observeAll(),
        ) { checkedMap, questions ->
            _uiState.value = PrepareViewState(
                checkedMap = checkedMap,
                pendingQuestionsCount = questions.count { !it.done },
            )
        }.launchIn(viewModelScope)
    }

    fun toggle(itemId : String, checked : Boolean) {
        viewModelScope.launch {
            checklistRepository.setChecked(ChecklistItem.LIST_CONSULT, itemId, checked)
        }
    }
}
