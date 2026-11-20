package ipca.healthcode.ulscare.ui.scan

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.ZoomSuggestionOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Leaflet
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.NextDose
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun ScanView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onScreenText : (String) -> Unit = {}
){
    val viewModel : ScanViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var hasCamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCamera = granted }

    LaunchedEffect(Unit) {
        viewModel.fetchNextDose()
        if (!hasCamera) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(uiState.nextDose) {
        val next = uiState.nextDose
        onScreenText(
            if (next != null) "Aponte a câmara ao código quadrado da caixa de ${next.medication.name}, toma das ${next.time}."
            else "Aponte a câmara ao código quadrado da caixa."
        )
    }

    ScanViewContent(
        modifier = modifier,
        uiState = uiState,
        camera = {
            if (hasCamera) CameraWithReticle(onCode = viewModel::onCode)
            else Text("Sem acesso à câmara.", color = Color.White)
        },
        onTaken = viewModel::registerTaken,
        onListen = { text -> Speaker.speak(text) },
        onScanAgain = viewModel::scanAgain,
        onReadText = { navController.navigate(Screen.Prescription.route) }
    )
}

// Pré-visualização da câmara (CameraX) + leitura de códigos com o ML Kit, tudo no telemóvel.
// O ML Kit só lê o DataMatrix quando o código cruza o centro da imagem:
// por isso desenhamos uma mira ao centro e deixamos o ML Kit aproximar a imagem (zoom automático).
@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraWithReticle(onCode : (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember { LifecycleCameraController(context) }

    DisposableEffect(lifecycleOwner) {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_DATA_MATRIX, Barcode.FORMAT_EAN_13)
            .setZoomSuggestionOptions(
                ZoomSuggestionOptions.Builder { zoomRatio ->
                    controller.setZoomRatio(zoomRatio)
                    true
                }.setMaxSupportedZoomRatio(4f).build()
            )
            .build()
        val scanner = BarcodeScanning.getClient(options)
        val executor = ContextCompat.getMainExecutor(context)

        controller.setImageAnalysisAnalyzer(executor) { imageProxy ->
            val mediaImage = imageProxy.image
            if (mediaImage == null) {
                imageProxy.close()
                return@setImageAnalysisAnalyzer
            }
            scanner.process(InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees))
                .addOnSuccessListener { codes ->
                    codes.firstOrNull()?.rawValue?.let(onCode)
                }
                .addOnCompleteListener { imageProxy.close() }
        }
        controller.bindToLifecycle(lifecycleOwner)

        onDispose {
            controller.unbind()
            scanner.close()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    // TextureView: respeita o recorte arredondado da moldura
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    this.controller = controller
                }
            }
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .border(3.dp, Color.White, RoundedCornerShape(16.dp))
        )
    }
}

@Composable
fun ScanViewContent(
    modifier: Modifier = Modifier,
    uiState : ScanViewState = ScanViewState(),
    camera : @Composable () -> Unit = {},
    onTaken : () -> Unit = {},
    onListen : (String) -> Unit = {},
    onScanAgain : () -> Unit = {},
    onReadText : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        uiState.nextDose?.let {
            Text(
                "Toma das ${it.time}: ${it.medication.name}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        val leaflet = uiState.leaflet
        if (leaflet == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1F2A2A)),
                contentAlignment = Alignment.Center
            ) {
                camera()
            }
            Text(
                "Ponha o código quadrado da caixa dentro da moldura.",
                style = MaterialTheme.typography.bodyLarge
            )
            if (uiState.isLoading) CircularProgressIndicator()
            uiState.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onReadText) {
                Text("Não encontro o código · ler o texto")
            }
            Text(
                "A leitura é feita no telemóvel e funciona sem Internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        } else {
            val title = when {
                uiState.isRightBox -> "É a caixa certa"
                uiState.matched != null -> "Esta caixa não é a da próxima toma"
                else -> "Esta caixa não está na sua lista"
            }
            val instructions = uiState.matched?.instructions?.ifBlank { null } ?: leaflet.howToTake ?: ""
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (uiState.isRightBox) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.errorContainer,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text("${leaflet.name} ${leaflet.dose ?: ""}", style = MaterialTheme.typography.bodyLarge)
            }
            Text("Como tomar: $instructions", style = MaterialTheme.typography.bodyLarge)
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onListen("$title. ${leaflet.name}. Como tomar: $instructions") }
            ) {
                Text("Ouvir a instrução")
            }
            if (uiState.isRightBox && !uiState.registered) {
                Button(modifier = Modifier.fillMaxWidth(), onClick = onTaken) {
                    Text("Sim, já tomei")
                }
            }
            if (uiState.registered) Text("Toma registada.", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onScanAgain) {
                Text("Ler outra caixa")
            }
            Text(
                "Nome e dosagem a partir do código da caixa e dos dados oficiais (${leaflet.source ?: "Infomed"}).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ScanViewPreview() {
    val medication = Medication(id = "1", name = "Sinvastatina 20 mg", instructions = "1 comprimido ao jantar")
    ULSCareTheme {
        ScanViewContent(
            uiState = ScanViewState(
                nextDose = NextDose(medication, "20:00"),
                leaflet = Leaflet(name = "Sinvastatina", dose = "20 mg"),
                matched = medication,
                isRightBox = true
            )
        )
    }
}
