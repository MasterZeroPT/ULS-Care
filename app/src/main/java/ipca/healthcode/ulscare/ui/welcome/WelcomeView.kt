package ipca.healthcode.ulscare.ui.welcome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.ui.components.BrandMark
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun WelcomeView(
    onContinue : (Profile) -> Unit = {},
    onLogin : () -> Unit = {},
) {
    val viewModel : WelcomeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    WelcomeContent(
        uiState = uiState,
        onSelectProfile = viewModel::selectProfile,
        onNameChange = viewModel::updateName,
        onContinue = { viewModel.continueWithoutAccount(onContinue) },
        onLogin = onLogin
    )
}

@Composable
fun WelcomeContent(
    uiState : WelcomeViewState,
    onSelectProfile : (Profile) -> Unit,
    onNameChange : (String) -> Unit,
    onContinue : () -> Unit,
    onLogin : () -> Unit,
) {
    val colors = Uls.colors
    val spoken = "Bem-vindo ao ULS-Care. Escolha quem vai usar a app: " +
            Profile.entries.joinToString(", ") { "${it.label}, ${it.description}" } +
            ". Depois toque em Continuar sem conta."

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        val compact = maxHeight < 760.dp
        val needsScroll = maxHeight < 660.dp || uiState.profile == Profile.CRIANCA || uiState.error != null
        val brandTop = if (compact) 2.dp else 8.dp
        val titleGap = if (compact) 6.dp else 12.dp
        val sectionTop = if (compact) 12.dp else 20.dp
        val sectionBottom = if (compact) 8.dp else 12.dp
        val optionGap = if (compact) 7.dp else 10.dp
        val fieldGap = if (compact) 10.dp else 18.dp
        val buttonGap = if (compact) 12.dp else 20.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (needsScroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = Uls.metrics.screenPadding)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End) {
                SecondaryButton(
                    text = "Ouvir",
                    icon = R.drawable.ph_speaker_high_fill,
                    onClick = { Speaker.speak(spoken) }
                )
            }
            BrandMark(Modifier.fillMaxWidth().padding(top = brandTop))
            Spacer(Modifier.height(titleGap))
            Text(
                "Bem-vindo(a)",
                style = Uls.type.largeTitle,
                color = colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "Quem vai usar a app?",
                style = Uls.type.headline,
                color = colors.ink,
                modifier = Modifier.padding(top = sectionTop, bottom = sectionBottom, start = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(optionGap)) {
                Profile.entries.forEach { profile ->
                    ProfileOption(
                        profile = profile,
                        selected = uiState.profile == profile,
                        compact = compact,
                        onClick = { onSelectProfile(profile) }
                    )
                }
            }

            AnimatedVisibility(uiState.profile == Profile.CRIANCA) {
                NoticeBox(
                    "Um adulto prepara a app com a criança. A criança não tem conta.",
                    isError = false,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(Modifier.height(fieldGap))
            UlsTextField(
                label = "Como quer ser chamado(a)? (opcional)",
                value = uiState.name,
                onValueChange = onNameChange,
                placeholder = "Ex.: D. Maria",
                imeAction = ImeAction.Done
            )
            Text(
                "Só o primeiro nome ou alcunha.",
                style = Uls.type.foot,
                color = colors.ink3,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            uiState.error?.let {
                NoticeBox(it, modifier = Modifier.padding(top = 12.dp))
            }

            if (!needsScroll) {
                Spacer(Modifier.weight(1f))
            } else {
                Spacer(Modifier.height(buttonGap))
            }
            PrimaryButton(
                text = "Continuar sem conta (só neste telemóvel)",
                onClick = onContinue
            )
            Spacer(Modifier.height(6.dp))
            TextButtonLink(
                text = "Já tenho conta · Entrar",
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(if (compact) 8.dp else 18.dp))
        }
    }
}

@Composable
private fun ProfileOption(
    profile : Profile,
    selected : Boolean,
    compact : Boolean = false,
    onClick : () -> Unit,
) {
    val colors = Uls.colors
    val border by animateColorAsState(if (selected) colors.accent else colors.sep, label = "border")
    val icon = when (profile) {
        Profile.SENIOR -> R.drawable.ph_text_aa_fill
        Profile.ADULTO -> R.drawable.ph_user_fill
        Profile.CUIDADOR -> R.drawable.ph_users_fill
        Profile.CRIANCA -> R.drawable.ph_star_fill
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(UlsShapes.row)
            .background(colors.surface)
            .border(if (selected) 2.dp else 1.dp, border, UlsShapes.row)
            .pressable(onClick = onClick, role = Role.RadioButton, pressedScale = 0.98f)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 38.dp else 44.dp)
                .clip(UlsShapes.small)
                .background(if (selected) colors.accent else colors.accentTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = if (selected) colors.onAccent else colors.accent,
                modifier = Modifier.size(if (compact) 20.dp else 22.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(profile.label, style = Uls.type.headline, color = colors.ink)
            Text(profile.description, style = Uls.type.sub, color = colors.ink2)
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (selected) colors.accent else colors.fill),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(painterResource(R.drawable.ph_check_bold), contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeViewPreview() {
    ULSCareTheme {
        WelcomeContent(
            uiState = WelcomeViewState(profile = Profile.SENIOR, name = "D. Maria"),
            onSelectProfile = {}, onNameChange = {}, onContinue = {}, onLogin = {}
        )
    }
}
