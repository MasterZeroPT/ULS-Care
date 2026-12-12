package ipca.healthcode.ulscare.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val BevelEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

// Valores cromáticos dos componentes gráficos do mockup (sulco bevel e svgMedBox).
private object BevelRingPalette {
    val lightWell = Color(0xFFE2E3E3)
    val darkDiscTop = Color(0xFF3A3C44)
    val darkDiscBottom = Color(0xFF2F3137)
}

private object MedBoxPalette {
    val boxTop = Color(0xFFFFFFFF)
    val boxBottom = Color(0xFFF1F5F3)
    val boxBorder = Color(0xFFD0DDD6)
    val dotHighlight = Color(0xD9FFFFFF)
    val labelTitle = Color(0xFFD3DFD8)
    val labelSubtitle = Color(0xFFE2EBE6)
    val barcode = Color(0xFF899F95)
}

// Anel bevel 106 dp do mockup (prato exterior, sulco fundo, arco gradiente, disco elevado).
@Composable
fun AdherenceRing(
    ratio : Float,
    valueText : String,
    unitText : String,
    caption : String,
    startColor : Color,
    endColor : Color,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val target = if (appeared) ratio.coerceIn(0.001f, 1f) else 0f
    val animRatio by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 900, easing = BevelEase),
        label = "ring"
    )
    val wellColor = if (colors.isDark) colors.well else BevelRingPalette.lightWell

    Column(
        modifier = modifier
            .clip(UlsShapes.row)
            .pressable(onClick = onClick, pressedScale = 0.95f)
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$caption: $valueText$unitText"
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(106.dp), contentAlignment = Alignment.Center) {
            // Prato exterior
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        if (colors.isDark) Brush.verticalGradient(listOf(colors.surface2, colors.surface))
                        else Brush.verticalGradient(listOf(colors.surface, colors.surface))
                    )
                    .border(0.5.dp, colors.sep, CircleShape)
            )
            // Sulco interior (inset 6.8 dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.8.dp)
                    .clip(CircleShape)
                    .background(wellColor)
                    .innerShadow(
                        CircleShape,
                        Shadow(
                            radius = 3.dp,
                            color = Color.Black.copy(alpha = if (colors.isDark) 0.60f else 0.10f),
                            offset = DpOffset(1.5.dp, 2.dp)
                        )
                    )
            )
            // Arco com gradiente (94 dp, traço 10 dp)
            Canvas(modifier = Modifier.size(94.dp)) {
                val strokePx = 10.dp.toPx()
                val pad = strokePx / 2f + 1.dp.toPx()
                val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                drawArc(
                    brush = Brush.linearGradient(listOf(endColor, startColor)),
                    startAngle = -90f,
                    sweepAngle = 360f * animRatio,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
            // Disco central elevado (inset 16.5 dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.5.dp)
                    .dropShadow(
                        CircleShape,
                        Shadow(
                            radius = 10.dp,
                            color = Color.Black.copy(alpha = if (colors.isDark) 0.70f else 0.16f),
                            spread = (-3).dp,
                            offset = DpOffset(0.dp, 4.dp)
                        )
                    )
                    .clip(CircleShape)
                    .background(
                        if (colors.isDark) Brush.verticalGradient(listOf(BevelRingPalette.darkDiscTop, BevelRingPalette.darkDiscBottom))
                        else Brush.verticalGradient(listOf(colors.surface, colors.surface2))
                    )
                    .border(0.5.dp, colors.sep, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    buildAnnotatedString {
                        append(valueText)
                        if (unitText.isNotEmpty()) {
                            withStyle(SpanStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.ink3)) {
                                append(unitText)
                            }
                        }
                    },
                    style = Uls.type.title.copy(fontSize = 23.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            caption,
            style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
            color = colors.ink2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Ilustração da caixa de medicamento (copiada de svgMedBox do mockup: 76 × 86 dp).
@Composable
fun MedBoxArt(
    bandColor : Color,
    strength : String,
    modifier : Modifier = Modifier,
    width : Dp = 76.dp,
    height : Dp = 86.dp,
) {
    val boxShape = SquircleShape(8.dp)
    val bandTint = bandColor.copy(alpha = 0.15f)
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .dropShadow(boxShape, Shadow(radius = 8.dp, color = Color.Black.copy(alpha = 0.10f), offset = DpOffset(0.dp, 4.dp)))
            .clip(boxShape)
            .background(Brush.verticalGradient(listOf(MedBoxPalette.boxTop, MedBoxPalette.boxBottom)))
            .border(1.2.dp, MedBoxPalette.boxBorder, boxShape)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sx = size.width / 80f
            val sy = size.height / 92f
            // Faixa de cor no topo
            drawRect(color = bandColor, topLeft = Offset.Zero, size = Size(size.width, 22f * sy))
            // Ponto branco
            drawCircle(color = MedBoxPalette.dotHighlight, radius = 4f * sx, center = Offset(14f * sx, 11f * sy))
            // Linhas do rótulo
            drawRoundRect(
                color = MedBoxPalette.labelTitle,
                topLeft = Offset(10f * sx, 33f * sy),
                size = Size(58f * sx, 6f * sy),
                cornerRadius = CornerRadius(3f * sx, 3f * sy)
            )
            drawRoundRect(
                color = MedBoxPalette.labelSubtitle,
                topLeft = Offset(10f * sx, 43f * sy),
                size = Size(42f * sx, 5f * sy),
                cornerRadius = CornerRadius(2.5f * sx, 2.5f * sy)
            )
            // Pílula de dosagem
            drawRoundRect(
                color = bandTint,
                topLeft = Offset(10f * sx, 55f * sy),
                size = Size(34f * sx, 14f * sy),
                cornerRadius = CornerRadius(4f * sx, 4f * sy)
            )
            // Código de barras no canto inferior direito
            val barOffsets = listOf(0f, 3f, 6f, 10f, 14f)
            barOffsets.forEach { bx ->
                val x = (50f + bx) * sx
                drawLine(
                    color = MedBoxPalette.barcode,
                    start = Offset(x, 57f * sy),
                    end = Offset(x, 67f * sy),
                    strokeWidth = 1.5f * sx
                )
            }
        }
        if (strength.isNotBlank()) {
            Text(
                text = strength,
                style = Uls.type.tab.copy(fontSize = (width.value * 0.105f).sp, fontWeight = FontWeight.Bold),
                color = bandColor,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = width * 0.14f, bottom = height * 0.25f)
            )
        }
    }
}

