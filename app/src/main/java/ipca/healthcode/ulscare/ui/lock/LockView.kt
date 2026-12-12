package ipca.healthcode.ulscare.ui.lock

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ui.components.BrandMark
import ipca.healthcode.ulscare.ui.components.FingerprintButton
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PinDots
import ipca.healthcode.ulscare.ui.components.PinPad
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

// Desbloqueio local (proposta, secção 3.3): impressão digital ou PIN de 4 algarismos.
// Só aparece se a pessoa ligou «Bloquear a app» nas Definições. Não há «continuar sem conta»
// aqui: isso deixava qualquer pessoa passar o bloqueio.
@Composable
fun LockView(name : String, onUnlocked : () -> Unit) {
    val viewModel : LockViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val hasFingerprint = remember { Biometrics.canUseFingerprint(context) }
    var deviceLockMissing by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.unlocked) {
        if (uiState.unlocked) {
            onUnlocked()
            viewModel.reset()
        }
    }

    val askFingerprint : () -> Unit = {
        if (activity != null) {
            Biometrics.askFingerprint(activity, onSuccess = viewModel::unlock, onUsePin = viewModel::showPin)
        }
    }
    // abre logo o pedido do Android: a pessoa só tem de tocar no sensor
    LaunchedEffect(Unit) {
        if (hasFingerprint) askFingerprint() else viewModel.showPin()
    }

    LockContent(
        name = name,
        uiState = uiState,
        hasFingerprint = hasFingerprint,
        deviceLockMissing = deviceLockMissing,
        onFingerprint = {
            viewModel.showFingerprint()
            askFingerprint()
        },
        onUsePin = viewModel::showPin,
        onDigit = viewModel::onDigit,
        onDelete = viewModel::onDelete,
        onForgot = {
            if (activity != null && Biometrics.hasDeviceLock(context)) {
                Biometrics.askDeviceLock(activity) {
                    Toast.makeText(context, "Pode criar um PIN novo nas Definições.", Toast.LENGTH_LONG).show()
                    viewModel.unlock()
                }
            } else {
                deviceLockMissing = true
            }
        }
    )
}

@Composable
fun LockContent(
    name : String,
    uiState : LockViewState,
    hasFingerprint : Boolean,
    deviceLockMissing : Boolean,
    onFingerprint : () -> Unit,
    onUsePin : () -> Unit,
    onDigit : (Char) -> Unit,
    onDelete : () -> Unit,
    onForgot : () -> Unit,
) {
    val colors = Uls.colors
    val greeting = if (name.isBlank()) "Olá de novo" else "Olá de novo, $name"
    val spoken = "$greeting. Para abrir a app, " +
            (if (hasFingerprint) "toque no sensor de impressão digital ou " else "") +
            "escreva o seu PIN de 4 algarismos."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Uls.metrics.screenPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
            SecondaryButton(text = "Ouvir", icon = R.drawable.ph_speaker_high_fill, onClick = { Speaker.speak(spoken) })
        }
        BrandMark(Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        Text(greeting, style = Uls.type.largeTitle, color = colors.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "Os seus dados ficam guardados apenas neste telemóvel.",
            style = Uls.type.body,
            color = colors.ink2,
            textAlign = TextAlign.Center
        )

        if (!uiState.usePin && hasFingerprint) {
            Spacer(Modifier.height(48.dp))
            FingerprintButton(onClick = onFingerprint)
            Spacer(Modifier.height(18.dp))
            Text(
                "Toque no círculo e depois no sensor de impressão digital",
                style = Uls.type.headline,
                color = colors.ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(40.dp))
            SecondaryButton(text = "Usar PIN de 4 algarismos", onClick = onUsePin, modifier = Modifier.fillMaxWidth())
        } else {
            Spacer(Modifier.height(32.dp))
            Text("Escreva o seu PIN", style = Uls.type.headline, color = colors.ink)
            Spacer(Modifier.height(16.dp))
            PinDots(count = uiState.pin.length, isError = uiState.error != null && uiState.pin.isEmpty())
            Spacer(Modifier.height(16.dp))
            uiState.error?.let {
                NoticeBox(it)
                Spacer(Modifier.height(12.dp))
            }
            PinPad(
                onDigit = onDigit,
                onDelete = onDelete,
                enabled = !uiState.waiting,
                extraKey = if (hasFingerprint) {
                    {
                        Icon(
                            painterResource(R.drawable.ph_fingerprint_simple_fill),
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier
                                .size(56.dp)
                                .pressable(onClick = onFingerprint)
                                .semantics { contentDescription = "Usar impressão digital" }
                                .padding(10.dp)
                        )
                    }
                } else null
            )
        }

        Spacer(Modifier.height(12.dp))
        TextButtonLink(text = "Esqueci-me do PIN", onClick = onForgot)
        if (deviceLockMissing) {
            NoticeBox(
                "Este telemóvel não tem bloqueio de ecrã. Peça ajuda a um familiar: " +
                        "para criar um PIN novo é preciso apagar os dados da app nas definições do Android.",
                isError = false
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun LockViewPreview() {
    ULSCareTheme {
        LockContent(
            name = "D. Maria",
            uiState = LockViewState(usePin = true, pin = "12"),
            hasFingerprint = true,
            deviceLockMissing = false,
            onFingerprint = {}, onUsePin = {}, onDigit = {}, onDelete = {}, onForgot = {}
        )
    }
}
