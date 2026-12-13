package ipca.healthcode.ulscare.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsBoxArtColors
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val BevelEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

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
    val reduceMotion = Uls.metrics.reduceMotion
    var appeared by remember { mutableStateOf(reduceMotion) }
    var settled by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            appeared = true
            kotlinx.coroutines.delay(950)
            settled = true
        }
    }
    val target = if (appeared) ratio.coerceIn(0.001f, 1f) else 0f
    val animRatio by animateFloatAsState(
        targetValue = target,
        animationSpec = when {
            reduceMotion -> tween(0)
            !settled -> tween(durationMillis = 900, easing = BevelEase)
            else -> spring(dampingRatio = 0.56f, stiffness = 240f)
        },
        label = "ring"
    )
    val wellColor = colors.ringWell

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
            // Prato exterior com rebordo e sombra de contacto
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .dropShadow(
                        CircleShape,
                        Shadow(
                            radius = if (colors.isDark) 14.dp else 2.dp,
                            spread = if (colors.isDark) (-8).dp else 0.dp,
                            color = Color.Black.copy(alpha = if (colors.isDark) 0.60f else 0.04f),
                            offset = DpOffset(0.dp, if (colors.isDark) 6.dp else 1.dp)
                        )
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(colors.ringPlateTop, colors.ringPlateBottom))
                    )
                    .border(
                        0.5.dp,
                        if (colors.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.10f),
                        CircleShape
                    )
            )
            // Sulco interior (inset 6.8 dp) com profundidade + aresta inferior iluminada
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.8.dp)
                    .clip(CircleShape)
                    .background(wellColor)
                    .innerShadow(
                        CircleShape,
                        Shadow(
                            radius = if (colors.isDark) 5.dp else 4.dp,
                            color = Color.Black.copy(alpha = if (colors.isDark) 0.60f else 0.11f),
                            offset = DpOffset(2.dp, 2.5.dp)
                        )
                    )
                    .innerShadow(
                        CircleShape,
                        Shadow(
                            radius = 2.dp,
                            color = Color.White.copy(alpha = if (colors.isDark) 0.04f else 0.75f),
                            offset = DpOffset((-1.5).dp, (-1.5).dp)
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
                    sweepAngle = 360f * animRatio.coerceIn(0f, 1.04f),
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
                            radius = 8.dp,
                            color = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.10f),
                            spread = (-3).dp,
                            offset = DpOffset(0.dp, 4.dp)
                        )
                    )
                    .clip(CircleShape)
                    .background(
                        if (colors.isDark) Brush.verticalGradient(listOf(colors.ringDiscTop, colors.ringDiscBottom))
                        else Brush.verticalGradient(listOf(colors.surface, colors.surface2))
                    )
                    .innerShadow(
                        CircleShape,
                        Shadow(
                            radius = 0.5.dp,
                            color = Color.White.copy(alpha = if (colors.isDark) 0.10f else 0.95f),
                            offset = DpOffset(0.dp, 1.dp)
                        )
                    )
                    .border(0.5.dp, colors.sep, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = valueText to unitText,
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            (slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(180))) togetherWith
                                (slideOutVertically(tween(160)) { -it / 2 } + fadeOut(tween(140)))
                        }
                    },
                    label = "ringVal"
                ) { (num, unit) ->
                    Text(
                        buildAnnotatedString {
                            append(num)
                            if (unit.isNotEmpty()) {
                                withStyle(SpanStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.ink3)) {
                                    append(unit)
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
            .dropShadow(boxShape, Shadow(radius = 10.dp, color = Color.Black.copy(alpha = 0.10f), offset = DpOffset(0.dp, 5.dp)))
            .clip(boxShape)
            .background(Brush.verticalGradient(listOf(UlsBoxArtColors.boxTop, UlsBoxArtColors.boxBottom)))
            .border(1.2.dp, UlsBoxArtColors.boxBorder, boxShape)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sx = size.width / 80f
            val sy = size.height / 92f
            // Faixa de cor no topo
            drawRect(color = bandColor, topLeft = Offset.Zero, size = Size(size.width, 22f * sy))
            // Ponto branco
            drawCircle(color = UlsBoxArtColors.dotHighlight, radius = 4f * sx, center = Offset(14f * sx, 11f * sy))
            // Linhas do rótulo
            drawRoundRect(
                color = UlsBoxArtColors.labelTitle,
                topLeft = Offset(10f * sx, 33f * sy),
                size = Size(58f * sx, 6f * sy),
                cornerRadius = CornerRadius(3f * sx, 3f * sy)
            )
            drawRoundRect(
                color = UlsBoxArtColors.labelSubtitle,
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
                    color = UlsBoxArtColors.barcode,
                    start = Offset(x, 57f * sy),
                    end = Offset(x, 67f * sy),
                    strokeWidth = 1.5f * sx
                )
            }
        }
        if (strength.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = width * 0.14f, bottom = height * 0.25f)
            ) {
                FixedTextSize {
                    Text(
                        text = strength,
                        style = Uls.type.tab.copy(fontSize = (width.value * 0.105f).sp, fontWeight = FontWeight.Bold),
                        color = bandColor,
                        maxLines = 1,
                    )
                }
            }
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

// Mostrador semicircular 0–30 dias («Quanto tenho em casa» 1:1 com stockDial do mockup).
@Composable
fun StockDial(
    days : Int,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    val dark = colors.isDark
    val reduceMotion = Uls.metrics.reduceMotion
    var appeared by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) appeared = true
    }
    val clamped = days.coerceIn(0, 30)
    // Progresso dos traços em sequência (i * 14 ms até ~1700 ms) + marcador
    val animProgress = animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = 1200, easing = BevelEase),
        label = "stockDialSweep"
    )
    val numReveal = animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = 900, delayMillis = 120, easing = BevelEase),
        label = "stockDialNumber"
    )
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val displayFont = Uls.type.display.fontFamily
    val layerPaint = remember { Paint() }
    val dstInPaint = remember { Paint().apply { blendMode = BlendMode.DstIn } }
    val stars = remember {
        var s = 3L
        fun nextRand() : Float {
            s = (s * 48271L) % 2147483647L
            return s / 2147483647f
        }
        List(34) {
            Triple(nextRand(), nextRand(), Triple(0.6f + nextRand() * 1.3f, 0.25f + nextRand() * 0.50f, Unit))
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(402f / 290f)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        val animDays = clamped * animProgress.value
        val reveal = numReveal.value
        val w = size.width
        val scale = w / 402f
        val cx = w / 2f
        val cy = 52f * scale
        val radius = 206f * scale

        fun angRad(v : Float) = (150.0 - v * 4.0) * PI / 180.0
        fun pt(v : Float, r : Float) : Offset {
            val rad = angRad(v)
            return Offset(cx + cos(rad).toFloat() * r, cy + sin(rad).toFloat() * r)
        }

        // Céu estrelado discreto do modo escuro
        if (dark) {
            stars.forEach { (rx, ry, extra) ->
                val (starR, starAlpha, _) = extra
                drawCircle(
                    color = Color.White.copy(alpha = starAlpha * 0.55f),
                    radius = starR * scale,
                    center = Offset(rx * w, ry * 280f * scale)
                )
            }
        }

        // Disco radial 3D (sangra nas laterais porque R = 206 em largura 402)
        val discCenter = Offset(cx, cy - radius + 2f * radius * 0.20f)
        drawCircle(
            brush = Brush.radialGradient(
                0f to colors.dialTop,
                0.72f to colors.dialMid,
                1f to colors.dialBottom,
                center = discCenter,
                radius = radius * 1.6f
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Banda periférica (.sdBand)
        drawCircle(
            brush = Brush.radialGradient(
                0.86f to Color.Transparent,
                1f to colors.dialBand.copy(alpha = 0.90f),
                center = Offset(cx, cy),
                radius = radius
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Aresta de luz exterior (.sd-rim)
        drawCircle(
            color = if (dark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.95f),
            radius = radius - 0.5f * scale,
            center = Offset(cx, cy),
            style = Stroke(width = 1f * scale)
        )

        // Traços i ∈ [-10, 130] com fade nas extremidades e aviso laranja nos primeiros 7 dias
        for (i in -10..130) {
            val v = i / 4f
            val major = i == 0 || i == 28 || i == 120
            val rIn = radius - (if (major) 22f else 16f) * scale
            val rOut = radius - 5f * scale
            val fade = when {
                v < 0f -> (1f + v / 2.5f).coerceIn(0f, 1f)
                v > 30f -> (1f - (v - 30f) / 2.5f).coerceIn(0f, 1f)
                else -> 1f
            }
            if (fade <= 0f) continue
            val lit = v >= 0f && v <= animDays
            val warn = v >= 0f && v <= 7f
            val strokeColor = when {
                lit && warn -> colors.dialTickWarn
                lit -> colors.dialTickLit
                warn -> colors.dialTickWarnMuted
                major -> colors.dialTickMajor
                else -> colors.dialTickMinor
            }.copy(alpha = fade)
            drawLine(
                color = strokeColor,
                start = pt(v, rIn),
                end = pt(v, rOut),
                strokeWidth = (if (major) 2.2f else 1.5f) * scale,
                cap = StrokeCap.Round
            )
        }

        // Etiquetas rodadas ao longo da escala: 0, 7, 30 dias
        val labelFontSize = with(density) { (13f * scale).toSp() }
        val labelStyle = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = labelFontSize,
            letterSpacing = with(density) { (-0.08f * scale).toSp() },
            color = colors.ink2,
        )
        listOf(0f to "0", 7f to "7", 30f to "30 dias").forEach { (v, txt) ->
            val p = pt(v, radius - 40f * scale)
            val rot = (150f - v * 4f) - 90f
            val measured = textMeasurer.measure(txt, style = labelStyle)
            withTransform({
                rotate(degrees = rot, pivot = p)
            }) {
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = p.x - measured.size.width / 2f,
                        y = p.y - measured.firstBaseline
                    )
                )
            }
        }

        // Número central em padrão dot-matrix (camada de pontos + máscara DstIn do texto)
        val numStr = days.toString()
        val numFontSize = with(density) { (156f * scale).toSp() }
        val numStyle = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = numFontSize,
            letterSpacing = with(density) { (-3f * scale).toSp() },
            color = Color.White,
        )
        val numLayout = textMeasurer.measure(numStr, style = numStyle)
        val baselineY = 196f * scale
        val numLeft = cx - numLayout.size.width / 2f
        val numTop = baselineY - numLayout.firstBaseline
        val numCenter = Offset(cx, numTop + numLayout.size.height / 2f)
        val numScale = 0.90f + 0.10f * reveal
        val dotColor = colors.dialTickLit
        val pitch = 6.2f * scale
        val dotRadius = 2.25f * scale
        val glyphBounds = Rect(
            left = numLeft - pitch,
            top = numTop - pitch,
            right = numLeft + numLayout.size.width + pitch,
            bottom = numTop + numLayout.size.height + pitch,
        )

        withTransform({
            scale(scaleX = numScale, scaleY = numScale, pivot = numCenter)
        }) {
            drawContext.canvas.saveLayer(glyphBounds, layerPaint)
            val startCol = ((numLeft - pitch) / pitch).toInt()
            val endCol = ((numLeft + numLayout.size.width + pitch) / pitch).toInt()
            val startRow = ((numTop - pitch) / pitch).toInt()
            val endRow = ((numTop + numLayout.size.height + pitch) / pitch).toInt()
            for (row in startRow..endRow) {
                val dotY = row * pitch + pitch / 2f
                for (col in startCol..endCol) {
                    val dotX = col * pitch + pitch / 2f
                    drawCircle(
                        color = dotColor.copy(alpha = reveal),
                        radius = dotRadius,
                        center = Offset(dotX, dotY),
                    )
                }
            }
            drawContext.canvas.saveLayer(glyphBounds, dstInPaint)
            drawText(
                textLayoutResult = numLayout,
                color = Color.White,
                topLeft = Offset(numLeft, numTop)
            )
            drawContext.canvas.restore()
            drawContext.canvas.restore()
        }

        // Marcador circular branco/escuro com aro laranja e sombra projetada
        val markPos = pt(animDays.coerceIn(0f, 30f), radius - 13f * scale)
        val markR = 7f * scale
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color.Black.copy(alpha = 0.28f),
                1f to Color.Transparent,
                center = markPos + Offset(0f, 2.2f * scale),
                radius = markR + 4.5f * scale
            ),
            radius = markR + 4.5f * scale,
            center = markPos + Offset(0f, 2.2f * scale)
        )
        drawCircle(
            color = colors.dialMarkerFill,
            radius = markR,
            center = markPos
        )
        drawCircle(
            color = colors.dialMarkerRing,
            radius = markR,
            center = markPos,
            style = Stroke(width = 3.5f * scale)
        )

        // Máscara suave dos 24% do topo (.stock-dial mask-image)
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                0.24f to Color.Black,
                1f to Color.Black,
            ),
            blendMode = BlendMode.DstIn
        )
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

@Preview(name = "Anéis e Mostrador", showBackground = true, widthDp = 402)
@Composable
fun HealthVisualsPreview() {
    ULSCareTheme {
        val colors = Uls.colors
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bg)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AdherenceRing(
                    ratio = 2f / 3f,
                    valueText = "2",
                    unitText = "/3",
                    caption = "Tomas hoje",
                    startColor = colors.ringGreenStart,
                    endColor = colors.ringGreenEnd,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                AdherenceRing(
                    ratio = 0.91f,
                    valueText = "91",
                    unitText = "%",
                    caption = "Esta semana",
                    startColor = colors.ringTealStart,
                    endColor = colors.ringTealEnd,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                AdherenceRing(
                    ratio = 6f / 30f,
                    valueText = "6",
                    unitText = "d",
                    caption = "Em casa",
                    startColor = colors.ringAmberStart,
                    endColor = colors.ringAmberEnd,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
            StockDial(days = 6)
        }
    }
}
