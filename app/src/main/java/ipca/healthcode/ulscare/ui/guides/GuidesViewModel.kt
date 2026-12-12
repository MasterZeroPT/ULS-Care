package ipca.healthcode.ulscare.ui.guides

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.GlossaryTerm
import ipca.healthcode.ulscare.models.HealthGuide
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import ipca.healthcode.ulscare.repositories.LessonsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class GuidesViewState(
    val guides : List<HealthGuide> = emptyList(),
    val terms : List<GlossaryTerm> = emptyList(),
)

@HiltViewModel
class GuidesViewModel @Inject constructor(
    lessonsRepository : LessonsRepository,
    glossaryRepository : GlossaryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GuidesViewState(
            guides = lessonsRepository.allGuides(),
            terms = glossaryRepository.allTerms(),
        )
    )
    val uiState : StateFlow<GuidesViewState> = _uiState
}
