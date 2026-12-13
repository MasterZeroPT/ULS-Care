package ipca.healthcode.ulscare.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import ipca.healthcode.ulscare.BuildConfig
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.reminders.ReminderScheduler
import ipca.healthcode.ulscare.ui.lock.findActivity
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GlassIconButton
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SegmentedPicker
import ipca.healthcode.ulscare.ui.components.SettingsIcon
import ipca.healthcode.ulscare.ui.components.ToggleRow
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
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
    val context = LocalContext.current

    var notifGranted by remember { mutableStateOf(ReminderScheduler.hasNotificationPermission(context)) }
    var notifRequested by rememberSaveable { mutableStateOf(false) }
    var exactGranted by remember { mutableStateOf(ReminderScheduler.canScheduleExactAlarms(context)) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
        notifRequested = true
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notifGranted = ReminderScheduler.hasNotificationPermission(context)
        exactGranted = ReminderScheduler.canScheduleExactAlarms(context)
    }

    SettingsContent(
        uiState = uiState,
        notifGranted = notifGranted,
        exactGranted = exactGranted,
        onClose = { name ->
            viewModel.setName(name)
            onClose()
        },
        onProfileSelect = { profile, name ->
            viewModel.setName(name)
            viewModel.setProfile(profile)
            onProfileChanged(profile)
        },
        onSaveName = viewModel::setName,
        onLargeTextChange = viewModel::setLargeText,
        onReadAloudChange = viewModel::setReadAloud,
        onReduceTransparencyChange = viewModel::setReduceTransparency,
        onThemeModeChange = viewModel::setThemeMode,
        onAppLockChange = { on -> if (on) onSetPin() else viewModel.disableLock() },
        onSetPin = onSetPin,
        onNotificationsClick = {
            if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val activity = context.findActivity()
                val permanentlyDenied = notifRequested &&
                    activity != null &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                if (permanentlyDenied) {
                    ReminderScheduler.openNotificationSettings(context)
                } else {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else if (!exactGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.startActivity(
                    Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        "package:${context.packageName}".toUri()
                    )
                )
            } else {
                Toast.makeText(context, "Os avisos de medicação estão ativos.", Toast.LENGTH_SHORT).show()
            }
        },
        onLogin = onLogin,
        onRegister = onRegister,
        onLogout = viewModel::logout,
        onResetDemoData = {
            viewModel.resetDemoData()
            Toast.makeText(context, "Dados de demonstração repostos.", Toast.LENGTH_SHORT).show()
        },
        onClearAllData = {
            viewModel.clearAllData()
            Toast.makeText(context, "Dados locais apagados.", Toast.LENGTH_SHORT).show()
        },
    )
}