// Barra de 10 segmentos (horizontal nos cartões de casa, vertical nas Caixas).
@Composable
fun SegmentedBar(
    days : Int?,
    modifier : Modifier = Modifier,
    vertical : Boolean = false,
) {
    val colors = Uls.colors
    val activeSegments = if (days == null) 0 else (days / 3.0).roundToInt().coerceIn(1, 10)
    val activeColor = if (days != null && days < 10) colors.orange else colors.green
    val inactiveColor = colors.fill2

    if (vertical) {
        Column(
            modifier = modifier.width(8.dp).height(58.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (index in 9 downTo 0) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(SquircleShape(2.dp))
                        .background(if (index < activeSegments) activeColor else inactiveColor)
                )
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (index in 0 until 10) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(SquircleShape(4.dp))
                        .background(if (index < activeSegments) activeColor else inactiveColor)
                )
            }
        }
    }
}

// Mostrador semicircular 0–30 dias («Quanto tenho em casa» à Bevel).
@Composable
fun StockDial(
    days : Int,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val clamped = days.coerceIn(0, 30)
    val animDays by animateFloatAsState(
        targetValue = if (appeared) clamped.toFloat() else 0f,
        animationSpec = tween(durationMillis = 900, easing = BevelEase),
        label = "stockDial"
    )

    Box(
        modifier = modifier.fillMaxWidth().height(236.dp).clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val cx = w / 2f
            val cy = 26.dp.toPx()
            val radius = min(w * 0.49f, 198.dp.toPx())

            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (colors.isDark) listOf(colors.surface2, colors.well, colors.bg)
                    else listOf(colors.surface, colors.surface2, colors.bg),
                    center = Offset(cx, cy + radius * 0.25f),
                    radius = radius * 1.05f
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = colors.sep,
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )

            // Traços de 0 a 30 dias (arco de 150° a 30°)
            for (i in 0..120) {
                val v = i / 4f
                val major = i == 0 || i == 28 || i == 120
                val angRad = (150.0 - v * 4.0) * PI / 180.0
                val rIn = radius - (if (major) 22.dp.toPx() else 16.dp.toPx())
                val rOut = radius - 5.dp.toPx()
                val p1 = Offset(cx + cos(angRad).toFloat() * rIn, cy + sin(angRad).toFloat() * rIn)
                val p2 = Offset(cx + cos(angRad).toFloat() * rOut, cy + sin(angRad).toFloat() * rOut)
                val lit = v <= animDays
                val warn = v <= 7f
                val strokeColor = when {
                    lit && warn -> colors.orange
                    lit -> colors.ink
                    warn -> colors.orange.copy(alpha = 0.35f)
                    major -> colors.ink3
                    else -> colors.sep
                }
                drawLine(
                    color = strokeColor,
                    start = p1,
                    end = p2,
                    strokeWidth = (if (major) 2.2.dp else 1.4.dp).toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Marcador circular na posição atual
            val markAngle = (150.0 - animDays * 4.0) * PI / 180.0
            val markR = radius - 13.dp.toPx()
            val markCenter = Offset(cx + cos(markAngle).toFloat() * markR, cy + sin(markAngle).toFloat() * markR)
            drawCircle(color = colors.surface, radius = 7.dp.toPx(), center = markCenter)
            drawCircle(
                color = if (clamped <= 7) colors.orange else colors.green,
                radius = 7.dp.toPx(),
                center = markCenter,
                style = Stroke(width = 3.5.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = days.toString(),
                style = Uls.type.display.copy(fontSize = 72.sp, lineHeight = 76.sp, fontWeight = FontWeight.Bold),
                color = colors.ink,
            )
        }
    }
}

@Composable
fun SectionHeaderWithLink(
    title : String,
    modifier : Modifier = Modifier,
    linkLabel : String? = null,
    onLinkClick : (() -> Unit)? = null,
) {
    val colors = Uls.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            style = Uls.type.headline.copy(fontWeight = FontWeight.SemiBold),
            color = colors.ink
        )
        if (linkLabel != null && onLinkClick != null) {
            Text(
                text = linkLabel,
                style = Uls.type.sub.copy(fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline),
                color = colors.ink2,
                modifier = Modifier
                    .clip(UlsShapes.small)
                    .pressable(onClick = onLinkClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun BadgePill(
    text : String,
    color : Color,
    background : Color,
    modifier : Modifier = Modifier,
    @DrawableRes icon : Int? = null,
) {
    Row(
        modifier = modifier
            .clip(Capsule)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        }
        Text(
            text = text,
            style = Uls.type.caption.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
            color = color,
            maxLines = 1
        )
    }
}

@Composable
fun CheckRow(
    title : String,
    checked : Boolean,
    onCheckedChange : (Boolean) -> Unit,
    modifier : Modifier = Modifier,
    subtitle : String? = null,
) {
    val colors = Uls.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(if (checked) colors.accent else Color.Transparent)
                .border(
                    width = 1.8.dp,
                    color = if (checked) colors.accent else colors.ink3,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    painterResource(R.drawable.ph_check_bold),
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold),
                color = if (checked) colors.ink2 else colors.ink
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = Uls.type.sub, color = colors.ink2)
            }
        }
    }
}

data class TrafficLightItem(
    val title : String,
    val body : String,
    val level : Level,
) {
    enum class Level { GREEN, AMBER, RED }
}

@Composable
fun TrafficLightCard(
    items : List<TrafficLightItem>,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    GroupedList(modifier = modifier) {
        items.forEachIndexed { index, item ->
            if (index > 0) RowDivider()
            val dotColor = when (item.level) {
                TrafficLightItem.Level.GREEN -> colors.green
                TrafficLightItem.Level.AMBER -> colors.orange
                TrafficLightItem.Level.RED -> colors.red
            }
            val titleColor = if (item.level == TrafficLightItem.Level.RED) colors.red else colors.ink
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Column(Modifier.weight(1f)) {
                    Text(item.title, style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold), color = titleColor)
                    Spacer(Modifier.height(2.dp))
                    Text(item.body, style = Uls.type.sub, color = colors.ink2)
                }
            }
        }
    }
}
