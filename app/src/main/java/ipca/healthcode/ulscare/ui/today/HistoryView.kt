package ipca.healthcode.ulscare.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.LessonsRepository
import ipca.healthcode.ulscare.toTimeHHmm
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.MonthCalendarSheet
import ipca.healthcode.ulscare.ui.components.MonthDaySummary
import ipca.healthcode.ulscare.ui.components.SectionHeaderWithLink
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun HistoryView(
    onBack : () -> Unit,
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit,
    onGuide : (String) -> Unit,
    onMedicationDetail : (String) -> Unit = {},
) {
    val viewModel : HistoryViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) viewModel.refreshNow()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    HistoryContent(
        uiState = uiState,
        onBack = onBack,
        onSelectDate = viewModel::selectDate,
        onSetDoseState = viewModel::setDoseState,
        monthGridProvider = viewModel::monthGrid,
        onNotTaken = onNotTaken,
        onGuide = onGuide,
        onMedicationDetail = onMedicationDetail,
    )
}

@Composable
fun HistoryContent(
    uiState : HistoryViewState,
    onBack : () -> Unit = {},
    onSelectDate : (String?) -> Unit = {},
    onSetDoseState : (DoseOccurrence, IntakeStatus?) -> Unit = { _, _ -> },
    monthGridProvider : (year : Int, month : Int) -> Pair<Int, List<MonthDaySummary>> = { _, _ -> 0 to emptyList() },
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit = { _, _, _ -> },
    onGuide : (String) -> Unit = {},
    onMedicationDetail : (String) -> Unit = {},
) {
    val colors = Uls.colors
    var monthOpen by rememberSaveable { mutableStateOf(false) }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }

    Box(Modifier.fillMaxSize()) {
        FormScaffold(
            title = "Registo",
            onBack = onBack,
            actions = {
                GlassPill(
                    text = "Mês",
                    icon = R.drawable.ph_calendar_dots_fill,
                    onClick = { monthOpen = true }
                )
            }
        ) {
            Text(uiState.monthLabel, style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold), color = colors.ink2)
            Spacer(Modifier.height(14.dp))

            // Faixa semanal de 7 dias
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                uiState.weekDays.forEach { day ->
                    WeekJournalCell(
                        day = day,
                        onClick = if (!day.isFuture) ({ onSelectDate(day.dateKey) }) else null,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.sep))

            SectionHeaderWithLink(
                title = uiState.selectedDateTitle,
                linkLabel = if (!uiState.isSelectedToday) "Voltar a hoje" else null,
                onLinkClick = { onSelectDate(null) },
            )
            Text(
                "Toque no visto quando tomar. Fica guardado neste telemóvel, com quem registou.",
                style = Uls.type.foot,
                color = colors.ink3
            )
            Spacer(Modifier.height(10.dp))

            if (uiState.selectedDoses.isEmpty()) {
                EmptyState(
                    icon = R.drawable.ph_pill_fill,
                    title = "Sem tomas agendadas",
                    text = if (uiState.isSelectedToday) {
                        "Adicione uma caixa com horários regulares para registar as tomas do dia."
                    } else {
                        "Sem tomas regulares registadas para este dia."
                    }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.selectedDoses.forEach { dose ->
                        HistoryDoseRow(
                            dose = dose,
                            onSelect = { status -> onSetDoseState(dose, status) }
                        )
                    }
                }
            }

            if (uiState.prnMedications.isNotEmpty()) {
                SectionHeaderWithLink(title = "Se precisar")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.prnMedications.forEach { med ->
                        val guideId = LessonsRepository.guideIdFor(med)
                        PrnMedRow(
                            medication = med,
                            onClick = {
                                if (guideId != null) onGuide(guideId) else onMedicationDetail(med.id)
                            }
                        )
                    }
                }
            }

            val notTakenTarget = uiState.selectedDoses.firstOrNull { it.intake == null }
                ?: uiState.selectedDoses.lastOrNull()
            notTakenTarget?.let { target ->
                Spacer(Modifier.height(18.dp))
                UlsCard(
                    onClick = { onNotTaken(target.medication.id, target.date, target.time) },
                    shape = SquircleShape(26.dp),
                    contentPadding = 16.dp
                ) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Esqueci-me de uma toma", style = Uls.type.headline, color = colors.ink)
                        Spacer(Modifier.height(2.dp))
                        Text("Ver o que fazer, passo a passo", style = Uls.type.foot, color = colors.ink3)
                    }
                }
            }
        }

        MonthCalendarSheet(
            visible = monthOpen,
            monthOffset = monthOffset,
            onMonthOffsetChange = { monthOffset = it },
            summariesProvider = monthGridProvider,
            onSelectDate = { key ->
                onSelectDate(key)
                monthOpen = false
            },
            onSelectToday = { onSelectDate(null) },
            onDismiss = { monthOpen = false }
        )
    }
}

