package ipca.healthcode.ulscare.ocr

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executor

// Leitura 100 % local com ML Kit (DataMatrix / EAN-13 e OCR Latin).
// Fecha cada ImageProxy imediatamente após leitura; nenhuma imagem é guardada ou enviada.
class LocalScanAnalyzer {

    private val barcodeScanner : BarcodeScanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_DATA_MATRIX,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_CODE_128,
            )
            .build()
    )

    private val textRecognizer : TextRecognizer = TextRecognition.getClient(
        TextRecognizerOptions.DEFAULT_OPTIONS
    )

    @OptIn(ExperimentalGetImage::class)
    fun scanBarcodeFromProxy(
        imageProxy : ImageProxy,
        onDetected : (ParsedBarcode) -> Unit,
        onFinished : () -> Unit,
    ) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            onFinished()
            return
        }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                val parsed = barcodes.firstNotNullOfOrNull { barcode ->
                    val raw = barcode.rawValue ?: return@firstNotNullOfOrNull null
                    BarcodeParser.parse(raw, isDataMatrix = barcode.format == Barcode.FORMAT_DATA_MATRIX)
                }
                if (parsed != null) onDetected(parsed)
            }
            .addOnCompleteListener {
                imageProxy.close()
                onFinished()
            }
    }

    @OptIn(ExperimentalGetImage::class)
    fun recognizeTextFromProxy(
        imageProxy : ImageProxy,
        onResult : (String) -> Unit,
        onError : (Throwable) -> Unit,
    ) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            onError(IllegalStateException("Imagem indisponível para leitura."))
            return
        }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        textRecognizer.process(image)
            .addOnSuccessListener { visionText -> onResult(visionText.text) }
            .addOnFailureListener { err -> onError(err) }
            .addOnCompleteListener { imageProxy.close() }
    }

    fun scanFromGalleryUri(
        context : Context,
        uri : Uri,
        mode : ScanMode,
        analysisExecutor : Executor,
        mainExecutor : Executor,
        onBarcode : (ParsedBarcode) -> Unit,
        onText : (String) -> Unit,
        onError : (Throwable) -> Unit,
    ) {
        analysisExecutor.execute {
            val image = try {
                InputImage.fromFilePath(context, uri)
            } catch (e : Exception) {
                mainExecutor.execute { onError(e) }
                return@execute
            }
            if (mode == ScanMode.CODE) {
                barcodeScanner.process(image)
                    .addOnSuccessListener(mainExecutor) { barcodes ->
                        val parsed = barcodes.firstNotNullOfOrNull { barcode ->
                            val raw = barcode.rawValue ?: return@firstNotNullOfOrNull null
                            BarcodeParser.parse(raw, isDataMatrix = barcode.format == Barcode.FORMAT_DATA_MATRIX)
                        }
                        if (parsed != null) {
                            onBarcode(parsed)
                        } else {
                            // Se não encontrou código na imagem escolhida, tenta OCR como Plano B.
                            textRecognizer.process(image)
                                .addOnSuccessListener(mainExecutor) { onText(it.text) }
                                .addOnFailureListener(mainExecutor) { onError(it) }
                        }
                    }
                    .addOnFailureListener(mainExecutor) { onError(it) }
            } else {
                textRecognizer.process(image)
                    .addOnSuccessListener(mainExecutor) { onText(it.text) }
                    .addOnFailureListener(mainExecutor) { onError(it) }
            }
        }
    }

    fun close() {
        runCatching { barcodeScanner.close() }
        runCatching { textRecognizer.close() }
    }
}
