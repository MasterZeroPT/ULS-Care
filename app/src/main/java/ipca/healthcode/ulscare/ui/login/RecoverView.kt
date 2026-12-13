package ipca.healthcode.ulscare.ui.login

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.repositories.AuthMessages
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.LoadingOverlay
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun RecoverView(onBack : () -> Unit = {}) {
    val viewModel : RecoverViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    RecoverContent(
        uiState = uiState,
        onBack = onBack,
        onEmailChange = viewModel::updateEmail,
        onSend = viewModel::send,
    )
}

@Composable
fun RecoverContent(
    uiState : RecoverViewState,
    onBack : () -> Unit,
    onEmailChange : (String) -> Unit,
    onSend : () -> Unit,
) {
    val colors = Uls.colors

    FormScaffold(
        title = "Recuperar palavra-passe",
        onBack = onBack,
        overlay = { LoadingOverlay(uiState.isLoading, "A enviar…") }
    ) {
        Spacer(Modifier.height(8.dp))
        Text("Esqueceu-se da palavra-passe?", style = Uls.type.largeTitle, color = colors.ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "Escreva o email da conta. Enviamos uma ligação para criar uma palavra-passe nova.",
            style = Uls.type.body,
            color = colors.ink2
        )
        Spacer(Modifier.height(24.dp))
        UlsTextField(
            label = "Email",
            value = uiState.email,
            onValueChange = onEmailChange,
            placeholder = "nome@exemplo.pt",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Send,
            onImeAction = onSend
        )
        uiState.error?.let {
            NoticeBox(it, modifier = Modifier.padding(top = 16.dp))
        }
        if (uiState.sent) {
            NoticeBox(AuthMessages.RESET_SENT, isError = false, modifier = Modifier.padding(top = 16.dp))
        }
        Spacer(Modifier.height(24.dp))
        if (uiState.sent) {
            SecondaryButton(text = "Voltar para entrar", onClick = onBack, modifier = Modifier.fillMaxWidth())
        } else {
            PrimaryButton(text = "Enviar instruções", onClick = onSend, isLoading = uiState.isLoading)
        }
    }
}

@UlsLightDarkPreview
@Composable
fun RecoverViewPreview() {
    ULSCareTheme {
        RecoverContent(
            uiState = RecoverViewState(email = "ana@exemplo.pt", sent = true),
            onBack = {},
            onEmailChange = {},
            onSend = {},
        )
    }
}
