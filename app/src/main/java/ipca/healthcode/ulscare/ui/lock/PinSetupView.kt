package ipca.healthcode.ulscare.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PinDots
import ipca.healthcode.ulscare.ui.components.PinPad
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun PinSetupView(onBack : () -> Unit, onDone : () -> Unit) {
    val viewModel : PinSetupViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.done) {
        if (uiState.done) onDone()
    }

    PinSetupContent(uiState, onBack, viewModel::onDigit, viewModel::onDelete)
}

@Composable
fun PinSetupContent(
    uiState : PinSetupViewState,
    onBack : () -> Unit,
    onDigit : (Char) -> Unit,
    onDelete : () -> Unit,
) {
    val colors = Uls.colors
    FormScaffold(title = "PIN da app", onBack = onBack) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(12.dp))
            Text(
                if (uiState.confirming) "Escreva o PIN outra vez" else "Crie um PIN de 4 algarismos",
                style = Uls.type.title,
                color = colors.ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (uiState.confirming) "Para confirmar que ficou bem escrito."
                else "Vai usá-lo para abrir a app. Fica guardado só neste telemóvel.",
                style = Uls.type.body,
                color = colors.ink2,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            PinDots(count = uiState.pin.length, isError = uiState.error != null && uiState.pin.isEmpty())
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                uiState.error?.let { NoticeBox(it) }
                if (!uiState.confirming && uiState.error == null) {
                    NoticeBox("Não use a data de nascimento nem 1234.", isError = false)
                }
            }
            Spacer(Modifier.height(16.dp))
            PinPad(onDigit = onDigit, onDelete = onDelete)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PinSetupViewPreview() {
    ULSCareTheme {
        PinSetupContent(PinSetupViewState(pin = "25"), onBack = {}, onDigit = {}, onDelete = {})
    }
}
