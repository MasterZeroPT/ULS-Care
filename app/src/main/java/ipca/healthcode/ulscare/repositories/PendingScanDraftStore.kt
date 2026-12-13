package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.ocr.ScanDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

// Guarda temporariamente em memória o rascunho lido pela câmara/OCR até à revisão humana.
@Singleton
class PendingScanDraftStore @Inject constructor() {

    private val _draft = MutableStateFlow<ScanDraft?>(null)
    val draft : StateFlow<ScanDraft?> = _draft

    fun setDraft(draft : ScanDraft) {
        _draft.value = draft
    }

    fun clear() {
        _draft.value = null
    }
}
