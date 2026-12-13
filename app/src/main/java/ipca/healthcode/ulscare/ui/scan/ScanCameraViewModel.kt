package ipca.healthcode.ulscare.ui.scan

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.ocr.OcrExtractor
import ipca.healthcode.ulscare.ocr.ParsedBarcode
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.repositories.LeafletCatalogRepository
import ipca.healthcode.ulscare.repositories.PendingScanDraftStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class ScanCameraViewState(
    val mode : ScanMode = ScanMode.CODE,
    val torchOn : Boolean = false,
    val wideZoom : Boolean = false,
    val isProcessing : Boolean = false,
    val error : String? = null,
)

@HiltViewModel
class ScanCameraViewModel @Inject constructor(
    private val catalog : LeafletCatalogRepository,
    private val scanDraftStore : PendingScanDraftStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanCameraViewState())
    val uiState : StateFlow<ScanCameraViewState> = _uiState
    private var modeInitialized = false
    private var handledCapture = false

    fun initMode(initialMode : ScanMode) {
        if (modeInitialized) return
        modeInitialized = true
        _uiState.value = _uiState.value.copy(mode = initialMode, error = null)
    }

    fun setMode(mode : ScanMode) {
        handledCapture = false
        _uiState.value = _uiState.value.copy(mode = mode, isProcessing = false, error = null)
    }

    fun toggleTorch() {
        _uiState.value = _uiState.value.copy(torchOn = !_uiState.value.torchOn)
    }

    fun setWideZoom(wide : Boolean) {
        _uiState.value = _uiState.value.copy(wideZoom = wide)
    }

    fun setProcessing(processing : Boolean) {
        _uiState.value = _uiState.value.copy(isProcessing = processing, error = null)
    }

    fun clearError() {
        handledCapture = false
        _uiState.value = _uiState.value.copy(error = null, isProcessing = false)
    }

    // Reativa a leitura ao regressar de ScanReviewView («Tentar novamente» ou Voltar).
    fun resetCapture() {
        handledCapture = false
        _uiState.value = _uiState.value.copy(isProcessing = false, error = null)
    }

    fun reportFailure(message : String) {
        handledCapture = false
        _uiState.value = _uiState.value.copy(isProcessing = false, error = message)
    }

    // Plano A: código DataMatrix / EAN-13 detetado pelo ML Kit local.
    fun onBarcodeDetected(parsed : ParsedBarcode, onReadyForReview : () -> Unit) {
        if (handledCapture) return
        handledCapture = true
        val draft = OcrExtractor.fromBarcode(parsed, catalog)
        scanDraftStore.setDraft(draft)
        _uiState.value = _uiState.value.copy(isProcessing = false, error = null)
        onReadyForReview()
    }

    // Plano B: texto OCR lido localmente da caixa, frasco ou receita (anonimizado de imediato).
    fun onOcrTextRecognized(rawText : String, onReadyForReview : () -> Unit) {
        if (handledCapture) return
        val draft = OcrExtractor.fromOcrText(rawText, _uiState.value.mode, catalog)
        if (draft.rawAnonymizedText.isBlank()) {
            _uiState.value = _uiState.value.copy(
                isProcessing = false,
                error = "Não foi possível ler texto nítido. Aproxime a caixa com boa luz ou escreva à mão."
            )
            return
        }
        handledCapture = true
        scanDraftStore.setDraft(draft)
        _uiState.value = _uiState.value.copy(isProcessing = false, error = null)
        onReadyForReview()
    }
}
