package ipca.healthcode.ulscare.ui.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ocr.LocalScanAnalyzer
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.lock.findActivity
import ipca.healthcode.ulscare.ui.preview.UlsPreview
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsCameraColors
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

// Câmara local (CameraX + ML Kit) fiel aos mockups claro-cam-code, claro-cam-box e claro-cam-rx.
// Toda a leitura (DataMatrix/EAN-13 e OCR) corre no telemóvel; nenhuma foto é gravada ou enviada.
@Composable
fun ScanCameraView(
    initialMode : ScanMode,
    onBack : () -> Unit,
    onReadyForReview : () -> Unit,
    onManualEntry : () -> Unit,
) {
    val viewModel : ScanCameraViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(initialMode) {
        viewModel.initMode(initialMode)
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }

    // Ao regressar de ScanReviewView («Tentar novamente» / Voltar) ou das Definições do Android,
    // reativa a leitura da câmara e reavalia a permissão CAMERA.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.resetCapture()
        hasCameraPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequested = true
    }

    val analyzer = remember { LocalScanAnalyzer() }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    DisposableEffect(Unit) {
        onDispose {
            analyzer.close()
            analysisExecutor.shutdown()
        }
    }

    // Photo Picker do sistema (funciona sem pedir permissão extra de armazenamento nem de câmara).
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.setProcessing(true)
        analyzer.scanFromGalleryUri(
            context = context,
            uri = uri,
            mode = uiState.mode,
            analysisExecutor = analysisExecutor,
            mainExecutor = mainExecutor,
            onBarcode = { parsed ->
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                viewModel.onBarcodeDetected(parsed, onReadyForReview)
            },
            onText = { text ->
                viewModel.onOcrTextRecognized(text, onReadyForReview)
            },
            onError = {
                viewModel.reportFailure("Não foi possível ler a imagem escolhida. Tente outra foto ou escreva à mão.")
            },
        )
    }

    val openGallery = {
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    if (!hasCameraPermission) {
        CameraPermissionFallback(
            alreadyDenied = permissionRequested,
            onRequestPermission = {
                val activity = context.findActivity()
                val permanentlyDenied = permissionRequested &&
                    activity != null &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
                if (permanentlyDenied) {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            "package:${context.packageName}".toUri()
                        )
                    )
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onPickFromGallery = openGallery,
            onManualEntry = onManualEntry,
            onBack = onBack,
        )
        return
    }

    val cameraRef = remember { mutableStateOf<Camera?>(null) }
    val imageCaptureRef = remember { mutableStateOf<ImageCapture?>(null) }
    val frameBusy = remember { AtomicBoolean(false) }

    LaunchedEffect(uiState.torchOn, cameraRef.value) {
        runCatching { cameraRef.value?.cameraControl?.enableTorch(uiState.torchOn) }
    }

    LaunchedEffect(uiState.wideZoom, cameraRef.value) {
        val cam = cameraRef.value ?: return@LaunchedEffect
        val minZoom = cam.cameraInfo.zoomState.value?.minZoomRatio ?: 1f
        val target = if (uiState.wideZoom && minZoom < 0.95f) minZoom.coerceAtLeast(0.5f) else 1f
        runCatching { cam.cameraControl.setZoomRatio(target) }
    }

    val captureForOcr = {
        val capture = imageCaptureRef.value
        if (capture == null) {
            viewModel.reportFailure("A câmara ainda está a iniciar. Tente novamente.")
        } else if (!uiState.isProcessing) {
            viewModel.setProcessing(true)
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            capture.takePicture(
                analysisExecutor,
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image : ImageProxy) {
                        analyzer.recognizeTextFromProxy(
                            imageProxy = image,
                            onResult = { text ->
                                mainExecutor.execute {
                                    viewModel.onOcrTextRecognized(text, onReadyForReview)
                                }
                            },
                            onError = {
                                mainExecutor.execute {
                                    viewModel.reportFailure("Não foi possível ler o texto. Tente aproximar com boa luz.")
                                }
                            }
                        )
                    }

                    override fun onError(exception : ImageCaptureException) {
                        mainExecutor.execute {
                            viewModel.reportFailure("Não foi possível captar a imagem. Tente novamente ou escreva à mão.")
                        }
                    }
                }
            )
        }
    }

    ScanCameraContent(
        uiState = uiState,
        onBack = onBack,
        onToggleTorch = viewModel::toggleTorch,
        onSetMode = viewModel::setMode,
        onSetWideZoom = viewModel::setWideZoom,
        onCapture = captureForOcr,
        onPickFromGallery = openGallery,
        onManualEntry = onManualEntry,
        onClearError = viewModel::clearError,
        cameraSurface = { mod, detectBarcodes ->
            CameraPreviewSurface(
                mode = uiState.mode,
                analyzer = analyzer,
                analysisExecutor = analysisExecutor,
                frameBusy = frameBusy,
                onCameraBound = { cam, capture ->
                    cameraRef.value = cam
                    imageCaptureRef.value = capture
                },
                onBarcode = { parsed ->
                    if (detectBarcodes) {
                        mainExecutor.execute {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            viewModel.onBarcodeDetected(parsed, onReadyForReview)
                        }
                    }
                },
                onCameraError = { msg -> viewModel.reportFailure(msg) },
                modifier = mod,
            )
        },
    )
}

