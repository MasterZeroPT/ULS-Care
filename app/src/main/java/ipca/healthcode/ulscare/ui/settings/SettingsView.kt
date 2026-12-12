package ipca.healthcode.ulscare.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.BuildConfig
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SegmentedPicker
import ipca.healthcode.ulscare.ui.components.SettingsIcon
import ipca.healthcode.ulscare.ui.components.ToggleRow
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun SettingsView(
    onClose : () -> Unit = {},
    onProfileChanged : (Profile) -> Unit = {},
    onLogin : () -> Unit = {},
    onRegister : () -> Unit = {},
    onSetPin : () -> Unit = {},
) {
    val viewModel : SettingsViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val settings = uiState.settings
    val colors = Uls.colors
    // o nome é editado aqui e só se grava ao sair do campo / fechar
    var name by remember(settings.name) { mutableStateOf(settings.name) }

    FormScaffold(title = "Definições", onBack = {
        viewModel.setName(name)
        onClose()
    }, isSheet = true) {
        // cabeçalho do perfil (sem idade nem n.º de utente: não os pedimos)
        Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(colors.blue.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(settings.initials.ifEmpty { "?" }, style = Uls.type.title, color = colors.blue)
            }
            Spacer(Modifier.height(12.dp))
            Text(settings.name.ifBlank { "Sem nome" }, style = Uls.type.title, color = colors.ink)
            Text(
                "${settings.profile.label} · " + (uiState.accountEmail ?: "só neste telemóvel"),
                style = Uls.type.sub,
                color = colors.ink3,
                textAlign = TextAlign.Center
            )
        }

        SectionHeader("Perfil")
        SegmentedPicker(
            options = Profile.entries,
            selected = settings.profile,
            label = { it.label },
            onSelect = { profile ->
                if (profile != settings.profile) {
                    viewModel.setName(name)
                    viewModel.setProfile(profile)
                    onProfileChanged(profile)
                }
            }
        )
        Spacer(Modifier.height(16.dp))
        UlsTextField(
            label = "Como quer ser chamado(a)?",
            value = name,
            onValueChange = { name = it.take(20) },
            placeholder = "Ex.: D. Maria",
            imeAction = ImeAction.Done,
            onImeAction = { viewModel.setName(name) }
        )

        SectionHeader("Leitura")
        GroupedList {
            ToggleRow(
                title = "Letra maior (A+)",
                subtitle = "Aumenta o texto em toda a aplicação",
                checked = settings.largeText,
                onCheckedChange = viewModel::setLargeText
            )
            RowDivider()
            ToggleRow(
                title = "Ler em voz alta",
                subtitle = "Voz em português para ouvir cada ecrã",
                checked = settings.readAloud,
                onCheckedChange = viewModel::setReadAloud
            )
        }

        SectionHeader("Aspeto")
        SegmentedPicker(
            options = ThemeMode.entries,
            selected = settings.themeMode,
            label = { it.label },
            onSelect = viewModel::setThemeMode
        )
        Spacer(Modifier.height(12.dp))
        GroupedList {
            ToggleRow(
                title = "Reduzir transparências",
                subtitle = "Sem vidro nem desfoque. Ajuda em telemóveis mais lentos.",
                checked = settings.reduceTransparency,
                onCheckedChange = viewModel::setReduceTransparency
            )
        }

        SectionHeader("Segurança")
        GroupedList {
            // ligar pede logo um PIN novo; desligar apaga o PIN
            ToggleRow(
                title = "Bloquear a app",
                subtitle = "Pede a impressão digital ou um PIN de 4 algarismos ao abrir",
                checked = settings.appLock,
                onCheckedChange = { on -> if (on) onSetPin() else viewModel.disableLock() }
            )
            if (settings.appLock) {
                RowDivider()
                ListRow(title = "Mudar PIN", onClick = onSetPin)
            }
        }

        SectionHeader("Conta e partilha")
        GroupedList {
            if (uiState.accountEmail == null) {
                ListRow(
                    title = "Criar conta",
                    subtitle = "Só para partilhar com um cuidador",
                    leading = { SettingsIcon(R.drawable.ph_users_fill, Color(0xFF3B82F6)) },
                    onClick = onRegister
                )
                RowDivider(startIndent = 66.dp)
                ListRow(
                    title = "Entrar",
                    leading = { SettingsIcon(R.drawable.ph_lock_fill, Color(0xFF14A38B)) },
                    onClick = onLogin
                )
            } else {
                ListRow(
                    title = "Conta",
                    value = uiState.accountEmail,
                    leading = { SettingsIcon(R.drawable.ph_user_fill, Color(0xFF14A38B)) }
                )
                RowDivider(startIndent = 66.dp)
                ListRow(
                    title = "Terminar sessão",
                    subtitle = "Os dados deste telemóvel ficam guardados",
                    titleColor = colors.red,
                    leading = { SettingsIcon(R.drawable.ph_arrow_right_bold, Color(0xFFEF4444)) },
                    onClick = viewModel::logout
                )
            }
        }

        SectionHeader("Ajuda")
        GroupedList {
            ListRow(
                title = "Ouvir este ecrã",
                leading = { SettingsIcon(R.drawable.ph_speaker_high_fill, Color(0xFFF59E0B)) },
                onClick = {
                    Speaker.speak(
                        "Definições. Perfil ${settings.profile.label}. Pode mudar a letra, a voz, o tema " +
                                "e reduzir as transparências. A conta só é precisa para partilhar com um cuidador."
                    )
                }
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "ULS-Care ${BuildConfig.VERSION_NAME}\nOs seus dados ficam neste telemóvel. Sem publicidade nem rastreio.",
            style = Uls.type.foot,
            color = colors.ink3,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
