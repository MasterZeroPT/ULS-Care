package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.ResultWrapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestionsViewState(
    val questions : List<Question> = emptyList(),
    val draft : String = "",
    val error : String? = null,
) {
    val pendingCount : Int get() = questions.count { !it.done }
}

@HiltViewModel
class QuestionsViewModel @Inject constructor(
    private val questionRepository : QuestionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionsViewState())
    val uiState : StateFlow<QuestionsViewState> = _uiState

    init {
        questionRepository.observeAll().onEach { list ->
            _uiState.value = _uiState.value.copy(questions = list)
        }.launchIn(viewModelScope)
    }

    fun updateDraft(value : String) {
        _uiState.value = _uiState.value.copy(draft = value, error = null)
    }

    fun addQuestion() {
        val text = _uiState.value.draft
        viewModelScope.launch {
            when (val result = questionRepository.add(text = text, context = "Registada pelo utente")) {
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(draft = "", error = null)
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(error = result.message)
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }

    fun toggleDone(question : Question) {
        viewModelScope.launch {
            questionRepository.toggleDone(question.id, !question.done)
        }
    }

    fun delete(id : String) {
        viewModelScope.launch {
            questionRepository.delete(id)
        }
    }
}
