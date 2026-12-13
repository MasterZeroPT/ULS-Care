package ipca.healthcode.ulscare.ui.today

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.app.ActivityCompat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.LOCALE_PT
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.reminders.ReminderScheduler
import ipca.healthcode.ulscare.repositories.LessonsRepository
import ipca.healthcode.ulscare.ui.lock.findActivity
import ipca.healthcode.ulscare.toHeaderDate
import ipca.healthcode.ulscare.toMinutesOfDay
import ipca.healthcode.ulscare.toTimeHHmm
import ipca.healthcode.ulscare.ui.components.AdherenceRing
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.LargeTitle
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.MonthCalendarSheet
import ipca.healthcode.ulscare.ui.components.MonthDaySummary
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SectionHeaderWithLink
import ipca.healthcode.ulscare.ui.components.SegmentedBar
import ipca.healthcode.ulscare.ui.components.SpeakIconButton
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.cardElevation
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.components.staggerItem
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import java.util.Date
import kotlin.math.absoluteValue

@Composable
fun TodayView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onHistory : () -> Unit,
    onStock : () -> Unit,
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit,
    onAppointment : () -> Unit,
    onPlaces : () -> Unit,
    onGuide : (String) -> Unit,
    onAddMedication : () -> Unit = {},
) {
    val viewModel : TodayViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) viewModel.refreshNow()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val context = LocalContext.current
    var notifGranted by remember { mutableStateOf(ReminderScheduler.hasNotificationPermission(context)) }
    var notifRequested by rememberSaveable { mutableStateOf(false) }
    var notifPromptDismissed by rememberSaveable { mutableStateOf(false) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
        notifRequested = true
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notifGranted = ReminderScheduler.hasNotificationPermission(context)
    }
    val showNotifPrompt = settings.profile == Profile.ADULTO &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !notifGranted &&
        !notifPromptDismissed &&
        uiState.activeRegularMeds.isNotEmpty()

    TodayContent(
        uiState = uiState,
        settings = settings,
        bottomPadding = bottomPadding,
        showNotifPrompt = showNotifPrompt,
        onActivateNotifications = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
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
            }
        },
        onDismissNotifications = { notifPromptDismissed = true },
        onMarkTaken = viewModel::markTaken,
        onUndoDose = viewModel::undoDose,
        onSnooze20Min = viewModel::snooze20Min,
        monthGridProvider = viewModel::monthGrid,
        onSearch = onSearch,
        onProfile = onProfile,
        onHistory = onHistory,
        onStock = onStock,
        onNotTaken = onNotTaken,
        onAppointment = onAppointment,
        onPlaces = onPlaces,
        onGuide = onGuide,
        onAddMedication = onAddMedication,
    )
}

