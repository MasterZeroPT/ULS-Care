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
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GuideDetailViewState(
    val guides : List<HealthGuide> = emptyList(),
    val selectedGuideId : String = "metformina",
    val selectedSectionIndex : Int = 0,
    val showOfficialText : Boolean = false,
    val savedMessage : String? = null,
) {
    val currentGuide : HealthGuide?
        get() = guides.find { it.id == selectedGuideId } ?: guides.firstOrNull()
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

    fun loadInitialGuide(guideId : String) {
        if (initialGuideIdLoaded == guideId) return
        initialGuideIdLoaded = guideId
        val valid = lessonsRepository.getGuide(guideId)?.id ?: "metformina"
        _uiState.value = _uiState.value.copy(
            selectedGuideId = valid,
            selectedSectionIndex = 0,
            showOfficialText = false,
            savedMessage = null,
        )
    }

    fun selectGuide(guideId : String) {
        if (_uiState.value.selectedGuideId == guideId) return
        _uiState.value = _uiState.value.copy(
            selectedGuideId = guideId,
            selectedSectionIndex = 0,
            showOfficialText = false,
            savedMessage = null,
        )
    }

    fun selectSection(index : Int) {
        _uiState.value = _uiState.value.copy(
            selectedSectionIndex = index,
            savedMessage = null,
        )
    }

    fun toggleOfficialText() {
        _uiState.value = _uiState.value.copy(showOfficialText = !_uiState.value.showOfficialText)
    }

    fun saveCurrentQuestion() {
        val guide = _uiState.value.currentGuide ?: return
        val section = guide.sections.getOrNull(_uiState.value.selectedSectionIndex) ?: return
        viewModelScope.launch {
            when (val res = questionRepository.add(text = section.question, context = guide.title)) {
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        savedMessage = "Dúvida guardada para a próxima consulta."
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        savedMessage = res.message ?: "Não foi possível guardar a dúvida."
                    )
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }
}
