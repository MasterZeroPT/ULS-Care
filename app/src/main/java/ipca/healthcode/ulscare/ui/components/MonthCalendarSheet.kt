package ipca.healthcode.ulscare.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ipca.healthcode.ulscare.LOCALE_PT
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsPreview
import ipca.healthcode.ulscare.ui.theme.TopSquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import java.text.SimpleDateFormat
import java.util.Calendar

data class MonthDaySummary(
    val dayOfMonth : Int,
    val ratio : Float?,
    val isToday : Boolean,
    val isFuture : Boolean,
    val dateKey : String = "",
    val isSelected : Boolean = false,
)

// Folha do calendário mensal aberta ao tocar na data no topo ou no botão «Mês» do Registo.
@Composable
fun MonthCalendarSheet(
    visible : Boolean,
    monthOffset : Int,
    onMonthOffsetChange : (Int) -> Unit,
    summariesProvider : (year : Int, month : Int) -> Pair<Int, List<MonthDaySummary>>,
    onDismiss : () -> Unit,
    onSelectDate : ((String) -> Unit)? = null,
    onSelectToday : (() -> Unit)? = null,
) {
    val colors = Uls.colors
    var chipIndex by remember { mutableIntStateOf(0) }
    val ease = remember { CubicBezierEasing(0.32f, 0.72f, 0f, 1f) }

    AnimatedVisibility(visible = visible, enter = fadeIn(tween(200)), exit = fadeOut(tween(180))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(360, easing = ease)) { it } + fadeIn(tween(220)),
        exit = slideOutVertically(tween(280, easing = ease)) { it } + fadeOut(tween(180)),
    ) {
        val cal = remember(monthOffset) {
            Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, monthOffset)
            }
        }
        val monthTitle = remember(monthOffset) {
            SimpleDateFormat("MMMM yyyy", LOCALE_PT).format(cal.time).replaceFirstChar { it.uppercase() }
        }
        val (leadingBlanks, days) = summariesProvider(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 48.dp)
                    .clip(TopSquircleShape(30.dp))
                    .background(colors.surface)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(monthTitle, style = Uls.type.title.copy(fontSize = 19.sp), color = colors.ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassIconButton(
                            icon = R.drawable.ph_caret_left_bold,
                            contentDescription = "Mês anterior",
                            onClick = { onMonthOffsetChange(monthOffset - 1) },
                            size = 36.dp,
                            iconSize = 16.dp
                        )
                        GlassIconButton(
                            icon = R.drawable.ph_caret_right_bold,
                            contentDescription = "Mês seguinte",
                            onClick = { if (monthOffset < 0) onMonthOffsetChange(monthOffset + 1) },
                            size = 36.dp,
                            iconSize = 16.dp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tomas", "Dúvidas").forEachIndexed { i, label ->
                        val on = chipIndex == i
                        Box(
                            modifier = Modifier
                                .height(31.dp)
                                .clip(Capsule)
                                .background(if (on) colors.ink else colors.fill)
                                .pressable(onClick = { chipIndex = i })
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold),
                                color = if (on) colors.surface else colors.ink2
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth()) {
                    listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom").forEach { d ->
                        Text(
                            d,
                            style = Uls.type.foot,
                            color = colors.ink3,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                val cells : List<MonthDaySummary?> = List(leadingBlanks) { null } + days
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cells.chunked(7).forEach { week ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (slot in 0 until 7) {
                                val cell = week.getOrNull(slot)
                                if (cell == null) {
                                    Spacer(Modifier.weight(1f).height(62.dp))
                                } else {
                                    DayCell(
                                        day = cell,
                                        onClick = if (onSelectDate != null && !cell.isFuture && cell.dateKey.isNotEmpty()) {
                                            { onSelectDate(cell.dateKey) }
                                        } else null,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassPill(
                        text = "Hoje",
                        onClick = {
                            onMonthOffsetChange(0)
                            onSelectToday?.invoke()
                            onDismiss()
                        }
                    )
                    GlassIconButton(
                        icon = R.drawable.ph_x_bold,
                        contentDescription = "Fechar calendário",
                        onClick = onDismiss,
                        size = 44.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day : MonthDaySummary,
    onClick : (() -> Unit)?,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    val ratio = day.ratio
    val ringColor = when {
        ratio == null -> colors.fill
        ratio >= 0.99f -> colors.green
        else -> colors.orange
    }
    Column(
        modifier = modifier
            .height(64.dp)
            .clip(Capsule)
            .background(if (day.isSelected || day.isToday) colors.fill2 else colors.surface)
            .border(
                width = if (day.isSelected) 1.5.dp else 0.8.dp,
                color = if (day.isSelected) colors.accent else colors.sep,
                shape = Capsule
            )
            .then(
                if (onClick != null) {
                    Modifier.pressable(onClick = onClick, haptic = androidx.compose.ui.hapticfeedback.HapticFeedbackType.SegmentTick)
                } else Modifier
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Canvas(Modifier.size(24.dp)) {
            val stroke = 3.dp.toPx()
            drawCircle(color = colors.fill, style = Stroke(width = stroke))
            if (ratio != null && ratio > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = day.dayOfMonth.toString(),
            style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold),
            color = when {
                day.isSelected -> colors.accent
                day.isToday -> colors.blue
                day.isFuture -> colors.ink3
                else -> colors.ink
            }
        )
    }
}

@UlsPreview
@Composable
fun MonthCalendarSheetPreview() {
    ULSCareTheme {
        MonthCalendarSheet(
            visible = true,
            monthOffset = 0,
            onMonthOffsetChange = {},
            summariesProvider = { _, _ -> PreviewFixtures.sampleMonthGrid() },
            onDismiss = {},
        )
    }
}
