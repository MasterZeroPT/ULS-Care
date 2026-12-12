package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.models.Medication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class DuplicateConflict(
    val candidate : Medication,
    val existing : Medication,
)

// Guarda temporariamente o conflito de princípio ativo entre o formulário e o aviso de duplicação.
@Singleton
class PendingMedicationDraftStore @Inject constructor() {

    private val _conflict = MutableStateFlow<DuplicateConflict?>(null)
    val conflict : StateFlow<DuplicateConflict?> = _conflict

    fun setConflict(candidate : Medication, existing : Medication) {
        _conflict.value = DuplicateConflict(candidate = candidate, existing = existing)
    }

    fun clear() {
        _conflict.value = null
    }
}
