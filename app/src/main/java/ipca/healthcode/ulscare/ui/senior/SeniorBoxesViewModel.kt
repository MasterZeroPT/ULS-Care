package ipca.healthcode.ulscare.ui.senior

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.ui.theme.boxColorLabelPt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class SeniorBoxesViewState(
    val active : List<Medication> = emptyList(),
    val paused : List<Medication> = emptyList(),
    val speechSummary : String = "",
    val isLoading : Boolean = true,
)

@HiltViewModel
class SeniorBoxesViewModel @Inject constructor(
    medicationRepository : MedicationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SeniorBoxesViewState())
    val uiState : StateFlow<SeniorBoxesViewState> = _uiState

    init {
        medicationRepository.observeAll().onEach { all ->
            val active = all.filter { it.status == MedicationStatus.ATIVO }
            val paused = all.filter { it.status != MedicationStatus.ATIVO }
            _uiState.value = SeniorBoxesViewState(
                active = active,
                paused = paused,
                speechSummary = buildSpeech(active),
                isLoading = false,
            )
        }.launchIn(viewModelScope)
    }

    companion object {
        fun medicationSpeech(med : Medication) : String {
            val name = med.activeIngredient.ifBlank { med.name }
            val color = boxColorLabelPt(med.colorHex)
            val days = med.daysRemaining()
            val stockText = when {
                days == null -> "Tem ${med.stockQty} unidades em casa."
                days <= 0 -> "Atenção: acabou em casa."
                days == 1 -> "Atenção: só dá para 1 dia em casa."
                else -> "Dá para $days dias em casa."
            }
            val purposeText = if (med.purpose.isNotBlank()) "Serve para ${med.purpose}. " else ""
            return "$name ${med.strength}, $color. $purposeText${med.dose}. $stockText"
        }

        private fun buildSpeech(active : List<Medication>) : String {
            if (active.isEmpty()) return "As minhas caixas. Ainda não tem medicamentos registados."
            val names = active.joinToString(", ") { "${it.activeIngredient.ifBlank { it.name }} ${it.strength}".trim() }
            return "Tem ${active.size} medicamentos ativos: $names. Toque no ícone de som de cada caixa para ouvir os detalhes."
        }
    }
}
