package ipca.healthcode.ulscare.ui.guides

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.HealthGuide
import ipca.healthcode.ulscare.repositories.LessonsRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.ResultWrapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GuideDetailViewState(
    val guides : List<HealthGuide> = emptyList(),
    val selectedGuideId : String = "metformina",
    val selectedSectionIndex : Int = 0,
    val showOfficialText : Boolean = false,
    val savedQuestionKeys : Set<Pair<String, String>> = emptySet(),
    val errorMessage : String? = null,
) {
    val currentGuide : HealthGuide?
        get() = guides.find { it.id == selectedGuideId } ?: guides.firstOrNull()

    val isCurrentQuestionSaved : Boolean
        get() {
            val guide = currentGuide ?: return false
            val section = guide.sections.getOrNull(selectedSectionIndex) ?: return false
            return (section.question.trim().lowercase() to guide.title.trim().lowercase()) in savedQuestionKeys
        }
}

@HiltViewModel
class GuideDetailViewModel @Inject constructor(
    private val lessonsRepository : LessonsRepository,
    private val questionRepository : QuestionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GuideDetailViewState(guides = lessonsRepository.allGuides())
    )
    val uiState : StateFlow<GuideDetailViewState> = _uiState
    private var initialGuideIdLoaded : String? = null

    init {
        questionRepository.observeAll().onEach { questions ->
            val pendingKeys = questions
                .filter { !it.done }
                .map { it.text.trim().lowercase() to it.context.trim().lowercase() }
                .toSet()
            _uiState.value = _uiState.value.copy(savedQuestionKeys = pendingKeys)
        }.launchIn(viewModelScope)
    }

    fun loadInitialGuide(guideId : String) {
        if (initialGuideIdLoaded == guideId) return
        initialGuideIdLoaded = guideId
        val valid = lessonsRepository.getGuide(guideId)?.id ?: "metformina"
        _uiState.value = _uiState.value.copy(
            selectedGuideId = valid,
            selectedSectionIndex = 0,
            showOfficialText = false,
            errorMessage = null,
        )
    }

    fun selectGuide(guideId : String) {
        if (_uiState.value.selectedGuideId == guideId) return
        _uiState.value = _uiState.value.copy(
            selectedGuideId = guideId,
            selectedSectionIndex = 0,
            showOfficialText = false,
            errorMessage = null,
        )
    }

    fun selectSection(index : Int) {
        _uiState.value = _uiState.value.copy(
            selectedSectionIndex = index,
            errorMessage = null,
        )
    }

    fun toggleOfficialText() {
        _uiState.value = _uiState.value.copy(showOfficialText = !_uiState.value.showOfficialText)
    }

    fun saveCurrentQuestion() {
        val state = _uiState.value
        if (state.isCurrentQuestionSaved) return
        val guide = state.currentGuide ?: return
        val section = guide.sections.getOrNull(state.selectedSectionIndex) ?: return
        viewModelScope.launch {
            when (val res = questionRepository.add(text = section.question, context = guide.title)) {
                is ResultWrapper.Success -> {
                    val key = section.question.trim().lowercase() to guide.title.trim().lowercase()
                    _uiState.value = _uiState.value.copy(
                        savedQuestionKeys = _uiState.value.savedQuestionKeys + key,
                        errorMessage = null,
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = res.message ?: "Não foi possível guardar a dúvida."
                    )
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }
}
