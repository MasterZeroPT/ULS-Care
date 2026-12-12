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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.LoadingOverlay
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PasswordField
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun LoginView(
    onBack : () -> Unit = {},
    onSuccess : (Profile) -> Unit = {},
    onForgot : () -> Unit = {},
    onRegister : () -> Unit = {},
    onWithoutAccount : () -> Unit = {},
) {
    val viewModel : LoginViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LoginContent(
        uiState = uiState,
        onBack = onBack,
        onEmailChange = viewModel::updateEmail,
        onPasswordChange = viewModel::updatePassword,
        onLogin = { viewModel.login(onSuccess) },
        onForgot = onForgot,
        onRegister = onRegister,
        onWithoutAccount = onWithoutAccount
    )
}

@Composable
fun LoginContent(
    uiState : LoginViewState,
    onBack : () -> Unit,
    onEmailChange : (String) -> Unit,
    onPasswordChange : (String) -> Unit,
    onLogin : () -> Unit,
    onForgot : () -> Unit,
    onRegister : () -> Unit,
    onWithoutAccount : () -> Unit,
) {
    val colors = Uls.colors
    val spoken = "Entrar na sua conta. Escreva o email e a palavra-passe e toque em Entrar. " +
            "Só precisa de conta para partilhar com um cuidador. Também pode usar a app sem conta."

    FormScaffold(
        title = "Entrar",
        onBack = onBack,
        overlay = { LoadingOverlay(uiState.isLoading, "A entrar…") }
    ) {
        Spacer(Modifier.height(8.dp))
        Text("Entrar na sua conta", style = Uls.type.largeTitle, color = colors.ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "Só precisa de conta para partilhar com um cuidador ou usar noutro telemóvel.",
            style = Uls.type.body,
            color = colors.ink2
        )
        Spacer(Modifier.height(24.dp))

        UlsTextField(
            label = "Email",
            value = uiState.email,
            onValueChange = onEmailChange,
            placeholder = "nome@exemplo.pt",
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(16.dp))
        PasswordField(
            label = "Palavra-passe",
            value = uiState.password,
            onValueChange = onPasswordChange,
            imeAction = ImeAction.Done,
            onImeAction = onLogin
        )

        uiState.error?.let {
            NoticeBox(it, modifier = Modifier.padding(top = 16.dp))
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton(text = "Entrar", onClick = onLogin, isLoading = uiState.isLoading)
        TextButtonLink(
            text = "Esqueci-me da palavra-passe",
            onClick = onForgot,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = "Ouvir este ecrã",
            icon = R.drawable.ph_speaker_high_fill,
            onClick = { Speaker.speak(spoken) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        TextButtonLink(
            text = "Usar sem conta neste telemóvel",
            onClick = onWithoutAccount,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Ainda não tem conta?",
            style = Uls.type.body,
            color = colors.ink2,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        TextButtonLink(text = "Criar conta", onClick = onRegister, modifier = Modifier.fillMaxWidth())
    }
}

@Preview(showBackground = true)
@Composable
fun LoginViewPreview() {
    ULSCareTheme {
        LoginContent(
            uiState = LoginViewState(email = "ana@exemplo.pt", error = "Verifique o email e a palavra-passe e tente novamente."),
            onBack = {}, onEmailChange = {}, onPasswordChange = {}, onLogin = {},
            onForgot = {}, onRegister = {}, onWithoutAccount = {}
        )
    }
}