@Composable
fun ScanCameraContent(
    uiState : ScanCameraViewState,
    onBack : () -> Unit = {},
    onToggleTorch : () -> Unit = {},
    onSetMode : (ScanMode) -> Unit = {},
    onSetWideZoom : (Boolean) -> Unit = {},
    onCapture : () -> Unit = {},
    onPickFromGallery : () -> Unit = {},
    onManualEntry : () -> Unit = {},
    onClearError : () -> Unit = {},
    cameraSurface : @Composable (Modifier, Boolean) -> Unit = { mod, _ ->
        Box(mod.background(UlsCameraColors.viewfinderFallback))
    },
) {
    val isCodeMode = uiState.mode == ScanMode.CODE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isCodeMode) UlsCameraColors.codeBackdrop else UlsCameraColors.backdrop)
    ) {
        if (isCodeMode) {
            // Modo Código (Plano A): visor a ecrã inteiro com mira central recortada (claro-cam-code.png).
            cameraSurface(Modifier.fillMaxSize(), true)
            CodeModeOverlay(
                torchOn = uiState.torchOn,
                onBack = onBack,
                onToggleTorch = onToggleTorch,
                onSwitchToBox = { onSetMode(ScanMode.BOX) },
                onPickFromGallery = onPickFromGallery,
                onManualEntry = onManualEntry,
            )
        } else {
            // Modo Caixa / Receita (Plano B): visor arredondado + zoom .5x/1x + barra de disparo (claro-cam-box / claro-cam-rx).
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                CameraTopBar(
                    torchOn = uiState.torchOn,
                    onBack = onBack,
                    onToggleTorch = onToggleTorch,
                    onPickFromGallery = onPickFromGallery,
                )
                Spacer(Modifier.height(10.dp))

                // Visor arredondado com instruções e zoom .5x / 1x no fundo do cartão
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(SquircleShape(28.dp))
                        .background(UlsCameraColors.viewfinderFallback)
                ) {
                    cameraSurface(Modifier.fillMaxSize(), false)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(UlsCameraColors.scrim)
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (uiState.mode == ScanMode.PRESCRIPTION) "Fotografe a receita" else "Fotografe a caixa",
                            style = Uls.type.title,
                            color = UlsCameraColors.ink,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (uiState.mode == ScanMode.PRESCRIPTION) {
                                "A receita em papel, com os medicamentos à vista."
                            } else {
                                "A frente da caixa, com o nome e a dose à vista."
                            },
                            style = Uls.type.sub,
                            color = UlsCameraColors.inkSub,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        ZoomSelector(
                            wideZoom = uiState.wideZoom,
                            onSelectWide = onSetWideZoom,
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                // Barra inferior: alternar modo à esquerda, obturador ao centro, Código à direita
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CameraModeCircleButton(
                        icon = if (uiState.mode == ScanMode.PRESCRIPTION) R.drawable.ph_package_fill else R.drawable.ph_file_text_fill,
                        label = if (uiState.mode == ScanMode.PRESCRIPTION) "Caixa" else "Receita",
                        onClick = {
                            onSetMode(
                                if (uiState.mode == ScanMode.PRESCRIPTION) ScanMode.BOX else ScanMode.PRESCRIPTION
                            )
                        },
                    )
                    ShutterButton(
                        isProcessing = uiState.isProcessing,
                        onClick = onCapture,
                    )
                    CameraModeCircleButton(
                        icon = R.drawable.ph_barcode_bold,
                        label = "Código",
                        onClick = { onSetMode(ScanMode.CODE) },
                    )
                }

                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(role = Role.Button, onClick = onManualEntry),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Prefiro escrever à mão",
                        style = Uls.type.sub.copy(textDecoration = TextDecoration.Underline),
                        color = UlsCameraColors.inkSub,
                    )
                }
            }
        }

        if (uiState.isProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(UlsCameraColors.scrim),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = UlsCameraColors.ink)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "A ler localmente neste telemóvel…",
                        style = Uls.type.bodyStrong,
                        color = UlsCameraColors.ink
                    )
                }
            }
        }

        uiState.error?.let { err ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(16.dp)
            ) {
                UlsCard(contentPadding = 16.dp) {
                    Text("Leitura pouco nítida", style = Uls.type.headline, color = Uls.colors.ink)
                    Spacer(Modifier.height(4.dp))
                    Text(err, style = Uls.type.sub, color = Uls.colors.ink2)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryButton(
                            text = "Escrever à mão",
                            onClick = onManualEntry,
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryButton(
                            text = "Tentar novamente",
                            onClick = onClearError,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewSurface(
    mode : ScanMode,
    analyzer : LocalScanAnalyzer,
    analysisExecutor : java.util.concurrent.ExecutorService,
    frameBusy : AtomicBoolean,
    onCameraBound : (Camera, ImageCapture) -> Unit,
    onBarcode : (ipca.healthcode.ulscare.ocr.ParsedBarcode) -> Unit,
    onCameraError : (String) -> Unit,
    modifier : Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    DisposableEffect(lifecycleOwner, mode) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        var cameraProvider : ProcessCameraProvider? = null
        var disposed = false

        val listener = Runnable {
            if (disposed) return@Runnable
            runCatching {
                val provider = providerFuture.get()
                if (disposed) return@Runnable
                cameraProvider = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                provider.unbindAll()
                val camera = if (mode == ScanMode.CODE) {
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                        if (!frameBusy.compareAndSet(false, true)) {
                            imageProxy.close()
                            return@setAnalyzer
                        }
                        analyzer.scanBarcodeFromProxy(
                            imageProxy = imageProxy,
                            onDetected = onBarcode,
                            onFinished = { frameBusy.set(false) },
                        )
                    }
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capture,
                        analysis,
                    )
                } else {
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capture,
                    )
                }
                boundCamera = camera
                onCameraBound(camera, capture)
            }.onFailure {
                if (!disposed) {
                    onCameraError("Não foi possível abrir a câmara deste dispositivo. Pode escolher uma foto ou escrever à mão.")
                }
            }
        }

        providerFuture.addListener(listener, mainExecutor)
        onDispose {
            disposed = true
            runCatching { cameraProvider?.unbindAll() }
        }
    }

    AndroidView(
        factory = {
            previewView.apply {
                setOnTouchListener { view, event ->
                    if (event.action == MotionEvent.ACTION_UP) {
                        val point = meteringPointFactory.createPoint(event.x, event.y)
                        val action = FocusMeteringAction.Builder(point).build()
                        runCatching { boundCamera?.cameraControl?.startFocusAndMetering(action) }
                        view.performClick()
                    }
                    true
                }
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun CodeModeOverlay(
    torchOn : Boolean,
    onBack : () -> Unit,
    onToggleTorch : () -> Unit,
    onSwitchToBox : () -> Unit,
    onPickFromGallery : () -> Unit,
    onManualEntry : () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        // Scrim escuro com janela transparente arredondada e 4 cantos brancos (claro-cam-code.png).
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = UlsCameraColors.scrim)
            val boxW = (size.width * 0.80f).coerceAtMost(320.dp.toPx())
            val boxH = (boxW * 0.58f).coerceAtLeast(168.dp.toPx())
            val left = (size.width - boxW) / 2f
            val top = (size.height - boxH) / 2f
            val radius = 22.dp.toPx()

            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(radius, radius),
                blendMode = BlendMode.Clear,
            )

            // Contorno dos cantos da mira (branco limpo)
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            val cornerLen = 36.dp.toPx()
            val arcSize = Size(radius * 2, radius * 2)

            // Superior esquerdo
            drawArc(UlsCameraColors.ink, 180f, 90f, false, Offset(left, top), arcSize, style = stroke)
            drawLine(UlsCameraColors.ink, Offset(left + radius, top), Offset(left + radius + cornerLen, top), stroke.width, StrokeCap.Round)
            drawLine(UlsCameraColors.ink, Offset(left, top + radius), Offset(left, top + radius + cornerLen), stroke.width, StrokeCap.Round)

            // Superior direito
            val right = left + boxW
            drawArc(UlsCameraColors.ink, 270f, 90f, false, Offset(right - radius * 2, top), arcSize, style = stroke)
            drawLine(UlsCameraColors.ink, Offset(right - radius - cornerLen, top), Offset(right - radius, top), stroke.width, StrokeCap.Round)
            drawLine(UlsCameraColors.ink, Offset(right, top + radius), Offset(right, top + radius + cornerLen), stroke.width, StrokeCap.Round)

            // Inferior esquerdo
            val bottom = top + boxH
            drawArc(UlsCameraColors.ink, 90f, 90f, false, Offset(left, bottom - radius * 2), arcSize, style = stroke)
            drawLine(UlsCameraColors.ink, Offset(left + radius, bottom), Offset(left + radius + cornerLen, bottom), stroke.width, StrokeCap.Round)
            drawLine(UlsCameraColors.ink, Offset(left, bottom - radius - cornerLen), Offset(left, bottom - radius), stroke.width, StrokeCap.Round)

            // Inferior direito
            drawArc(UlsCameraColors.ink, 0f, 90f, false, Offset(right - radius * 2, bottom - radius * 2), arcSize, style = stroke)
            drawLine(UlsCameraColors.ink, Offset(right - radius - cornerLen, bottom), Offset(right - radius, bottom), stroke.width, StrokeCap.Round)
            drawLine(UlsCameraColors.ink, Offset(right, bottom - radius - cornerLen), Offset(right, bottom - radius), stroke.width, StrokeCap.Round)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CameraTopBar(
                torchOn = torchOn,
                onBack = onBack,
                onToggleTorch = onToggleTorch,
                onPickFromGallery = onPickFromGallery,
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Ler o código da caixa",
                style = Uls.type.title,
                color = UlsCameraColors.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Aponte para o quadrado de pontos (habitualmente na aba lateral ou no verso da caixa). Lê sozinho o nome, a dose e a validade.",
                style = Uls.type.sub,
                color = UlsCameraColors.inkSub,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CameraActionPill(
                    icon = R.drawable.ph_camera_fill,
                    label = "Fotografar",
                    onClick = onSwitchToBox,
                    modifier = Modifier.weight(1f)
                )
                CameraActionPill(
                    icon = R.drawable.ph_pencil_simple_fill,
                    label = "Escrever",
                    onClick = onManualEntry,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CameraTopBar(
    torchOn : Boolean,
    onBack : () -> Unit,
    onToggleTorch : () -> Unit,
    onPickFromGallery : () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CameraRoundIconButton(
            icon = R.drawable.ph_x_bold,
            contentDescription = "Fechar câmara",
            onClick = onBack,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CameraRoundIconButton(
                icon = R.drawable.ph_image_fill,
                contentDescription = "Escolher foto da galeria",
                onClick = onPickFromGallery,
            )
            CameraRoundIconButton(
                icon = R.drawable.ph_lightning_fill,
                contentDescription = if (torchOn) "Desligar lanterna" else "Ligar lanterna",
                selected = torchOn,
                onClick = onToggleTorch,
            )
        }
    }
}

@Composable
private fun CameraRoundIconButton(
    icon : Int,
    contentDescription : String,
    onClick : () -> Unit,
    selected : Boolean = false,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (selected) Uls.colors.accent else UlsCameraColors.controlBgDark)
            .border(1.dp, UlsCameraColors.controlBorder, CircleShape)
            .pressable(onClick = onClick, pressedScale = 0.92f)
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            contentDescription = contentDescription,
            tint = UlsCameraColors.ink,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CameraActionPill(
    icon : Int,
    label : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(Capsule)
            .background(UlsCameraColors.controlBgDark)
            .border(1.dp, UlsCameraColors.controlBorder, Capsule)
            .pressable(onClick = onClick, pressedScale = 0.965f)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = UlsCameraColors.ink,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = Uls.type.button,
            color = UlsCameraColors.ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun CameraModeCircleButton(
    icon : Int,
    label : String,
    onClick : () -> Unit,
) {
    FixedTextSize {
        Column(
            modifier = Modifier
                .defaultMinSize(minWidth = 64.dp, minHeight = 76.dp)
                .pressable(onClick = onClick, pressedScale = 0.94f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(UlsCameraColors.controlBgDark)
                    .border(1.dp, UlsCameraColors.controlBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = label,
                    tint = UlsCameraColors.ink,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold),
                color = UlsCameraColors.ink,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ShutterButton(
    isProcessing : Boolean,
    onClick : () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .border(3.dp, UlsCameraColors.inkSub, CircleShape)
            .pressable(onClick = onClick, enabled = !isProcessing, pressedScale = 0.92f)
            .semantics { contentDescription = "Fotografar para leitura" },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(UlsCameraColors.ink)
        )
    }
}

@Composable
private fun ZoomSelector(
    wideZoom : Boolean,
    onSelectWide : (Boolean) -> Unit,
) {
    FixedTextSize {
        Row(
            modifier = Modifier
                .clip(Capsule)
                .background(UlsCameraColors.zoomPillBg)
                .border(1.dp, UlsCameraColors.controlBorder, Capsule)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ZoomOption(label = ".5x", selected = wideZoom, onClick = { onSelectWide(true) })
            ZoomOption(label = "1x", selected = !wideZoom, onClick = { onSelectWide(false) })
        }
    }
}

@Composable
private fun ZoomOption(
    label : String,
    selected : Boolean,
    onClick : () -> Unit,
) {
    // Alvo de toque mínimo de 48 dp mantendo a cápsula visual compacta de 36 dp.
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressable(onClick = onClick, role = Role.Tab, pressedScale = 0.95f)
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 44.dp, minHeight = 36.dp)
                .clip(Capsule)
                .background(if (selected) UlsCameraColors.zoomSelectedBg else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = Uls.type.sub.copy(fontWeight = FontWeight.Bold),
                color = if (selected) UlsCameraColors.zoomSelectedInk else UlsCameraColors.ink,
            )
        }
    }
}

// Ecrã calmo de explicação da permissão CAMERA com fallback imediato para galeria ou escrita manual.
@Composable
private fun CameraPermissionFallback(
    alreadyDenied : Boolean,
    onRequestPermission : () -> Unit,
    onPickFromGallery : () -> Unit,
    onManualEntry : () -> Unit,
    onBack : () -> Unit,
) {
    val colors = Uls.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(Uls.metrics.screenPadding),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.fill)
                    .pressable(onClick = onBack, pressedScale = 0.92f),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ph_x_bold),
                    contentDescription = "Fechar",
                    tint = colors.ink,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        UlsCard(contentPadding = 22.dp) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(SquircleShape(16.dp))
                    .background(colors.accentTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ph_camera_fill),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Usar a câmara para ler caixas e receitas",
                style = Uls.type.title,
                color = colors.ink,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (alreadyDenied) {
                    "A permissão da câmara está desligada. Pode ativá-la novamente, escolher uma foto da galeria ou escrever os dados à mão."
                } else {
                    "A leitura do código de barras e do texto acontece apenas neste telemóvel. Nenhuma fotografia é guardada ou enviada."
                },
                style = Uls.type.body,
                color = colors.ink2,
            )
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = "Permitir câmara",
                icon = R.drawable.ph_camera_fill,
                onClick = onRequestPermission,
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Escolher foto da galeria",
                icon = R.drawable.ph_image_fill,
                onClick = onPickFromGallery,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Escrever à mão",
                icon = R.drawable.ph_pencil_simple_fill,
                onClick = onManualEntry,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@UlsPreview
@Composable
fun ScanCameraCodePreview() {
    ULSCareTheme {
        ScanCameraContent(uiState = ScanCameraViewState(mode = ScanMode.CODE))
    }
}

@UlsPreview
@Composable
fun ScanCameraBoxPreview() {
    ULSCareTheme {
        ScanCameraContent(uiState = ScanCameraViewState(mode = ScanMode.BOX))
    }
}
