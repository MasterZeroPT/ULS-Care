package ipca.healthcode.ulscare.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.GlossaryTerm
import ipca.healthcode.ulscare.models.HealthGuide
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import ipca.healthcode.ulscare.repositories.LessonsRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import javax.inject.Inject

data class SearchViewState(
    val query : String = "",
    val medications : List<Medication> = emptyList(),
    val guides : List<HealthGuide> = emptyList(),
    val terms : List<GlossaryTerm> = emptyList(),
    val questions : List<Question> = emptyList(),
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val questionRepository : QuestionRepository,
    private val lessonsRepository : LessonsRepository,
    private val glossaryRepository : GlossaryRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val _uiState = MutableStateFlow(SearchViewState())
    val uiState : StateFlow<SearchViewState> = _uiState

    init {
        combine(
            queryFlow,
            medicationRepository.observeAll(),
            questionRepository.observeAll(),
        ) { rawQuery, meds, questions ->
            val q = rawQuery.trim()
            val filteredMeds = if (q.isBlank()) meds else meds.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.activeIngredient.contains(q, ignoreCase = true) ||
                    it.purpose.contains(q, ignoreCase = true)
            }
            val filteredQuestions = if (q.isBlank()) questions else questions.filter {
                it.text.contains(q, ignoreCase = true) ||
                    it.context.contains(q, ignoreCase = true)
            }
            _uiState.value = SearchViewState(
                query = rawQuery,
                medications = filteredMeds,
                guides = lessonsRepository.search(q),
                terms = glossaryRepository.search(q),
                questions = filteredQuestions,
            )
        }.launchIn(viewModelScope)
    }

    fun onQueryChange(query : String) {
        queryFlow.value = query
    }
}