@Composable
private fun WeekJournalCell(
    day : HistoryDayBadge,
    onClick : (() -> Unit)?,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    val ratio = if (day.total > 0) day.done.toFloat() / day.total else 0f
    val allDone = !day.isFuture && day.total > 0 && day.done >= day.total
    val partial = !day.isFuture && day.done > 0 && day.done < day.total
    val cellShape = SquircleShape(18.dp)

    Column(
        modifier = modifier
            .clip(cellShape)
            .background(
                when {
                    day.isSelected -> colors.surface
                    day.isToday -> colors.fill
                    else -> Color.Transparent
                }
            )
            .then(
                when {
                    day.isSelected -> Modifier.border(1.5.dp, colors.accent, cellShape)
                    day.isToday -> Modifier.border(0.5.dp, colors.sep, cellShape)
                    else -> Modifier
                }
            )
            .semantics {
                selected = day.isSelected
                contentDescription = "${day.dayName} ${day.dayNum}, ${day.done} de ${day.total} tomadas"
            }
            .then(
                if (onClick != null) {
                    Modifier.pressable(onClick = onClick, role = Role.Tab, haptic = HapticFeedbackType.SegmentTick)
                } else Modifier
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(day.dayName, style = Uls.type.caption, color = colors.ink3)
        Text(
            text = day.dayNum.toString(),
            style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
            color = when {
                day.isSelected -> colors.accent
                day.isToday -> colors.blue
                day.isFuture -> colors.ink3
                else -> colors.ink
            }
        )
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            when {
                allDone -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(colors.greenTint)
                            .border(1.5.dp, colors.green, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(R.drawable.ph_check_bold),
                            contentDescription = "Completo",
                            tint = colors.green,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                partial -> {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 2.5.dp.toPx()
                        drawCircle(color = colors.fill2, style = Stroke(width = stroke))
                        drawArc(
                            color = colors.orange,
                            startAngle = -90f,
                            sweepAngle = 360f * ratio.coerceIn(0f, 1f),
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        "${day.done}/${day.total}",
                        style = Uls.type.tab.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        color = colors.ink
                    )
                }
                else -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(1.5.dp, colors.fill2, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryDoseRow(
    dose : DoseOccurrence,
    onSelect : (IntakeStatus?) -> Unit,
) {
    val colors = Uls.colors
    val intake = dose.intake
    val sub = when {
        intake?.status == IntakeStatus.TOMADA -> "Às ${intake.registeredAt.toTimeHHmm()} · ${intake.registeredBy}"
        intake?.status == IntakeStatus.NAO_TOMADA -> "Não tomou"
        intake?.status == IntakeStatus.DUVIDA -> "Com dúvida"
        else -> dose.medication.strength
    }

    UlsCard(shape = SquircleShape(22.dp), contentPadding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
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
                    dose.medication.activeIngredient.ifBlank { dose.medication.name },
                    style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (sub.isNotBlank()) {
                    Text(sub, style = Uls.type.foot, color = colors.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            TriStateControl(current = intake?.status, onSelect = onSelect)
        }
    }
}

// Seletor de 3 estados (✕ / – / ✓) com pílula única deslizante (spring + háptica), 108 × 36 dp.
@Composable
private fun TriStateControl(
    current : IntakeStatus?,
    onSelect : (IntakeStatus?) -> Unit,
) {
    val colors = Uls.colors
    val reduceMotion = Uls.metrics.reduceMotion
    val activeIndex = when (current) {
        IntakeStatus.NAO_TOMADA -> 0
        null, IntakeStatus.DUVIDA -> 1
        IntakeStatus.TOMADA -> 2
    }
    val pillOffset = animateDpAsState(
        targetValue = 35.dp * activeIndex,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.80f, stiffness = 520f),
        label = "triSlide"
    )
    val pillColor by animateColorAsState(
        targetValue = when (current) {
            IntakeStatus.NAO_TOMADA -> colors.red
            IntakeStatus.TOMADA -> colors.green
            IntakeStatus.DUVIDA -> colors.orangeTint
            null -> colors.surface
        },
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.80f, stiffness = 520f),
        label = "triColor"
    )
    val shape = SquircleShape(14.dp)
    val segmentShape = SquircleShape(11.dp)

    Box(
        modifier = Modifier
            .size(width = 108.dp, height = 36.dp)
            .clip(shape)
            .background(colors.fill)
            .border(1.dp, colors.sep, shape)
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(pillOffset.value.roundToPx(), 0) }
                .size(width = 34.dp, height = 32.dp)
                .shadow(2.dp, segmentShape)
                .clip(segmentShape)
                .background(pillColor)
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TriSegmentHitbox(
                selected = current == IntakeStatus.NAO_TOMADA,
                activeTint = colors.onAccent,
                label = "Não tomei",
                haptic = HapticFeedbackType.SegmentTick,
                onClick = { onSelect(IntakeStatus.NAO_TOMADA) }
            ) { tint ->
                Icon(painterResource(R.drawable.ph_x_bold), contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            }
            TriSegmentHitbox(
                selected = current == null,
                activeTint = colors.ink,
                label = "Sem registo",
                haptic = HapticFeedbackType.SegmentTick,
                onClick = { onSelect(null) }
            ) { tint ->
                Text("–", style = Uls.type.headline, color = tint)
            }
            TriSegmentHitbox(
                selected = current == IntakeStatus.TOMADA,
                activeTint = colors.onAccent,
                label = "Tomei",
                haptic = HapticFeedbackType.Confirm,
                onClick = { onSelect(IntakeStatus.TOMADA) }
            ) { tint ->
                Icon(painterResource(R.drawable.ph_check_bold), contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun TriSegmentHitbox(
    selected : Boolean,
    activeTint : Color,
    label : String,
    haptic : HapticFeedbackType,
    onClick : () -> Unit,
    icon : @Composable (Color) -> Unit,
) {
    val colors = Uls.colors
    val tint = if (selected) activeTint else colors.ink3
    Box(
        modifier = Modifier
            .size(width = 34.dp, height = 32.dp)
            .clip(SquircleShape(11.dp))
            .pressable(onClick = onClick, role = Role.RadioButton, pressedScale = 0.92f, haptic = haptic)
            .semantics {
                this.selected = selected
                contentDescription = label
            },
        contentAlignment = Alignment.Center
    ) {
        icon(tint)
    }
}

@Composable
private fun PrnMedRow(medication : Medication, onClick : () -> Unit) {
    val colors = Uls.colors
    UlsCard(onClick = onClick, shape = SquircleShape(22.dp), contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(UlsShapes.small).background(colors.accentTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ph_pill_fill), contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "${medication.activeIngredient} ${medication.strength}".trim(),
                    style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink
                )
                Text(medication.dose, style = Uls.type.foot, color = colors.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(SquircleShape(12.dp))
                    .border(1.dp, colors.sep, SquircleShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ph_arrow_right_bold), contentDescription = "Abrir", tint = colors.ink, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun HistoryViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        HistoryContent(
            uiState = HistoryViewState(
                monthLabel = "Novembro 2025",
                selectedDateKey = PreviewFixtures.TODAY_KEY,
                selectedDateTitle = "Tomas de hoje",
                isSelectedToday = true,
                weekDays = listOf(
                    HistoryDayBadge("Seg", 17, "2025-11-17", 3, 3, isToday = false, isSelected = false, isFuture = false),
                    HistoryDayBadge("Ter", 18, "2025-11-18", 2, 3, isToday = false, isSelected = false, isFuture = false),
                    HistoryDayBadge("Qua", 19, "2025-11-19", 3, 3, isToday = false, isSelected = false, isFuture = false),
                    HistoryDayBadge("Qui", 20, "2025-11-20", 2, 3, isToday = true, isSelected = true, isFuture = false),
                    HistoryDayBadge("Sex", 21, "2025-11-21", 0, 3, isToday = false, isSelected = false, isFuture = true),
                    HistoryDayBadge("Sáb", 22, "2025-11-22", 0, 3, isToday = false, isSelected = false, isFuture = true),
                    HistoryDayBadge("Dom", 23, "2025-11-23", 0, 3, isToday = false, isSelected = false, isFuture = true),
                ),
                selectedDoses = PreviewFixtures.todayDoses,
                prnMedications = listOf(PreviewFixtures.medications[2]),
            ),
            monthGridProvider = { _, _ -> PreviewFixtures.sampleMonthGrid() },
        )
    }
}