@Composable
fun SettingsContent(
    uiState : SettingsViewState,
    notifGranted : Boolean,
    exactGranted : Boolean,
    onClose : (String) -> Unit,
    onProfileSelect : (Profile, String) -> Unit,
    onSaveName : (String) -> Unit,
    onLargeTextChange : (Boolean) -> Unit,
    onReadAloudChange : (Boolean) -> Unit,
    onReduceTransparencyChange : (Boolean) -> Unit,
    onThemeModeChange : (ThemeMode) -> Unit,
    onAppLockChange : (Boolean) -> Unit,
    onSetPin : () -> Unit,
    onNotificationsClick : () -> Unit,
    onLogin : () -> Unit,
    onRegister : () -> Unit,
    onLogout : () -> Unit,
    onResetDemoData : () -> Unit,
    onClearAllData : () -> Unit,
) {
    val settings = uiState.settings
    val colors = Uls.colors
    // o nome é editado aqui e só se grava ao sair do campo / fechar
    var name by remember(settings.name) { mutableStateOf(settings.name) }
    var confirmResetDemo by remember { mutableStateOf(false) }
    var confirmClearAll by remember { mutableStateOf(false) }

    val close = { onClose(name) }
    FormScaffold(title = "Definições", onBack = close, isSheet = true, actions = {
        // ✓ do mockup: grava e fecha (o ✕ também grava, nada se perde)
        GlassIconButton(icon = R.drawable.ph_check_bold, contentDescription = "Concluído", onClick = close, size = 44.dp)
    }) {
        // cabeçalho do perfil (sem idade nem n.º de utente: não os pedimos)
        Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(colors.blue.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    settings.initials.ifEmpty { "?" },
                    style = Uls.type.largeTitle.copy(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Medium),
                    color = colors.blue
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(settings.name.ifBlank { "Sem nome" }, style = Uls.type.largeTitle, color = colors.ink)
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
                    onProfileSelect(profile, name)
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
            onImeAction = { onSaveName(name) }
        )

        SectionHeader("Leitura e desempenho")
        GroupedList {
            ToggleRow(
                title = "Letra maior",
                subtitle = "Aumenta o texto em toda a aplicação",
                checked = settings.largeText,
                onCheckedChange = onLargeTextChange
            )
            RowDivider()
            ToggleRow(
                title = "Ler em voz alta",
                subtitle = "Voz em português para ouvir qualquer ecrã",
                checked = settings.readAloud,
                onCheckedChange = onReadAloudChange
            )
            RowDivider()
            ToggleRow(
                title = "Reduzir transparências",
                subtitle = "Desativa o blur para telemóveis mais antigos ou maior contraste",
                checked = settings.reduceTransparency,
                onCheckedChange = onReduceTransparencyChange
            )
        }

        SectionHeader("Aspeto")
        SegmentedPicker(
            options = ThemeMode.entries,
            selected = settings.themeMode,
            label = { it.label },
            onSelect = onThemeModeChange
        )

        SectionHeader("Geral")
        GroupedList {
            // ligar pede logo um PIN novo; desligar apaga o PIN
            ToggleRow(
                title = "Entrada rápida",
                subtitle = "Impressão digital ou PIN de 4 algarismos ao abrir",
                checked = settings.appLock,
                onCheckedChange = onAppLockChange,
                leading = { SettingsIcon(R.drawable.ph_fingerprint_simple_fill, colors.settingsGreen) }
            )
            if (settings.appLock) {
                RowDivider(startIndent = 62.dp)
                ListRow(
                    title = "Mudar PIN",
                    leading = { SettingsIcon(R.drawable.ph_lock_fill, colors.settingsGray) },
                    onClick = onSetPin
                )
            }
            RowDivider(startIndent = 62.dp)
            ListRow(
                title = "Avisos de toma",
                value = if (notifGranted && exactGranted) "Ativos" else "Verificar",
                subtitle = when {
                    !notifGranted -> "Toque para permitir notificações"
                    !exactGranted -> "Alarmes exatos desligados — os avisos podem atrasar"
                    else -> "Notificações e alarmes exatos ligados"
                },
                leading = { SettingsIcon(R.drawable.ph_bell_fill, colors.settingsOrange) },
                onClick = onNotificationsClick
            )
            RowDivider(startIndent = 62.dp)
            if (uiState.accountEmail == null) {
                ListRow(
                    title = "Criar conta",
                    subtitle = "Só para partilhar com um cuidador",
                    leading = { SettingsIcon(R.drawable.ph_users_fill, colors.settingsBlue) },
                    onClick = onRegister
                )
                RowDivider(startIndent = 62.dp)
                ListRow(
                    title = "Entrar",
                    leading = { SettingsIcon(R.drawable.ph_user_fill, colors.settingsTeal) },
                    onClick = onLogin
                )
            } else {
                ListRow(
                    title = "Conta",
                    value = uiState.accountEmail,
                    leading = { SettingsIcon(R.drawable.ph_user_fill, colors.settingsTeal) }
                )
                RowDivider(startIndent = 62.dp)
                ListRow(
                    title = "Terminar sessão",
                    subtitle = "Os dados deste telemóvel ficam guardados",
                    titleColor = colors.red,
                    leading = { SettingsIcon(R.drawable.ph_arrow_right_bold, colors.settingsRed) },
                    onClick = onLogout
                )
            }
        }

        SectionHeader("Ajuda")
        GroupedList {
            ListRow(
                title = "Ouvir este ecrã",
                leading = { SettingsIcon(R.drawable.ph_speaker_high_fill, colors.settingsOrange) },
                onClick = {
                    Speaker.speak(
                        "Definições. Perfil ${settings.profile.label}. Pode mudar a letra, a voz, o tema " +
                                "e reduzir as transparências. A conta só é precisa para partilhar com um cuidador."
                    )
                }
            )
        }

        SectionHeader("Dados de demonstração")
        GroupedList {
            ListRow(
                title = "Repor dados de demonstração",
                subtitle = "Volta a carregar os dados do Ricardo",
                leading = { SettingsIcon(R.drawable.ph_arrows_clockwise_bold, colors.settingsTeal) },
                onClick = { confirmResetDemo = true }
            )
            RowDivider(startIndent = 62.dp)
            ListRow(
                title = "Limpar dados",
                subtitle = "Apaga caixas, tomas e consultas deste telemóvel",
                titleColor = colors.red,
                leading = { SettingsIcon(R.drawable.ph_x_bold, colors.settingsRed) },
                onClick = { confirmClearAll = true }
            )
        }

        if (confirmResetDemo) {
            AlertDialog(
                onDismissRequest = { confirmResetDemo = false },
                containerColor = colors.surface,
                titleContentColor = colors.ink,
                textContentColor = colors.ink2,
                title = { Text("Repor dados de demonstração?", style = Uls.type.headline) },
                text = {
                    Text(
                        "Os dados atuais neste telemóvel serão substituídos pelos dados de exemplo do Ricardo.",
                        style = Uls.type.sub
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        confirmResetDemo = false
                        onResetDemoData()
                    }) {
                        Text("Repor", style = Uls.type.bodyStrong, color = colors.accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmResetDemo = false }) {
                        Text("Cancelar", style = Uls.type.bodyStrong, color = colors.ink2)
                    }
                }
            )
        }

        if (confirmClearAll) {
            AlertDialog(
                onDismissRequest = { confirmClearAll = false },
                containerColor = colors.surface,
                titleContentColor = colors.ink,
                textContentColor = colors.ink2,
                title = { Text("Limpar todos os dados?", style = Uls.type.headline) },
                text = {
                    Text(
                        "Todas as caixas, tomas registadas, consultas e dúvidas guardadas neste telemóvel serão apagadas.",
                        style = Uls.type.sub
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        confirmClearAll = false
                        onClearAllData()
                    }) {
                        Text("Limpar", style = Uls.type.bodyStrong, color = colors.red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmClearAll = false }) {
                        Text("Cancelar", style = Uls.type.bodyStrong, color = colors.ink2)
                    }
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

@UlsLightDarkPreview
@Composable
fun SettingsViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        SettingsContent(
            uiState = SettingsViewState(
                settings = PreviewFixtures.adultSettings.copy(appLock = true),
                accountEmail = null,
            ),
            notifGranted = true,
            exactGranted = true,
            onClose = {},
            onProfileSelect = { _, _ -> },
            onSaveName = {},
            onLargeTextChange = {},
            onReadAloudChange = {},
            onReduceTransparencyChange = {},
            onThemeModeChange = {},
            onAppLockChange = {},
            onSetPin = {},
            onNotificationsClick = {},
            onLogin = {},
            onRegister = {},
            onLogout = {},
            onResetDemoData = {},
            onClearAllData = {},
        )
    }
}
