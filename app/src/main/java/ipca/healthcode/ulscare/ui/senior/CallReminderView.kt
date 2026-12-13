package ipca.healthcode.ulscare.ui.senior

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsPreview
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsCallColors
import ipca.healthcode.ulscare.ui.theme.UlsShapes

// Ecrã de lembrete estilo chamada (mockup claro-senior-call.png).
// Aviso anti-burla sempre visível, leitura automática por voz (TTS),
// «Mais tarde» adia 20 min e «Atender» abre o Início sem marcar automaticamente como tomada.
@Composable
fun CallReminderView(
    medicationId : String?,
    date : String?,
    time : String?,
    onAnswer : () -> Unit,
    onDismiss : () -> Unit,
) {
    val viewModel : CallReminderViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speaking by Speaker.isSpeaking.collectAsState()

    LaunchedEffect(Unit) {
        Speaker.init(context)
    }

    LaunchedEffect(medicationId, date, time) {
        viewModel.load(medicationId, date, time)
    }

    LaunchedEffect(uiState.isReady, uiState.speechText) {
        if (uiState.isReady && uiState.speechText.isNotBlank()) {
            Speaker.speak(uiState.speechText)
        }
    }

    DisposableEffect(Unit) {
        onDispose { Speaker.stop() }
    }

    CallReminderContent(
        uiState = uiState,
        speaking = speaking,
        onToggleSpeak = {
            if (speaking) Speaker.stop()
            else if (uiState.speechText.isNotBlank()) Speaker.speak(uiState.speechText)
        },
        onSnooze = {
            Speaker.stop()
            viewModel.snooze20Min(onDone = onDismiss)
        },
        onAnswer = {
            Speaker.stop()
            onAnswer()
        },
    )
}

@Composable
fun CallReminderContent(
    uiState : CallReminderViewState,
    speaking : Boolean = false,
    onToggleSpeak : () -> Unit = {},
    onSnooze : () -> Unit = {},
    onAnswer : () -> Unit = {},
) {
    val haptics = LocalHapticFeedback.current
    val reduceMotion = Uls.metrics.reduceMotion

    val pulseTransition = rememberInfiniteTransition(label = "callPulse")
    val pulseScale = if (reduceMotion) {
        null
    } else {
        pulseTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "callPulseScale",
        )
    }
    val pulseAlpha = if (reduceMotion) {
        null
    } else {
        pulseTransition.animateFloat(
            initialValue = 0.42f,
            targetValue = 0.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "callPulseAlpha",
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UlsCallColors.backdrop)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Data e hora grandes no topo (como no ecrã bloqueado do mockup)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp),
            ) {
                if (uiState.dateLabel.isNotBlank()) {
                    Text(
                        text = uiState.dateLabel,
                        style = Uls.type.body,
                        color = UlsCallColors.inkSub,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(4.dp))
                FixedTextSize {
                    Text(
                        text = uiState.timeLabel.ifBlank { "--:--" },
                        fontSize = 58.sp,
                        lineHeight = 62.sp,
                        fontWeight = FontWeight.Bold,
                        color = UlsCallColors.ink,
                        letterSpacing = (-1.5).sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Centro: ícone pulsante + nome da aplicação + pílula do medicamento + aviso anti-burla
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
            ) {
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .graphicsLayer {
                                val s = pulseScale?.value ?: 1f
                                scaleX = s
                                scaleY = s
                                alpha = pulseAlpha?.value ?: 0.25f
                            }
                            .clip(CircleShape)
                            .background(UlsCallColors.answerBg)
                    )
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(UlsCallColors.surface)
                            .border(1.5.dp, UlsCallColors.ring, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ph_pill_fill),
                            contentDescription = null,
                            tint = UlsCallColors.ink,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }

                Text(
                    text = "Os meus cuidados",
                    style = Uls.type.title,
                    color = UlsCallColors.ink,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "A aplicação está a ligar…",
                    style = Uls.type.body,
                    color = UlsCallColors.inkSub,
                    textAlign = TextAlign.Center,
                )

                // Cartão escuro da toma
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(UlsShapes.card)
                        .background(UlsCallColors.surface)
                        .border(1.dp, UlsCallColors.ring, UlsShapes.card)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = uiState.medicationTitle.ifBlank { "Lembrete de medicação" },
                        style = Uls.type.headline,
                        color = UlsCallColors.ink,
                        textAlign = TextAlign.Center,
                    )
                    if (uiState.doseLine.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = uiState.doseLine,
                            style = Uls.type.body,
                            color = UlsCallColors.inkSub,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Controlo de áudio: repetir ou parar a leitura por voz
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(UlsCallColors.surface)
                        .border(1.dp, UlsCallColors.ring, CircleShape)
                        .pressable(
                            role = Role.Button,
                            onClick = onToggleSpeak,
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ph_speaker_high_fill),
                        contentDescription = null,
                        tint = UlsCallColors.ink,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (speaking) "Parar voz" else "Ouvir outra vez",
                        style = Uls.type.bodyStrong,
                        color = UlsCallColors.ink,
                    )
                }

                // Aviso anti-burla explícito (Proposta §3.4 / Plano Fase 3)
                Text(
                    text = "Não é uma chamada telefónica, é a aplicação. Nunca lhe pede códigos nem dados.",
                    style = Uls.type.sub,
                    color = UlsCallColors.inkSub,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Dois botões grandes circulares (72 dp): Mais tarde (laranja) e Atender (verde)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top,
            ) {
                CallActionCircle(
                    label = "Mais tarde",
                    sublabel = "Adiar 20 min",
                    icon = R.drawable.ph_clock_fill,
                    bg = UlsCallColors.snoozeBg,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSnooze()
                    },
                )
                CallActionCircle(
                    label = "Atender",
                    sublabel = "Ver a toma",
                    icon = R.drawable.ph_phone_fill,
                    bg = UlsCallColors.answerBg,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAnswer()
                    },
                )
            }
        }
    }
}

@Composable
private fun CallActionCircle(
    label : String,
    sublabel : String,
    icon : Int,
    bg : Color,
    onClick : () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .semantics(mergeDescendants = true) { contentDescription = "$label. $sublabel" }
            .pressable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = UlsCallColors.ink,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            style = Uls.type.bodyStrong,
            color = UlsCallColors.ink,
            textAlign = TextAlign.Center,
        )
        Text(
            text = sublabel,
            style = Uls.type.caption,
            color = UlsCallColors.inkSub,
            textAlign = TextAlign.Center,
        )
    }
}

 @UlsPreview
@Composable
fun CallReminderViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        CallReminderContent(
            uiState = CallReminderViewState(
                dateLabel = "Quinta-feira, 20 de novembro",
                timeLabel = "20:00",
                medicationId = "m1",
                dateKey = PreviewFixtures.TODAY_KEY,
                doseTime = "20:00",
                medicationTitle = "Metformina 850 mg",
                doseLine = "1 comprimido com o jantar · caixa verde",
                isReady = true,
            )
        )
    }
}
