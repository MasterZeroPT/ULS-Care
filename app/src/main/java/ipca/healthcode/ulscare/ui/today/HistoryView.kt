package ipca.healthcode.ulscare.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.LOCALE_PT
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.MonthCalendarSheet
import ipca.healthcode.ulscare.ui.components.SectionHeaderWithLink
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun HistoryView(
    onBack : () -> Unit,
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit,
    onGuide : (String) -> Unit,
) {
    val viewModel : HistoryViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val colors = Uls.colors
    var monthOpen by rememberSaveable { mutableStateOf(false) }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) viewModel.refreshNow()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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
                    WeekJournalCell(day = day, modifier = Modifier.weight(1f))
                }
            }
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.sep))

            SectionHeaderWithLink(title = "Tomas de hoje")
            Text(
                "Toque no visto quando tomar. Fica guardado neste telemóvel, com quem registou.",
                style = Uls.type.foot,
                color = colors.ink3
            )
            Spacer(Modifier.height(10.dp))

            if (uiState.todayDoses.isEmpty()) {
                EmptyState(
                    icon = R.drawable.ph_pill_fill,
                    title = "Sem tomas agendadas",
                    text = "Adicione uma caixa com horários regulares para registar as tomas do dia."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.todayDoses.forEach { dose ->
                        HistoryDoseRow(
                            dose = dose,
                            onSelect = { status -> viewModel.setDoseState(dose, status) }
                        )
                    }
                }
            }

            if (uiState.prnMedications.isNotEmpty()) {
                SectionHeaderWithLink(title = "Se precisar")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.prnMedications.forEach { med ->
                        PrnMedRow(
                            medication = med,
                            onClick = { onGuide("metformina") }
                        )
                    }
                }
            }

            uiState.todayDoses.firstOrNull()?.let { target ->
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
            summariesProvider = { year, month -> viewModel.monthGrid(year, month) },
            onDismiss = { monthOpen = false }
        )
    }
}

@Composable
private fun WeekJournalCell(day : HistoryDayBadge, modifier : Modifier = Modifier) {
    val colors = Uls.colors
    val ratio = if (day.total > 0) day.done.toFloat() / day.total else 0f
    val allDone = !day.isFuture && day.total > 0 && day.done >= day.total
    val partial = !day.isFuture && day.done > 0 && day.done < day.total

    Column(
        modifier = modifier
            .clip(SquircleShape(18.dp))
            .background(if (day.isToday) colors.surface else Color.Transparent)
            .then(if (day.isToday) Modifier.border(0.5.dp, colors.sep, SquircleShape(18.dp)) else Modifier)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(day.dayName, style = Uls.type.caption, color = colors.ink3)
        Text(
            text = day.dayNum.toString(),
            style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
            color = when {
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
        intake?.status == IntakeStatus.TOMADA -> {
            val t = SimpleDateFormat("HH:mm", LOCALE_PT).format(Date(intake.registeredAt))
            "Às $t · ${intake.registeredBy}"
        }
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

// Seletor de 3 estados (✕ / – / ✓) com transição animada, 108 × 36 dp.
@Composable
private fun TriStateControl(
    current : IntakeStatus?,
    onSelect : (IntakeStatus?) -> Unit,
) {
    val colors = Uls.colors
    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(SquircleShape(14.dp))
            .background(colors.fill)
            .border(1.dp, colors.sep, SquircleShape(14.dp))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TriSegment(
            selected = current == IntakeStatus.NAO_TOMADA,
            activeBg = colors.red,
            activeTint = colors.onAccent,
            label = "Não tomei",
            onClick = { onSelect(IntakeStatus.NAO_TOMADA) }
        ) { tint ->
            Icon(painterResource(R.drawable.ph_x_bold), contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        }
        TriSegment(
            selected = current == null,
            activeBg = colors.surface,
            activeTint = colors.ink,
            label = "Sem registo",
            onClick = { onSelect(null) }
        ) { tint ->
            Text("–", style = Uls.type.headline, color = tint)
        }
        TriSegment(
            selected = current == IntakeStatus.TOMADA,
            activeBg = colors.green,
            activeTint = colors.onAccent,
            label = "Tomei",
            onClick = { onSelect(IntakeStatus.TOMADA) }
        ) { tint ->
            Icon(painterResource(R.drawable.ph_check_bold), contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun TriSegment(
    selected : Boolean,
    activeBg : Color,
    activeTint : Color,
    label : String,
    onClick : () -> Unit,
    icon : @Composable (Color) -> Unit,
) {
    val colors = Uls.colors
    val bg by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "triBg"
    )
    val tint = if (selected) activeTint else colors.ink3
    Box(
        modifier = Modifier
            .size(width = 34.dp, height = 32.dp)
            .then(if (selected) Modifier.shadow(2.dp, SquircleShape(11.dp)) else Modifier)
            .clip(SquircleShape(11.dp))
            .background(bg)
            .pressable(onClick = onClick, role = Role.RadioButton, pressedScale = 0.92f)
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
