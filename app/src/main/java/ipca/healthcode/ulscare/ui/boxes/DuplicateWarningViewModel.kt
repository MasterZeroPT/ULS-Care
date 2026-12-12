package ipca.healthcode.ulscare.ui.boxes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.DuplicateConflict
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.PendingMedicationDraftStore
import ipca.healthcode.ulscare.repositories.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DuplicateWarningViewState(
    val conflict : DuplicateConflict? = null,
    val hasPendingCandidate : Boolean = false,
)

@HiltViewModel
class DuplicateWarningViewModel @Inject constructor(
    private val draftStore : PendingMedicationDraftStore,
    private val medicationRepository : MedicationRepository,
    private val questionRepository : QuestionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DuplicateWarningViewState())
    val uiState : StateFlow<DuplicateWarningViewState> = _uiState

    init {
        draftStore.conflict.onEach { pending ->
            if (pending != null) {
                _uiState.value = DuplicateWarningViewState(conflict = pending, hasPendingCandidate = true)
            } else {
                // Comparador demonstrativo quando aberto pelo menu «Mudaram a caixa? Comparar».
                val paracetamol = medicationRepository.getActiveOnce()
                    .firstOrNull { it.activeIngredient.contains("paracetamol", ignoreCase = true) }
                val existing = paracetamol ?: Medication(
                    id = "demo-existing",
                    name = "Ben-u-ron 500 mg",
                    activeIngredient = "Paracetamol",
                    strength = "500 mg",
                    dose = "Tomar conforme receita",
                    colorHex = 0xFF2B6699L,
                )
                val demoCandidate = Medication(
                    id = "",
                    name = "Paracetamol Genérico 500 mg",
                    activeIngredient = existing.activeIngredient,
                    strength = existing.strength.ifBlank { "500 mg" },
                    dose = "Não tome as duas juntas!",
                    colorHex = 0xFFD97706L,
                )
                _uiState.value = DuplicateWarningViewState(
                    conflict = DuplicateConflict(candidate = demoCandidate, existing = existing),
                    hasPendingCandidate = false,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun saveAnyway(onSaved : () -> Unit) {
        val state = _uiState.value
        if (!state.hasPendingCandidate) return
        val candidate = state.conflict?.candidate ?: return
        viewModelScope.launch {
            medicationRepository.save(candidate, allowDuplicate = true)
            draftStore.clear()
            onSaved()
        }
    }

    fun saveQuestionForNurseOrDoctor(onDone : () -> Unit) {
        val state = _uiState.value
        if (!state.hasPendingCandidate) return
        val conflict = state.conflict ?: return
        viewModelScope.launch {
            val ing = conflict.existing.activeIngredient.ifBlank { conflict.existing.name }
            questionRepository.add(
                text = "Tenho duas caixas com o mesmo princípio ativo ($ing: «${conflict.existing.name}» e «${conflict.candidate.name}»). Qual devo tomar?",
                context = "Alerta de duplicação · $ing",
            )
            draftStore.clear()
            onDone()
        }
    }

    fun cancel(onBack : () -> Unit) {
        draftStore.clear()
        onBack()
    }
}
