package ipca.healthcode.ulscare.ui.senior

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.LargeTitle
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

// Separador «Ajuda» do perfil Sénior (mockup claro-senior-help.png):
// gravar dúvida por voz num toque, ligar com ACTION_DIAL (SNS 24, 112 e equipa), sinais de alarme e quedas.
@Composable
fun SeniorHelpView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onLargeText : (Boolean) -> Unit,
    onOpenQuestions : () -> Unit,
    onOpenFalls : () -> Unit,
    onTestCallReminder : () -> Unit,
) {
    val viewModel : SeniorHelpViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var voiceDialogOpen by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { Speaker.init(context) }

    SeniorHelpContent(
        uiState = uiState,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
        onLargeText = onLargeText,
        onOpenVoice = {
            viewModel.clearFeedback()
            voiceDialogOpen = true
        },
        onDial = { phone -> dialNumber(context, phone) },
        onOpenQuestions = onOpenQuestions,
        onOpenFalls = onOpenFalls,
        onTestCallReminder = onTestCallReminder,
    )

    if (voiceDialogOpen) {
        SeniorVoiceSheet(
            title = "Fale a sua dúvida com calma",
            subtitle = "Quando terminar, toque em guardar para levar esta pergunta à próxima consulta.",
            onSaveQuestion = { spoken, byVoice ->
                viewModel.saveVoiceQuestion(spoken, byVoice = byVoice) { saved ->
                    Speaker.speak("Dúvida guardada para a próxima consulta: $saved")
                }
                voiceDialogOpen = false
            },
            onDismiss = { voiceDialogOpen = false },
        )
    }
}

@Composable
fun SeniorHelpContent(
    uiState : SeniorHelpViewState,
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onLargeText : (Boolean) -> Unit = {},
    onOpenVoice : () -> Unit = {},
    onDial : (String) -> Unit = {},
    onOpenQuestions : () -> Unit = {},
    onOpenFalls : () -> Unit = {},
    onTestCallReminder : () -> Unit = {},
) {
    val colors = Uls.colors
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    val pageSpeech = "Ajuda. Pode gravar uma dúvida por voz num toque para a próxima consulta, " +
        "ligar para a linha SNS 24 no 808 24 24 24, ligar para o 112 em caso de emergência, " +
        "ou consultar os cuidados de casa segura e prevenção de quedas."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .profileWash()
            .verticalScroll(scrollState)
    ) {
        ScreenHeader(
            eyebrow = "Ajuda",
            subtitle = "Voz e contactos diretos",
            initials = settings.initials,
            onSearch = onSearch,
            onProfile = onProfile,
        )

        LargeTitle("Ajuda")
        Text(
            text = "Gravar uma dúvida ou ligar a alguém",
            style = Uls.type.bodyStrong,
            color = colors.ink2,
            modifier = Modifier.padding(horizontal = Uls.metrics.screenPadding).padding(bottom = 12.dp),
        )

        FixedTextSize {
            Row(
                modifier = Modifier
                    .padding(horizontal = Uls.metrics.screenPadding)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpeakPill(speechText = pageSpeech)
                GlassPill(
                    text = "Letra maior",
                    prefix = "A+",
                    selected = settings.largeText,
                    onClick = { onLargeText(!settings.largeText) },
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = Uls.metrics.screenPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Cartão 1: Gravar dúvida por voz num toque (claro-senior-help.png)
            UlsCard(hi = true, contentPadding = 20.dp) {
                Text(
                    text = "Gravar dúvida por voz num toque",
                    style = Uls.type.title,
                    color = colors.ink,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Toque no botão e fale a sua pergunta com calma. Ficará guardada para a próxima consulta!",
                    style = Uls.type.body,
                    color = colors.ink2,
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = "Tocar para falar a minha dúvida",
                    icon = R.drawable.ph_microphone_fill,
                    onClick = onOpenVoice,
                )

                uiState.lastSavedQuestion?.let { saved ->
                    Spacer(Modifier.height(12.dp))
                    NoticeBox(
                        text = "Dúvida guardada: «$saved»",
                        isError = false,
                    )
                }

                uiState.error?.let { err ->
                    Spacer(Modifier.height(12.dp))
                    NoticeBox(text = err, isError = true)
                }

                Spacer(Modifier.height(8.dp))
                TextButtonLink(
                    text = if (uiState.pendingQuestionsCount > 0) {
                        "Ver dúvidas guardadas (${uiState.pendingQuestionsCount})"
                    } else {
                        "Ver lista de dúvidas"
                    },
                    onClick = onOpenQuestions,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Cartão 2: Precisa de falar com alguém? (ACTION_DIAL — nunca ACTION_CALL automático)
            UlsCard(contentPadding = 20.dp) {
                Text(
                    text = "Precisa de falar com alguém?",
                    style = Uls.type.title,
                    color = colors.ink,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Ligue diretamente com um simples toque:",
                    style = Uls.type.body,
                    color = colors.ink2,
                )
                Spacer(Modifier.height(16.dp))

                SecondaryButton(
                    text = "Ligar Linha SNS 24 (${SeniorHelpViewState.SNS24_DISPLAY})",
                    icon = R.drawable.ph_phone_fill,
                    onClick = { onDial(SeniorHelpViewState.SNS24_PHONE) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))

                SecondaryButton(
                    text = "Ligar ${uiState.careTeamLabel}",
                    icon = R.drawable.ph_users_fill,
                    onClick = { onDial(uiState.careTeamPhone) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))

                SecondaryButton(
                    text = "Emergência · Ligar 112",
                    icon = R.drawable.ph_warning_octagon_fill,
                    tint = colors.red,
                    onClick = { onDial(SeniorHelpViewState.EMERGENCY_PHONE) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Cartão 3: Sinais de alarme e prevenção de quedas (claro-senior-falls.png)
            UlsCard(
                containerColor = colors.cardAmber,
                contentPadding = 20.dp,
            ) {
                Text(
                    text = "Sinais de alarme",
                    style = Uls.type.title,
                    color = colors.ink,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Se sentir falta de ar súbita, dor forte no peito, tonturas intensas ou inchaço da cara ou língua, ligue logo 112.",
                    style = Uls.type.body,
                    color = colors.ink2,
                )
                Spacer(Modifier.height(14.dp))
                SecondaryButton(
                    text = "Alta e casa segura (prevenção de quedas)",
                    icon = R.drawable.ph_person_simple_walk_fill,
                    onClick = onOpenFalls,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                TextButtonLink(
                    text = "Testar lembrete de chamada",
                    onClick = onTestCallReminder,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(bottomPadding + 20.dp))
    }
}

@UlsLightDarkPreview
@Composable
fun SeniorHelpViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        SeniorHelpContent(
            uiState = SeniorHelpViewState(
                pendingQuestionsCount = 2,
                careTeamLabel = "USF Barcelos Saúde",
                careTeamPhone = SeniorHelpViewState.DEFAULT_CARE_TEAM_PHONE,
            ),
            settings = PreviewFixtures.seniorSettings,
            bottomPadding = 120.dp,
        )
    }
}

internal fun buildDialIntent(rawPhone : String) : Intent? {
    val clean = rawPhone.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) return null
    return Intent(Intent.ACTION_DIAL, "tel:$clean".toUri())
}

internal fun dialNumber(context : Context, rawPhone : String) {
    val intent = buildDialIntent(rawPhone) ?: return
    runCatching { context.startActivity(intent) }
}