@Composable
fun TodayContent(
    uiState : TodayViewState,
    settings : UserSettings,
    bottomPadding : Dp,
    showNotifPrompt : Boolean = false,
    onActivateNotifications : () -> Unit = {},
    onDismissNotifications : () -> Unit = {},
    onMarkTaken : (DoseOccurrence) -> Unit = {},
    onUndoDose : (DoseOccurrence) -> Unit = {},
    onSnooze20Min : (DoseOccurrence) -> Unit = {},
    monthGridProvider : (year : Int, month : Int) -> Pair<Int, List<MonthDaySummary>> = { _, _ -> 0 to emptyList() },
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onHistory : () -> Unit = {},
    onStock : () -> Unit = {},
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit = { _, _, _ -> },
    onAppointment : () -> Unit = {},
    onPlaces : () -> Unit = {},
    onGuide : (String) -> Unit = {},
    onAddMedication : () -> Unit = {},
) {
    val colors = Uls.colors
    var monthOpen by rememberSaveable { mutableStateOf(false) }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg)
                .profileWash()
                .verticalScroll(scrollState)
        ) {
            ScreenHeader(
                eyebrow = "Hoje",
                subtitle = uiState.headerDate.ifBlank { Date().toHeaderDate() },
                initials = settings.initials,
                onSearch = onSearch,
                onProfile = onProfile,
                onDateClick = { monthOpen = true }
            )

            LargeTitle(uiState.greetingTitle)

            if (uiState.isLoading) {
                Column(
                    modifier = Modifier.padding(horizontal = Uls.metrics.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(Modifier.fillMaxWidth().height(110.dp).clip(UlsShapes.card).background(colors.fill))
                    Box(Modifier.fillMaxWidth().height(210.dp).clip(UlsShapes.card).background(colors.fill))
                }
            } else if (!uiState.hasAnyMedication) {
                EmptyState(
                    icon = R.drawable.ph_pill_fill,
                    title = "Ainda não tem caixas",
                    text = "Toque em + para adicionar a sua primeira caixa. As tomas do dia aparecem aqui.",
                    showGhostBox = true,
                    ctaLabel = "Adicionar caixa",
                    onCta = onAddMedication,
                    modifier = Modifier.padding(horizontal = Uls.metrics.screenPadding)
                )
            } else {
                Column(Modifier.padding(horizontal = Uls.metrics.screenPadding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val todayRatio = if (uiState.todayTotal > 0) {
                            uiState.todayDone.toFloat() / uiState.todayTotal
                        } else 0f
                        AdherenceRing(
                            ratio = todayRatio,
                            valueText = uiState.todayDone.toString(),
                            unitText = "/${uiState.todayTotal}",
                            caption = "Tomas hoje",
                            startColor = colors.ringGreenStart,
                            endColor = colors.ringGreenEnd,
                            onClick = onHistory,
                            modifier = Modifier.weight(1f)
                        )
                        AdherenceRing(
                            ratio = uiState.weekPct / 100f,
                            valueText = uiState.weekPct.toString(),
                            unitText = "%",
                            caption = "Esta semana",
                            startColor = colors.ringTealStart,
                            endColor = colors.ringTealEnd,
                            onClick = onHistory,
                            modifier = Modifier.weight(1f)
                        )
                        AdherenceRing(
                            ratio = (uiState.daysInHome / 30f).coerceIn(0f, 1f),
                            valueText = uiState.daysInHome.toString(),
                            unitText = "d",
                            caption = "Em casa",
                            startColor = if (uiState.daysInHome <= 7) colors.ringAmberStart else colors.ringGreenStart,
                            endColor = if (uiState.daysInHome <= 7) colors.ringAmberEnd else colors.ringGreenEnd,
                            onClick = onStock,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    uiState.nextDose?.let { dose ->
                        DoseHeroCard(
                            dose = dose,
                            speechText = buildTodaySpeech(uiState),
                            onTake = { onMarkTaken(dose) },
                            onUndo = { onUndoDose(dose) },
                            onSnooze = { onSnooze20Min(dose) },
                            onNotTaken = { onNotTaken(dose.medication.id, dose.date, dose.time) },
                            modifier = Modifier.staggerItem(0)
                        )
                    }

                    if (showNotifPrompt) {
                        Spacer(Modifier.height(14.dp))
                        NotificationPromptCard(
                            onActivate = onActivateNotifications,
                            onDismiss = onDismissNotifications
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    LeafletCarouselDeck(
                        nextDoseMedication = uiState.nextDose?.medication,
                        onOpenGuide = onGuide,
                    )

                    if (uiState.todayDoses.isNotEmpty()) {
                        SectionHeaderWithLink(
                            title = "Hoje",
                            linkLabel = "Registo",
                            onLinkClick = onHistory
                        )
                        GroupedList {
                            uiState.todayDoses.forEachIndexed { index, dose ->
                                if (index > 0) RowDivider()
                                TodayDoseRow(dose = dose, nowMinutes = uiState.nowMinutes, onClick = onHistory)
                            }
                        }
                    }

                    if (uiState.stockTiles.isNotEmpty()) {
                        SectionHeaderWithLink(
                            title = "Em casa",
                            linkLabel = "Ver tudo",
                            onLinkClick = onStock
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            uiState.stockTiles.forEachIndexed { index, med ->
                                StockMetricTile(
                                    medication = med,
                                    onClick = onStock,
                                    modifier = Modifier.weight(1f).staggerItem(index + 1)
                                )
                            }
                            if (uiState.stockTiles.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    SectionHeaderWithLink(title = "A seguir")
                    GroupedList {
                        val apt = uiState.nextAppointment
                        if (apt != null) {
                            NextUpRow(
                                icon = R.drawable.ph_calendar_dots_fill,
                                iconTint = colors.blue,
                                title = apt.title,
                                subtitle = "${apt.dateText} · ${apt.timeText} · ${apt.place}",
                                onClick = onAppointment
                            )
                        } else {
                            NextUpRow(
                                icon = R.drawable.ph_calendar_dots_fill,
                                iconTint = colors.blue,
                                title = "Sem consultas marcadas",
                                subtitle = "Toque para registar uma consulta",
                                onClick = onAppointment
                            )
                        }
                        uiState.firstPlace?.let { place ->
                            RowDivider(startIndent = 56.dp)
                            NextUpRow(
                                icon = R.drawable.ph_map_pin_fill,
                                iconTint = colors.orange,
                                title = place.rule,
                                subtitle = "${place.trigger} · ${place.name}",
                                onClick = onPlaces
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(bottomPadding + 16.dp))
        }

        MonthCalendarSheet(
            visible = monthOpen,
            monthOffset = monthOffset,
            onMonthOffsetChange = { monthOffset = it },
            summariesProvider = monthGridProvider,
            onDismiss = { monthOpen = false }
        )
    }
}

@Composable
private fun DoseHeroCard(
    dose : DoseOccurrence,
    speechText : String,
    onTake : () -> Unit,
    onUndo : () -> Unit,
    onSnooze : () -> Unit,
    onNotTaken : () -> Unit,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    val haptics = LocalHapticFeedback.current
    val reduceMotion = Uls.metrics.reduceMotion
    val intake = dose.intake
    val isTaken = intake?.status == IntakeStatus.TOMADA
    val isNotTaken = intake?.status == IntakeStatus.NAO_TOMADA || intake?.status == IntakeStatus.DUVIDA
    val isSnoozed = !isTaken && !isNotTaken && dose.snoozedUntilMillis != null

    val cardScale = remember { Animatable(1f) }
    var prevTaken by remember(dose.medication.id, dose.date, dose.time) { mutableStateOf(isTaken) }
    LaunchedEffect(isTaken, reduceMotion) {
        if (!prevTaken && isTaken && !reduceMotion) {
            cardScale.animateTo(0.98f, tween(90))
            cardScale.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 380f))
        }
        prevTaken = isTaken
    }

    val stateLabel = when {
        isTaken -> "TOMADA"
        isNotTaken -> "NÃO TOMADA"
        isSnoozed -> "ADIADA 20 MIN"
        else -> "PRÓXIMA TOMA"
    }
    val stateColor = when {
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
    val displayTime = dose.snoozedUntilMillis?.takeIf { isSnoozed }?.toTimeHHmm() ?: dose.time
    val momentLabel = dose.medication.moments.lastOrNull()?.withMomentLabel
        ?: "toma habitual"

    UlsCard(
        hi = true,
        shape = SquircleShape(26.dp),
        contentPadding = 20.dp,
        modifier = modifier.graphicsLayer {
            scaleX = cardScale.value
            scaleY = cardScale.value
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.size(22.dp).clip(CircleShape).background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(if (isTaken) R.drawable.ph_check_bold else R.drawable.ph_pill_fill),
                        contentDescription = null,
                        tint = stateColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = stateLabel,
                    style = Uls.type.caption.copy(fontSize = 13.sp, letterSpacing = 0.04.sp),
                    color = stateColor
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(momentLabel, style = Uls.type.foot, color = colors.ink3)
                SpeakIconButton(
                    speechText = speechText,
                    contentDescription = "Ouvir próxima toma",
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = displayTime,
                    style = Uls.type.display,
                    color = colors.ink
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    buildAnnotatedString {
                        append(dose.medication.activeIngredient.ifBlank { dose.medication.name })
                        if (dose.medication.strength.isNotBlank()) {
                            append(" ")
                            withStyle(SpanStyle(color = colors.ink2, fontWeight = FontWeight.Medium)) {
                                append(dose.medication.strength)
                            }
                        }
                    },
                    style = Uls.type.title,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(dose.medication.dose, style = Uls.type.sub, color = colors.ink2)
                if (dose.medication.form.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(colors.surface)
                                .border(1.5.dp, colors.ink3, CircleShape)
                        )
                        Text(dose.medication.form, style = Uls.type.foot, color = colors.ink3)
                    }
                }
            }
            MedBoxArt(
                bandColor = Color(dose.medication.colorHex),
                strength = dose.medication.strength,
                modifier = Modifier.rotate(-8f),
            )
        }

        Spacer(Modifier.height(18.dp))
        AnimatedContent(
            targetState = intake,
            transitionSpec = {
                ((fadeIn(tween(220)) + scaleIn(initialScale = 0.96f)) togetherWith fadeOut(tween(150)))
                    .using(SizeTransform(clip = false))
            },
            label = "doseActions"
        ) { currentIntake ->
            if (currentIntake == null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(
                        text = "Já tomei",
                        icon = R.drawable.ph_check_bold,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onTake()
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryButton(
                            text = "Adiar 20 min",
                            inHero = true,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onSnooze()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = "Não tomei",
                            inHero = true,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                                onNotTaken()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                val timeStr = currentIntake.registeredAt.toTimeHHmm()
                Column {
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.sep))
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painterResource(
                                    if (currentIntake.status == IntakeStatus.TOMADA) R.drawable.ph_check_bold
                                    else R.drawable.ph_info_fill
                                ),
                                contentDescription = null,
                                tint = if (currentIntake.status == IntakeStatus.TOMADA) colors.green else colors.orange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (currentIntake.status == IntakeStatus.TOMADA) "Registada às $timeStr"
                                else "${currentIntake.status.label} · $timeStr",
                                style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                                color = if (currentIntake.status == IntakeStatus.TOMADA) colors.green else colors.orange
                            )
                        }
                        TextButtonLink(
                            text = "Desfazer",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                                onUndo()
                            }
                        )
                    }
                }
            }
        }
    }
}

private data class LeafletTip(
    val guideId : String,
    val title : String,
    val body : String,
    val source : String,
)

@Composable
private fun LeafletCarouselDeck(
    nextDoseMedication : Medication?,
    onOpenGuide : (String) -> Unit,
) {
    val colors = Uls.colors
    val tips = remember(nextDoseMedication?.id, nextDoseMedication?.instructions, nextDoseMedication?.activeIngredient) {
        val nextGuideId = nextDoseMedication?.let { LessonsRepository.guideIdFor(it) }
        val customNote = nextDoseMedication?.instructions?.takeIf { it.isNotBlank() }
        val metforminaTip = LeafletTip(
            guideId = "metformina",
            title = "Para o estômago não se queixar",
            body = if (nextGuideId == "metformina" && customNote != null) customNote else
                "Tome a Metformina a meio ou no fim do jantar, nunca em jejum.",
            source = "Folheto oficial · revisto pela ULS-BE",
        )
        val losartanTip = LeafletTip(
            guideId = "losartan",
            title = "Levantar-se sem tonturas",
            body = if (nextGuideId == "losartan" && customNote != null) customNote else
                "Ao tomar Losartan, sente-se na borda da cama alguns segundos antes de ficar de pé.",
            source = if (nextGuideId == "losartan") "Folheto oficial · revisto pela ULS-BE" else "Guia ULS-BE · Tensão arterial",
        )
        val extraFirst = if (nextGuideId == "paracetamol") {
            listOf(
                LeafletTip(
                    guideId = "paracetamol",
                    title = "Intervalo seguro entre tomas",
                    body = customNote ?: "Respeite pelo menos 6 a 8 horas entre tomas e evite somar com antigripais.",
                    source = "Folheto oficial · revisto pela ULS-BE",
                )
            )
        } else emptyList()
        val ordered = when (nextGuideId) {
            "losartan" -> listOf(losartanTip, metforminaTip)
            "paracetamol" -> extraFirst + listOf(metforminaTip, losartanTip)
            else -> listOf(metforminaTip, losartanTip)
        }
        ordered + listOf(
            LeafletTip(
                guideId = "teas",
                title = "Chás seguros e o que evitar",
                body = "Camomila e tília são seguras à noite; evite hipericão e sumo de toranja sem falar com o médico.",
                source = "Semáforo de chás · ULS-BE",
            ),
            LeafletTip(
                guideId = "surgery",
                title = "Preparação segura antes de exames",
                body = "Confirme o jejum de 6 horas e traga sempre um acompanhante adulto no dia da cirurgia.",
                source = "Guia de cirurgia · ULS-BE",
            ),
        )
    }
    val pagerState = rememberPagerState(pageCount = { tips.size })
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .drop(1)
            .collect {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
    }

    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Box(Modifier.fillMaxWidth()) {
            // Cartões de fundo animados em baralho reativo ao deslize horizontal (lido em graphicsLayer).
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(26.dp)
                    .graphicsLayer {
                        val remaining = (tips.size - 1) - pagerState.currentPage
                        val offset = pagerState.currentPageOffsetFraction
                        val progress = offset.absoluteValue.coerceIn(0f, 1f)
                        val showLayer2 = remaining >= 2 || (remaining == 1 && offset < 0f)
                        alpha = if (showLayer2) 0.55f + 0.27f * progress else 0f
                        scaleX = 0.88f + 0.06f * progress
                        translationY = (-6.dp).toPx() * progress
                    }
                    .cardElevation(SquircleShape(20.dp), elevated = true, containerColor = colors.surface.copy(alpha = 0.68f))
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .height(26.dp)
                    .graphicsLayer {
                        val remaining = (tips.size - 1) - pagerState.currentPage
                        val offset = pagerState.currentPageOffsetFraction
                        val progress = offset.absoluteValue.coerceIn(0f, 1f)
                        val showLayer1 = remaining >= 1 || offset < 0f
                        alpha = if (showLayer1) 0.82f + 0.18f * progress else 0f
                        scaleX = 0.94f + 0.06f * progress
                        translationY = (-6.dp).toPx() * progress
                    }
                    .cardElevation(SquircleShape(22.dp), elevated = true, containerColor = colors.surface.copy(alpha = 0.88f))
            )
            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp,
                contentPadding = PaddingValues(bottom = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val tip = tips[page]
                UlsCard(
                    onClick = { onOpenGuide(tip.guideId) },
                    shape = SquircleShape(24.dp),
                    contentPadding = 16.dp,
                    modifier = Modifier.graphicsLayer {
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                        val scale = 1f - 0.04f * pageOffset.coerceIn(0f, 1f)
                        scaleX = scale
                        scaleY = scale
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ph_leaf_fill),
                                contentDescription = null,
                                tint = colors.green,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(tip.title, style = Uls.type.headline, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            "${page + 1}/${tips.size}",
                            style = Uls.type.foot,
                            color = colors.ink3
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(tip.body, style = Uls.type.sub, color = colors.ink2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tip.source, style = Uls.type.foot, color = colors.ink3)
                        Box(
                            modifier = Modifier.size(31.dp).clip(CircleShape).background(colors.fill),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painterResource(R.drawable.ph_arrow_right_bold),
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        val activePage by remember { derivedStateOf { pagerState.currentPage } }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(tips.size) { index ->
                val active = index == activePage
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = if (active) 16.dp else 6.dp, height = 6.dp)
                        .clip(CircleShape)
                        .background(if (active) colors.accent else colors.fill2)
                )
            }
        }
    }
}

private data class DoseStatusUi(
    val label : String,
    val color : Color,
    val iconRes : Int? = null,
    val showDot : Boolean = false,
)

@Composable
private fun TodayDoseRow(dose : DoseOccurrence, nowMinutes : Int, onClick : () -> Unit) {
    val colors = Uls.colors
    val status = dose.intake?.status
    val doseMins = dose.time.toMinutesOfDay() ?: 0
    val statusUi = when {
        status == IntakeStatus.TOMADA -> DoseStatusUi(
            label = dose.intake.registeredAt.toTimeHHmm(),
            color = colors.green,
            iconRes = R.drawable.ph_check_bold,
        )
        status == IntakeStatus.NAO_TOMADA -> DoseStatusUi("Não tomou", colors.red)
        status == IntakeStatus.DUVIDA -> DoseStatusUi("Com dúvida", colors.orange)
        doseMins >= nowMinutes -> DoseStatusUi("A seguir", colors.ink3)
        else -> DoseStatusUi("Sem registo", colors.ink2, showDot = true)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick, pressedScale = 0.99f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = dose.time,
            style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
            color = colors.ink,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.widthIn(min = 56.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = "${dose.medication.activeIngredient} ${dose.medication.strength}".trim(),
                style = Uls.type.bodyStrong,
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = dose.medication.dose,
                style = Uls.type.foot,
                color = colors.ink2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            if (statusUi.iconRes != null) {
                Icon(painterResource(statusUi.iconRes), contentDescription = null, tint = statusUi.color, modifier = Modifier.size(14.dp))
            } else if (statusUi.showDot) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(colors.orange))
            }
            Text(statusUi.label, style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold), color = statusUi.color)
        }
    }
}

