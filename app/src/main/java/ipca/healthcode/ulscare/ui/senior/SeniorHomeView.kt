package ipca.healthcode.ulscare.ui.senior

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.toTimeHHmm
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.LargeTitle
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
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
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import ipca.healthcode.ulscare.ui.theme.boxColorLabelPt

// Separador «Início» do perfil Sénior (mockup claro-senior-home.png):
// uma toma de cada vez, contraste >= 7:1, botões de 64 dp e controlos «Ouvir» e «A+ Letra maior».
@Composable
fun SeniorHomeView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onLargeText : (Boolean) -> Unit,
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit,
    onOpenBoxes : () -> Unit,
    onOpenFalls : () -> Unit,
    onOpenCallReminder : (medicationId : String, date : String, time : String) -> Unit,
    onAddMedication : () -> Unit,
) {
    val viewModel : SeniorHomeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.refreshNow()
    }

    SeniorHomeContent(
        uiState = uiState,
        settings = settings,
        bottomPadding = bottomPadding,
        onMarkTaken = viewModel::markTaken,
        onUndoDose = viewModel::undoDose,
        onSnooze20Min = viewModel::snooze20Min,
        onSearch = onSearch,
        onProfile = onProfile,
        onLargeText = onLargeText,
        onNotTaken = onNotTaken,
        onOpenBoxes = onOpenBoxes,
        onOpenFalls = onOpenFalls,
        onOpenCallReminder = onOpenCallReminder,
        onAddMedication = onAddMedication,
    )
}

@Composable
fun SeniorHomeContent(
    uiState : SeniorHomeViewState,
    settings : UserSettings,
    bottomPadding : Dp,
    onMarkTaken : (DoseOccurrence) -> Unit = {},
    onUndoDose : (DoseOccurrence) -> Unit = {},
    onSnooze20Min : (DoseOccurrence) -> Unit = {},
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onLargeText : (Boolean) -> Unit = {},
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit = { _, _, _ -> },
    onOpenBoxes : () -> Unit = {},
    onOpenFalls : () -> Unit = {},
    onOpenCallReminder : (medicationId : String, date : String, time : String) -> Unit = { _, _, _ -> },
    onAddMedication : () -> Unit = {},
) {
    val colors = Uls.colors
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .profileWash()
            .verticalScroll(scrollState)
    ) {
        ScreenHeader(
            eyebrow = "Hoje",
            subtitle = uiState.headerDate,
            initials = settings.initials,
            onSearch = onSearch,
            onProfile = onProfile,
        )

        LargeTitle(uiState.greetingTitle)

        // Controlos rápidos fixos (Ouvir + A+ Letra maior), sem escalar para manter o alinhamento do mockup.
        FixedTextSize {
            Row(
                modifier = Modifier
                    .padding(horizontal = Uls.metrics.screenPadding)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpeakPill(speechText = uiState.speechSummary)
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
            if (uiState.isLoading) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(UlsShapes.card)
                        .background(colors.fill)
                )
            } else if (!uiState.hasAnyMedication) {
                EmptyState(
                    icon = R.drawable.ph_pill_fill,
                    title = "Ainda não há tomas",
                    text = "Peça a um familiar para juntar as suas caixas ou adicione agora. Depois aparece aqui uma toma de cada vez.",
                    showGhostBox = true,
                    ctaLabel = "Adicionar caixa",
                    onCta = onAddMedication,
                )
            } else {
                if (uiState.allDoneToday) {
                    UlsCard(
                        containerColor = colors.greenTint,
                        contentPadding = 18.dp,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                painterResource(R.drawable.ph_check_bold),
                                contentDescription = null,
                                tint = colors.green,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "Tudo tomado por agora",
                                style = Uls.type.headline,
                                color = colors.ink,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Registou ${uiState.takenCount} de ${uiState.totalCount} tomas de hoje. Muito bem!",
                            style = Uls.type.body,
                            color = colors.ink2,
                        )
                    }
                }

                val dose = uiState.currentDose
                if (dose != null) {
                    SeniorSingleDoseCard(
                        dose = dose,
                        onTake = {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onMarkTaken(dose)
                        },
                        onUndo = { onUndoDose(dose) },
                        onSnooze = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onSnooze20Min(dose)
                        },
                        onNotTaken = {
                            haptics.performHapticFeedback(HapticFeedbackType.Reject)
                            onNotTaken(dose.medication.id, dose.date, dose.time)
                        },
                    )
                } else {
                    UlsCard(contentPadding = 20.dp) {
                        Text("Sem tomas marcadas hoje", style = Uls.type.headline, color = colors.ink)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "As suas caixas atuais são de toma apenas quando precisa.",
                            style = Uls.type.body,
                            color = colors.ink2,
                        )
                    }
                }

                // Atalhos calmos abaixo da toma principal (mockup: «Os meus medicamentos» e «Alta e casa segura»).
                GroupedList {
                    ListRow(
                        title = "Os meus medicamentos",
                        subtitle = "Ver todas as caixas em letra grande",
                        leading = {
                            Icon(
                                painterResource(R.drawable.ph_pill_fill),
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(22.dp),
                            )
                        },
                        onClick = onOpenBoxes,
                    )
                    RowDivider(startIndent = 52.dp)
                    ListRow(
                        title = "Alta e casa segura",
                        subtitle = "Cuidados após a alta e prevenção de quedas",
                        leading = {
                            Icon(
                                painterResource(R.drawable.ph_person_simple_walk_fill),
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(22.dp),
                            )
                        },
                        onClick = onOpenFalls,
                    )
                    if (dose != null) {
                        RowDivider(startIndent = 52.dp)
                        ListRow(
                            title = "Ver lembrete de chamada",
                            subtitle = "Pré-visualizar o aviso sonoro das ${dose.time}",
                            leading = {
                                Icon(
                                    painterResource(R.drawable.ph_phone_fill),
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(22.dp),
                                )
                            },
                            onClick = { onOpenCallReminder(dose.medication.id, dose.date, dose.time) },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(bottomPadding + 20.dp))
    }
}

