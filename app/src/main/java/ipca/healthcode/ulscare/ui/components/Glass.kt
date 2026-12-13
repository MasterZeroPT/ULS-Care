package ipca.healthcode.ulscare.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import ipca.healthcode.ulscare.ui.theme.Uls
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// «Vidro» do mockup (classe .lg-on do uls.css), otimizado para 120Hz:
//  - 1 única dropShadow calibrada por peça (em vez de 2+ passes);
//  - hazeGlass apenas quando as transparências estão ativas E fora de transições push/pop (LocalGlassLiveBlur);
//  - drawWithCache guarda outline, gradientes e aresta de luz 1dp em cache sem alocações por frame
//    e sem passes extra de innerShadow.
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
val LocalGlassLiveBlur = staticCompositionLocalOf { true }
val LocalGlassHighLegibility = staticCompositionLocalOf { false }

// claro: rgba(250,250,252,.58) sobre linear-gradient(160deg, …)
private val lightStops = arrayOf(
    0f to Color(0xFFFFFFFF),
    0.28f to Color(205, 205, 210).copy(alpha = 0.95f),
    0.60f to Color(196, 196, 202).copy(alpha = 0.90f),
    1f to Color(230, 230, 234),
)
private val lightVeil = Color(250, 250, 252).copy(alpha = 0.58f)

// escuro: rgba(60,62,70,.42) sobre linear-gradient(135deg, brancos translúcidos)
private val darkStops = arrayOf(
    0f to Color.White.copy(alpha = 0.55f),
    0.22f to Color.White.copy(alpha = 0.16f),
    0.45f to Color.White.copy(alpha = 0.03f),
    0.58f to Color.White.copy(alpha = 0.03f),
    0.82f to Color.White.copy(alpha = 0.14f),
    1f to Color.White.copy(alpha = 0.38f),
)
private val darkVeil = Color(60, 62, 70).copy(alpha = 0.42f)

private val lightGlassShadowColor = Color(20, 22, 30).copy(alpha = 0.09f)
private val darkGlassShadowColor = Color.Black.copy(alpha = 0.38f)

private val lightRimColors = listOf(
    Color.White.copy(alpha = 0.92f),
    Color.White.copy(alpha = 0.35f),
    Color(0xFF101413).copy(alpha = 0.06f),
)
private val darkRimColors = listOf(
    Color.White.copy(alpha = 0.32f),
    Color.White.copy(alpha = 0.06f),
    Color.White.copy(alpha = 0.14f),
)

// corner = null: cápsula ou círculo (metade da altura).
@Composable
fun Modifier.glass(
    shape : Shape,
    strong : Boolean = false,
    corner : Dp? = null,
) : Modifier {
    val colors = Uls.colors
    val dark = colors.isDark
    val hazeState = LocalHazeState.current
    val glassEnabled = Uls.metrics.glassBlur
    val highLegibility = LocalGlassHighLegibility.current
    // No Preview do Android Studio evita o shader AGSL do Haze (Layoutlib), mantendo o aspeto de vidro.
    val liveBlur = glassEnabled && hazeState != null && LocalGlassLiveBlur.current && !LocalInspectionMode.current

    // 1 única sombra projetada leve por peça (reduz passes GPU por frame)
    var m = this.dropShadow(
        shape,
        if (dark) {
            Shadow(radius = 20.dp, color = darkGlassShadowColor, spread = (-6).dp, offset = DpOffset(0.dp, 8.dp))
        } else {
            Shadow(radius = 16.dp, color = lightGlassShadowColor, spread = (-6).dp, offset = DpOffset(0.dp, 6.dp))
        }
    )

    if (liveBlur) {
        // o Haze só desfoca e refrata: a cor e as arestas são desenhadas em cache a seguir
        val style = remember(corner, dark, strong) {
            GlassStyle {
                shape(if (corner == null) ContinuousRoundedCornerShape(50) else ContinuousRoundedCornerShape(corner))
                tint(Color.Transparent)
                if (dark) {
                    specularIntensity(0.42f)
                    ambientResponse(0.10f)
                    contrast(-0.31f)
                    whitePoint(-0.23f)
                    chromaMultiplier(1.25f)
                } else {
                    specularIntensity(0.28f)
                    contrast(0f)
                    whitePoint(0f)
                }
                edgeShadow(Color.Transparent)
                edgeOutline(Color.Transparent, 0.dp)
                rimHighlight(0f, 0.dp, 0f)
            }
        }
        m = m.hazeGlass(input = HazeInput.Sources(hazeState), style = style)
    }

    // Com «Reduzir transparências» ligado (glassEnabled = false), a superfície fica opaca.
    // Durante transições de ecrã (glassEnabled = true, liveBlur = false), compensa a ausência
    // temporária do blur Haze aumentando a opacidade do véu para não "piscar" transparente.
    val lightStopScale = when {
        !glassEnabled -> 0f
        liveBlur && highLegibility -> if (strong) 0.72f else 0.62f
        liveBlur -> if (strong) 0.54f else 0.38f
        else -> if (strong) 0.88f else 0.82f
    }
    val lightVeilColor = when {
        !glassEnabled -> colors.surface
        liveBlur && highLegibility -> lightVeil.copy(alpha = if (strong) 0.68f else 0.58f)
        liveBlur -> lightVeil.copy(alpha = if (strong) 0.44f else 0.30f)
        else -> lightVeil.copy(alpha = if (strong) 0.84f else 0.78f)
    }
    val darkVeilColor = when {
        !glassEnabled -> colors.surface
        liveBlur && highLegibility -> darkVeil.copy(alpha = if (strong) 0.74f else 0.66f)
        liveBlur -> if (strong) darkVeil.copy(alpha = 0.56f) else darkVeil
        else -> darkVeil.copy(alpha = if (strong) 0.88f else 0.82f)
    }
    return m.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val rimStroke = Stroke(width = 1.dp.toPx())
        if (!glassEnabled) {
            onDrawBehind {
                drawOutline(outline, colors.surface)
                drawOutline(outline, colors.sep, style = rimStroke)
            }
        } else {
            val rimBrush = Brush.verticalGradient(if (dark) darkRimColors else lightRimColors)
            val gradBrush = if (dark) {
                val (start, end) = cssGradientLine(size, 135f)
                Brush.linearGradient(*darkStops, start = start, end = end)
            } else {
                val stops = Array(lightStops.size) { i ->
                    val (p, c) = lightStops[i]
                    p to c.copy(alpha = c.alpha * lightStopScale)
                }
                val (start, end) = cssGradientLine(size, 160f)
                Brush.linearGradient(*stops, start = start, end = end)
            }
            val veilColor = if (dark) darkVeilColor else lightVeilColor
            onDrawBehind {
                drawOutline(outline, gradBrush)
                drawOutline(outline, veilColor)
                drawOutline(outline, rimBrush, style = rimStroke)
            }
        }
    }
}

// Linha do linear-gradient(<ângulo>deg) do CSS: passa pelo centro e toca os cantos opostos.
private fun cssGradientLine(size : Size, degrees : Float) : Pair<Offset, Offset> {
    val rad = Math.toRadians(degrees.toDouble())
    val dx = sin(rad).toFloat()
    val dy = -cos(rad).toFloat()
    val half = (abs(size.width * dx) + abs(size.height * dy)) / 2f
    val c = Offset(size.width / 2f, size.height / 2f)
    return Offset(c.x - dx * half, c.y - dy * half) to Offset(c.x + dx * half, c.y + dy * half)
}
