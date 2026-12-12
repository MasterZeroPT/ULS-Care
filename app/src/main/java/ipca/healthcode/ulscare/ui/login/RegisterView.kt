package ipca.healthcode.ulscare.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.AccountType
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.LoadingOverlay
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PasswordField
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SegmentedPicker
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun RegisterView(
    onBack : () -> Unit = {},
    onSuccess : (Profile) -> Unit = {},
) {
    val viewModel : RegisterViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    RegisterContent(
        uiState = uiState,
        onBack = onBack,
        onNameChange = viewModel::updateName,
        onEmailChange = viewModel::updateEmail,
        onPasswordChange = viewModel::updatePassword,
        onAccountType = viewModel::updateAccountType,
        onTogglePrivacy = viewModel::togglePrivacy,
        onToggleSharing = viewModel::toggleSharing,
        onRegister = { viewModel.register(onSuccess) }
    )
}

@Composable
fun RegisterContent(
    uiState : RegisterViewState,
    onBack : () -> Unit,
    onNameChange : (String) -> Unit,
    onEmailChange : (String) -> Unit,
    onPasswordChange : (String) -> Unit,
    onAccountType : (AccountType) -> Unit,
    onTogglePrivacy : () -> Unit,
    onToggleSharing : () -> Unit,
    onRegister : () -> Unit,
) {
    val colors = Uls.colors
    val spoken = "Criar conta. Precisa apenas de um nome curto, do email e de uma palavra-passe. " +
            "Não pedimos o número de utente, o NIF, a data de nascimento nem a morada."

    FormScaffold(
        title = "Criar conta",
        onBack = onBack,
        overlay = { LoadingOverlay(uiState.isLoading, "A criar a conta…") }
    ) {
        Spacer(Modifier.height(8.dp))
        Text("Criar conta", style = Uls.type.largeTitle, color = colors.ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "Para partilhar com um cuidador ou usar noutro telemóvel. Não pedimos n.º de utente, NIF, data de nascimento nem morada.",
            style = Uls.type.body,
            color = colors.ink2
        )
        Spacer(Modifier.height(24.dp))

        UlsTextField(
            label = "Nome curto",
            value = uiState.name,
            onValueChange = onNameChange,
            placeholder = "Ex.: D. Maria"
        )
        Spacer(Modifier.height(16.dp))
        UlsTextField(
            label = "Email",
            value = uiState.email,
            onValueChange = onEmailChange,
            placeholder = "nome@exemplo.pt",
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(16.dp))
        PasswordField(
            label = "Palavra-passe (pelo menos 6 caracteres)",
            value = uiState.password,
            onValueChange = onPasswordChange
        )
        Spacer(Modifier.height(20.dp))
        Text("Vai usar a conta como", style = Uls.type.bodyStrong, color = colors.ink, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        SegmentedPicker(
            options = AccountType.entries,
            selected = uiState.accountType,
            label = { it.label },
            onSelect = onAccountType
        )
        Text(
            "Pode mudar depois nas Definições.",
            style = Uls.type.foot,
            color = colors.ink3,
            modifier = Modifier.padding(start = 4.dp, top = 6.dp)
        )

        Spacer(Modifier.height(20.dp))
        ConsentRow(
            text = "Li e aceito a política de privacidade. A conta guarda só o nome curto e o email.",
            checked = uiState.acceptPrivacy,
            onToggle = onTogglePrivacy
        )
        Spacer(Modifier.height(10.dp))
        ConsentRow(
            text = "Autorizo guardar em servidores na União Europeia o que eu escolher partilhar com um cuidador. Posso terminar a partilha quando quiser.",
            checked = uiState.acceptSharing,
            onToggle = onToggleSharing
        )

        uiState.error?.let {
            NoticeBox(it, modifier = Modifier.padding(top = 16.dp))
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton(text = "Criar conta", onClick = onRegister, isLoading = uiState.isLoading)
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = "Ouvir este ecrã",
            icon = R.drawable.ph_speaker_high_fill,
            onClick = { Speaker.speak(spoken) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ConsentRow(text : String, checked : Boolean, onToggle : () -> Unit) {
    val colors = Uls.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(UlsShapes.row)
            .background(colors.surface)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(UlsShapes.small)
                .background(if (checked) colors.accent else colors.surface)
                .border(2.dp, if (checked) colors.accent else colors.ink3, UlsShapes.small),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(painterResource(R.drawable.ph_check_bold), contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(text, style = Uls.type.body, color = colors.ink, modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterViewPreview() {
    ULSCareTheme {
        RegisterContent(
            uiState = RegisterViewState(name = "Ana", acceptPrivacy = true),
            onBack = {}, onNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onAccountType = {}, onTogglePrivacy = {}, onToggleSharing = {}, onRegister = {}
        )
    }
}
