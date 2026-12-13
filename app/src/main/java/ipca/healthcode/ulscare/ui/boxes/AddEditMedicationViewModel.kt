package ipca.healthcode.ulscare.ui.boxes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.PendingMedicationDraftStore
import ipca.healthcode.ulscare.repositories.ResultWrapper
import ipca.healthcode.ulscare.repositories.SaveMedicationOutcome
import ipca.healthcode.ulscare.toMinutesOfDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class AddEditMedicationViewState(
    val id : String = "",
    val name : String = "",
    val activeIngredient : String = "",
    val strength : String = "",
    val purpose : String = "",
    val form : String = "",
    val dose : String = "",
    val instructions : String = "",
    val asNeeded : Boolean = false,
    val moments : List<DayMoment> = listOf(DayMoment.MANHA),
    val times : List<String> = listOf("08:00"),
    val newTimeInput : String = "",
    val stockQtyText : String = "20",
    val stockAlertAt : Int = 7,
    val status : MedicationStatus = MedicationStatus.ATIVO,
    val colorHex : Long = 0xFF1A5F54L,
    val photoText : String = "",
    val barcodeGtin : String? = null,
    val source : String = "Registo manual",
    val createdAt : Long = 0L,
    val error : String? = null,
    val isEditing : Boolean = false,
)

@HiltViewModel
class AddEditMedicationViewModel @Inject constructor(
    private val medicationRepository : MedicationRepository,
    private val draftStore : PendingMedicationDraftStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditMedicationViewState())
    val uiState : StateFlow<AddEditMedicationViewState> = _uiState
    private var loadedId : String? = null

    fun loadIfEditing(medicationId : String?) {
        if (medicationId.isNullOrBlank() || loadedId == medicationId) return
        loadedId = medicationId
        viewModelScope.launch {
            val med = medicationRepository.getByIdOnce(medicationId) ?: return@launch
            _uiState.value = AddEditMedicationViewState(
                id = med.id,
                name = med.name,
                activeIngredient = med.activeIngredient,
                strength = med.strength,
                purpose = med.purpose,
                form = med.form,
                dose = med.dose,
                instructions = med.instructions,
                asNeeded = med.asNeeded,
                moments = med.moments,
                times = med.times,
                stockQtyText = med.stockQty.toString(),
                stockAlertAt = med.stockAlertAt,
                status = med.status,
                colorHex = med.colorHex,
                photoText = med.photoText,
                barcodeGtin = med.barcodeGtin,
                source = med.source,
                createdAt = med.createdAt,
                isEditing = true,
            )
        }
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

    fun updatePurpose(value : String) {
        _uiState.value = _uiState.value.copy(purpose = value, error = null)
    }

    fun updateDose(value : String) {
        _uiState.value = _uiState.value.copy(dose = value, error = null)
    }

    fun updateInstructions(value : String) {
        _uiState.value = _uiState.value.copy(instructions = value, error = null)
    }

    fun updateStockQty(value : String) {
        val digits = value.filter { it.isDigit() }.take(4)
        _uiState.value = _uiState.value.copy(stockQtyText = digits, error = null)
    }

    fun setAsNeeded(value : Boolean) {
        _uiState.value = _uiState.value.copy(asNeeded = value, error = null)
    }

    fun toggleMoment(moment : DayMoment) {
        val s = _uiState.value
        val nextMoments = if (moment in s.moments) s.moments - moment else s.moments + moment
        val nextTimes = if (moment in s.moments) {
            s.times - moment.defaultTime
        } else {
            (s.times + moment.defaultTime).distinct().sorted()
        }
        _uiState.value = s.copy(moments = nextMoments, times = nextTimes, error = null)
    }

    fun updateNewTimeInput(value : String) {
        _uiState.value = _uiState.value.copy(newTimeInput = value.take(5), error = null)
    }

    fun addCustomTime() {
        val s = _uiState.value
        val mins = s.newTimeInput.toMinutesOfDay()
        if (mins == null) {
            _uiState.value = s.copy(error = "Escreva a hora no formato HH:mm (ex.: 14:30).")
            return
        }
        val formatted = "%02d:%02d".format(Locale.ROOT, mins / 60, mins % 60)
        _uiState.value = s.copy(
            times = (s.times + formatted).distinct().sorted(),
            newTimeInput = "",
            error = null
        )
    }

    fun removeTime(time : String) {
        val s = _uiState.value
        _uiState.value = s.copy(times = s.times - time)
    }

    fun save(
        onSaved : () -> Unit,
        onDuplicate : () -> Unit,
    ) {
        val s = _uiState.value
        val ingredient = s.activeIngredient.trim().ifBlank { s.name.trim() }
        val name = s.name.trim().ifBlank { ingredient }
        if (ingredient.isBlank()) {
            _uiState.value = s.copy(error = "Indique o nome ou princípio ativo do medicamento.")
            return
        }
        if (s.dose.isBlank()) {
            _uiState.value = s.copy(error = "Indique a dose ou instrução de toma.")
            return
        }
        if (!s.asNeeded && s.times.isEmpty()) {
            _uiState.value = s.copy(error = "Escolha pelo menos uma hora de toma ou marque «Se necessário».")
            return
        }

        val medication = Medication(
            id = s.id,
            name = name,
            activeIngredient = ingredient,
            strength = s.strength.trim(),
            purpose = s.purpose.trim(),
            form = s.form,
            dose = s.dose.trim(),
            instructions = s.instructions.trim(),
            moments = if (s.asNeeded) emptyList() else s.moments,
            times = if (s.asNeeded) emptyList() else s.times,
            asNeeded = s.asNeeded,
            status = s.status,
            stockQty = s.stockQtyText.toIntOrNull() ?: 0,
            stockAlertAt = s.stockAlertAt,
            colorHex = s.colorHex,
            photoText = s.photoText,
            barcodeGtin = s.barcodeGtin,
            source = s.source.ifBlank { "Registo manual" },
            createdAt = s.createdAt,
        )

        viewModelScope.launch {
            when (val res = medicationRepository.save(medication, allowDuplicate = false)) {
                is ResultWrapper.Success -> when (val outcome = res.data) {
                    is SaveMedicationOutcome.Saved -> onSaved()
                    is SaveMedicationOutcome.DuplicateFound -> {
                        draftStore.setConflict(outcome.candidate, outcome.existing.first())
                        onDuplicate()
                    }
                    null -> _uiState.value = s.copy(error = "Não foi possível guardar.")
                }
                is ResultWrapper.Error -> _uiState.value = s.copy(error = res.message)
                is ResultWrapper.Loading -> Unit
            }
        }
    }
}