@Composable
private fun StockMetricTile(
    medication : Medication,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    val days = medication.daysRemaining() ?: 0
    UlsCard(
        onClick = onClick,
        shape = SquircleShape(22.dp),
        contentPadding = 14.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = medication.activeIngredient.split(" ").firstOrNull().orEmpty(),
                style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painterResource(R.drawable.ph_caret_right_bold),
                contentDescription = null,
                tint = colors.ink3,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            buildAnnotatedString {
                append("$days")
                withStyle(SpanStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colors.ink2)) {
                    append(" dias")
                }
            },
            style = Uls.type.largeTitle,
            color = colors.ink
        )
        Text("${medication.stockQty} comprimidos", style = Uls.type.foot, color = colors.ink3)
        Spacer(Modifier.height(10.dp))
        SegmentedBar(days = days)
    }
}

@Composable
private fun NextUpRow(
    icon : Int,
    iconTint : Color,
    title : String,
    subtitle : String,
    onClick : () -> Unit,
) {
    val colors = Uls.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick, pressedScale = 0.99f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = Uls.type.bodyStrong, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = Uls.type.foot, color = colors.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(painterResource(R.drawable.ph_caret_right_bold), contentDescription = null, tint = colors.ink3, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun NotificationPromptCard(
    onActivate : () -> Unit,
    onDismiss : () -> Unit,
) {
    val colors = Uls.colors
    UlsCard(shape = SquircleShape(22.dp), contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(SquircleShape(12.dp))
                    .background(colors.orangeTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ph_bell_fill),
                    contentDescription = null,
                    tint = colors.orange,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "Ative as notificações para receber os lembretes das suas tomas",
                style = Uls.type.bodyStrong,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PrimaryButton(
                text = "Ativar",
                compact = true,
                onClick = onActivate,
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            )
            SecondaryButton(
                text = "Agora não",
                compact = true,
                onClick = onDismiss,
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            )
        }
    }
}

private fun buildTodaySpeech(state : TodayViewState) : String {
    if (!state.hasAnyMedication) {
        return "${state.greetingTitle} Ainda não tem caixas registadas."
    }
    val next = state.nextDose
    val nextPart = if (next != null) {
        val status = when (next.intake?.status) {
            IntakeStatus.TOMADA -> "já tomada"
            IntakeStatus.NAO_TOMADA -> "registada como não tomada"
            IntakeStatus.DUVIDA -> "registada com dúvida"
            null -> "pendente"
        }
        "Próxima toma às ${next.time}: ${next.medication.activeIngredient} ${next.medication.strength}, ${next.medication.dose}, estado $status."
    } else ""
    return "${state.greetingTitle} Hoje tomou ${state.todayDone} de ${state.todayTotal} tomas. Adesão semanal ${state.weekPct} por cento. $nextPart"
}

@UlsLightDarkPreview
@Composable
fun TodayViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        TodayContent(
            uiState = TodayViewState(
                greetingTitle = "Boa tarde, Ricardo!",
                headerDate = PreviewFixtures.HEADER_DATE,
                nowMinutes = 18 * 60 + 30,
                todayDone = 2,
                todayTotal = 3,
                weekPct = 91,
                daysInHome = 6,
                nextDose = PreviewFixtures.nextDose,
                todayDoses = PreviewFixtures.todayDoses,
                stockTiles = PreviewFixtures.medications.take(2),
                nextAppointment = PreviewFixtures.appointments.first(),
                firstPlace = PreviewFixtures.carePlaces.first(),
                hasAnyMedication = true,
                activeRegularMeds = PreviewFixtures.medications.take(2),
                isLoading = false,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}