@Composable
private fun SeniorSingleDoseCard(
    dose : DoseOccurrence,
    onTake : () -> Unit,
    onUndo : () -> Unit,
    onSnooze : () -> Unit,
    onNotTaken : () -> Unit,
) {
    val colors = Uls.colors
    val intake = dose.intake
    val isTaken = intake?.status == IntakeStatus.TOMADA
    val isNotTaken = intake?.status == IntakeStatus.NAO_TOMADA || intake?.status == IntakeStatus.DUVIDA
    val isSnoozed = !isTaken && !isNotTaken && dose.snoozedUntilMillis != null

    val badgeText = when {
        isTaken -> "Tomada"
        isNotTaken -> "Não tomada"
        isSnoozed -> "Adiada 20 min"
        else -> "Por tomar"
    }
    val badgeColor = when {
        isTaken -> colors.green
        isNotTaken -> colors.red
        isSnoozed -> colors.ink2
        else -> colors.orange
    }
    val badgeBg = when {
        isTaken -> colors.greenTint
        isNotTaken -> colors.redTint
        isSnoozed -> colors.fill
        else -> colors.orangeTint
    }

    val med = dose.medication
    val medTitle = med.activeIngredient.ifBlank { med.name }
    val medMeta = listOf(med.strength, boxColorLabelPt(med.colorHex))
        .filter { it.isNotBlank() }
        .joinToString(" · ")
    val instruction = med.dose.trim().let { if (it.endsWith(".")) it else "$it." }

    UlsCard(hi = true, contentPadding = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = SeniorHomeViewModel.momentHeadingForTime(dose.time),
                style = Uls.type.bodyStrong,
                color = colors.ink2,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            BadgePill(text = badgeText, color = badgeColor, background = badgeBg)
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = dose.time,
            style = Uls.type.display,
            color = colors.ink,
        )

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(thickness = 0.5.dp, color = colors.sep)
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MedBoxArt(
                bandColor = Color(med.colorHex),
                strength = med.strength,
                width = 62.dp,
                height = 70.dp,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = medTitle,
                    style = Uls.type.title.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                )
                if (medMeta.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = medMeta,
                        style = Uls.type.sub,
                        color = colors.ink2,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(thickness = 0.5.dp, color = colors.sep)
        Spacer(Modifier.height(14.dp))

        Text(
            text = instruction,
            style = Uls.type.bodyStrong,
            color = colors.ink,
        )

        Spacer(Modifier.height(18.dp))
        if (intake == null) {
            PrimaryButton(
                text = "Já tomei",
                icon = R.drawable.ph_check_bold,
                onClick = onTake,
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Não tomei ou tenho dúvidas",
                inHero = true,
                onClick = onNotTaken,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            TextButtonLink(
                text = if (isSnoozed) "Adiar mais 20 minutos" else "Lembrar daqui a 20 minutos",
                onClick = onSnooze,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            val registeredAt = intake.registeredAt.toTimeHHmm()
            Text(
                text = if (isTaken) "Registada como tomada às $registeredAt." else "Registada como não tomada às $registeredAt.",
                style = Uls.type.sub,
                color = colors.ink2,
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = "Desfazer registo",
                onClick = onUndo,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@UlsLightDarkPreview
@Composable
fun SeniorHomeViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        SeniorHomeContent(
            uiState = SeniorHomeViewState(
                greetingTitle = "Boa tarde, D. Maria!",
                headerDate = PreviewFixtures.HEADER_DATE,
                currentDose = PreviewFixtures.nextDose,
                takenCount = 2,
                totalCount = 3,
                allDoneToday = false,
                hasAnyMedication = true,
                speechSummary = "Próxima toma às 20:00, Metformina 850 mg.",
                isLoading = false,
            ),
            settings = PreviewFixtures.seniorSettings,
            bottomPadding = 120.dp,
        )
    }
}
