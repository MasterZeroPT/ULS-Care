package ipca.healthcode.ulscare.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.ocr.ScanOrigin
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.PendingMedicationDraftStore
import ipca.healthcode.ulscare.repositories.PendingScanDraftStore
import ipca.healthcode.ulscare.repositories.ResultWrapper
import ipca.healthcode.ulscare.repositories.SaveMedicationOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScanReviewViewState(
    val origin : ScanOrigin = ScanOrigin.OCR_BOX,
    val mode : ScanMode = ScanMode.BOX,
    val name : String = "",
    val activeIngredient : String = "",
    val strength : String = "",
    val purpose : String = "",
    val dose : String = "",
    val instructions : String = "",
    val asNeeded : Boolean = false,
    val moments : List<DayMoment> = listOf(DayMoment.MANHA),
    val times : List<String> = listOf("08:00"),
    val barcodeGtin : String? = null,
    val expiryDate : String? = null,
    val batchNumber : String? = null,
    val rawAnonymizedText : String = "",
    val removedPersonalData : List<String> = emptyList(),
    val catalogMatched : Boolean = false,
    val lowConfidence : Boolean = false,
    val confirmedByHuman : Boolean = false,
    val error : String? = null,
    val hasDraft : Boolean = false,
)

@HiltViewModel
class ScanReviewViewModel @Inject constructor(
    private val scanDraftStore : PendingScanDraftStore,
    private val medicationRepository : MedicationRepository,
    private val duplicateDraftStore : PendingMedicationDraftStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanReviewViewState())
    val uiState : StateFlow<ScanReviewViewState> = _uiState

    init {
        scanDraftStore.draft.onEach { draft ->
            if (draft != null) {
                _uiState.value = ScanReviewViewState(
                    origin = draft.origin,
                    mode = draft.mode,
                    name = draft.name,
                    activeIngredient = draft.activeIngredient,
                    strength = draft.strength,
                    purpose = draft.purpose,
                    dose = draft.dose,
                    instructions = draft.instructions,
                    asNeeded = draft.asNeeded,
                    moments = draft.moments,
                    times = draft.times,
                    barcodeGtin = draft.barcodeGtin,
                    expiryDate = draft.expiryDate,
                    batchNumber = draft.batchNumber,
                    rawAnonymizedText = draft.rawAnonymizedText,
                    removedPersonalData = draft.removedPersonalData,
                    catalogMatched = draft.catalogMatched,
                    lowConfidence = draft.lowConfidence,
                    confirmedByHuman = false,
                    error = null,
                    hasDraft = true,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun updateName(value : String) {
        _uiState.value = _uiState.value.copy(name = value, error = null)
    }

    fun updateActiveIngredient(value : String) {
        _uiState.value = _uiState.value.copy(activeIngredient = value, error = null)
    }

    fun updateStrength(value : String) {
        _uiState.value = _uiState.value.copy(strength = value, error = null)
    }

    fun updateDose(value : String) {
        _uiState.value = _uiState.value.copy(dose = value, error = null)
    }

    fun setAsNeeded(value : Boolean) {
        val s = _uiState.value
        val nextMoments = if (value) emptyList() else s.moments.ifEmpty { listOf(DayMoment.MANHA) }
        val nextTimes = if (value) emptyList() else nextMoments.map { it.defaultTime }
        _uiState.value = s.copy(asNeeded = value, moments = nextMoments, times = nextTimes, error = null)
    }

    fun toggleMoment(moment : DayMoment) {
        val s = _uiState.value
        val nextMoments = if (moment in s.moments) s.moments - moment else s.moments + moment
        val nextTimes = nextMoments.map { it.defaultTime }.distinct().sorted()
        _uiState.value = s.copy(moments = nextMoments, times = nextTimes, error = null)
    }

    fun toggleHumanConfirmation() {
        _uiState.value = _uiState.value.copy(
            confirmedByHuman = !_uiState.value.confirmedByHuman,
            error = null
        )
    }

    fun cancel(onBack : () -> Unit) {
        scanDraftStore.clear()
        onBack()
    }

    // Só grava após confirmação humana explícita; corre verificação de princípio ativo duplicado e agenda alarmes.
    fun confirmAndCompare(
        onSaved : () -> Unit,
        onDuplicate : () -> Unit,
    ) {
        val s = _uiState.value
        if (!s.confirmedByHuman) {
            _uiState.value = s.copy(error = "Confirme primeiro que verificou os dados com a receita ou o farmacêutico.")
            return
        }
        val ingredient = s.activeIngredient.trim().ifBlank { s.name.trim() }
        val name = s.name.trim().ifBlank { ingredient }
        if (ingredient.isBlank()) {
            _uiState.value = s.copy(error = "Indique o nome ou princípio ativo do medicamento.")
            return
        }
        val dose = s.dose.trim().ifBlank {
            if (s.asNeeded) "Tomar apenas se necessário" else "Tomar conforme indicação médica"
        }
        if (!s.asNeeded && s.times.isEmpty()) {
            _uiState.value = s.copy(error = "Escolha pelo menos um momento do dia ou marque «Se necessário».")
            return
        }

        val sourceMeta = buildList {
            add(s.origin.sourceLabel)
            if (!s.expiryDate.isNullOrBlank()) add("Val. ${s.expiryDate}")
            if (!s.batchNumber.isNullOrBlank()) add("Lote ${s.batchNumber}")
        }.joinToString(" · ")

        val medication = Medication(
            id = "",
            name = name,
            activeIngredient = ingredient,
            strength = s.strength.trim(),
            purpose = s.purpose.trim(),
            dose = dose,
            instructions = s.instructions.trim(),
            moments = if (s.asNeeded) emptyList() else s.moments,
            times = if (s.asNeeded) emptyList() else s.times,
            asNeeded = s.asNeeded,
            status = MedicationStatus.ATIVO,
            stockQty = 20,
            photoText = s.rawAnonymizedText,
            barcodeGtin = s.barcodeGtin,
            source = sourceMeta,
        )

        viewModelScope.launch {
            when (val res = medicationRepository.save(medication, allowDuplicate = false)) {
                is ResultWrapper.Success -> when (val outcome = res.data) {
                    is SaveMedicationOutcome.Saved -> {
                        scanDraftStore.clear()
                        onSaved()
                    }
                    is SaveMedicationOutcome.DuplicateFound -> {
                        scanDraftStore.clear()
                        duplicateDraftStore.setConflict(outcome.candidate, outcome.existing.first())
                        onDuplicate()
                    }
                    null -> _uiState.value = s.copy(error = "Não foi possível guardar o medicamento.")
                }
                is ResultWrapper.Error -> _uiState.value = s.copy(error = res.message)
                is ResultWrapper.Loading -> Unit
            }
        }
    }
}
