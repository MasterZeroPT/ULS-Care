package ipca.healthcode.ulscare.ui.senior

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.components.glass
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.lock.findActivity
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

// Folha de voz do perfil Sénior («Fale comigo, eu ouço» na Doca ou botão de voz em Ajuda).
// Usa SpeechRecognizer (pt-PT) com fallback imediato para escrita manual.
@Composable
fun SeniorVoiceSheet(
    title : String,
    subtitle : String,
    onSaveQuestion : (text : String, byVoice : Boolean) -> Unit,
    onDismiss : () -> Unit,
    onReadNextDose : (() -> Unit)? = null,
) {
    val colors = Uls.colors
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }
    var capturedByVoice by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val recognizer = remember(context) {
        SeniorVoiceRecognizer(
            context = context,
            onListeningChanged = { isListening = it },
            onPartialText = { partial ->
                draftText = partial
                capturedByVoice = true
                errorText = null
            },
            onFinalText = { final ->
                draftText = final
                capturedByVoice = true
                errorText = null
            },
            onError = { err -> errorText = err },
        )
    }

    DisposableEffect(recognizer) {
        onDispose { recognizer.destroy() }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasMicPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionRequested = true
        if (granted) {
            Speaker.stop()
            errorText = null
            recognizer.startListening()
        }
    }

    val triggerMic = {
        if (isListening) {
            recognizer.stopListening()
        } else if (hasMicPermission) {
            Speaker.stop()
            errorText = null
            recognizer.startListening()
        } else {
            val activity = context.findActivity()
            val permanentlyDenied = permissionRequested &&
                activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECORD_AUDIO)
            if (permanentlyDenied) {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:${context.packageName}".toUri()
                    )
                )
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    BackHandler(onBack = onDismiss)

    SeniorVoiceSheetContent(
        title = title,
        subtitle = subtitle,
        isListening = isListening,
        draftText = draftText,
        errorText = errorText,
        onDraftChange = {
            draftText = it
            capturedByVoice = false
            errorText = null
        },
        onTriggerMic = triggerMic,
        onSaveQuestion = {
            if (draftText.isNotBlank()) onSaveQuestion(draftText, capturedByVoice)
        },
        onDismiss = onDismiss,
        onReadNextDose = onReadNextDose,
    )
}

@Composable
fun SeniorVoiceSheetContent(
    title : String,
    subtitle : String,
    isListening : Boolean = false,
    draftText : String = "",
    errorText : String? = null,
    onDraftChange : (String) -> Unit = {},
    onTriggerMic : () -> Unit = {},
    onSaveQuestion : () -> Unit = {},
    onDismiss : () -> Unit = {},
    onReadNextDose : (() -> Unit)? = null,
) {
    val colors = Uls.colors

    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (Uls.metrics.glassBlur) 0.30f else 0.60f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp)
                .fillMaxWidth()
                .glass(UlsShapes.sheet, strong = true, corner = 30.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = Uls.type.title,
                    color = colors.ink,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.fill)
                        .pressable(onClick = onDismiss, pressedScale = 0.92f),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ph_x_bold),
                        contentDescription = "Fechar",
                        tint = colors.ink,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = Uls.type.body, color = colors.ink2)

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = if (isListening) "A ouvir… tocar para parar" else "Falar agora",
                icon = if (isListening) R.drawable.ph_x_bold else R.drawable.ph_microphone_fill,
                onClick = onTriggerMic,
            )

            errorText?.let { err ->
                Spacer(Modifier.height(12.dp))
                NoticeBox(text = err, isError = false)
            }

            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "A sua dúvida (pode falar ou escrever)",
                value = draftText,
                onValueChange = onDraftChange,
                placeholder = "Ex.: Posso tomar o comprimido antes de jantar?",
                imeAction = ImeAction.Done,
                onImeAction = onSaveQuestion,
            )

            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Guardar dúvida para a consulta",
                icon = R.drawable.ph_check_bold,
                enabled = draftText.isNotBlank(),
                onClick = onSaveQuestion,
            )

            if (onReadNextDose != null) {
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    text = "Ouvir a minha próxima toma",
                    icon = R.drawable.ph_speaker_high_fill,
                    onClick = {
                        onReadNextDose()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun SeniorVoiceSheetPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        SeniorVoiceSheetContent(
            title = "Fale comigo, eu ouço",
            subtitle = "Fale a sua dúvida com calma para a guardar para a próxima consulta.",
            draftText = "Posso tomar o comprimido da tensão com o pequeno-almoço?",
            onReadNextDose = {},
        )
    }
}
