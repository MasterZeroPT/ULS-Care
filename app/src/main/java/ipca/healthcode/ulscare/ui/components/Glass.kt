package ipca.healthcode.ulscare.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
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

// «Vidro» do mockup (classe .lg-on do uls.css), copiado camada a camada:
//  - por baixo, o desfoque e a refração do conteúdo que passa por trás, com a biblioteca
//    Haze (github.com/chrisbanes/haze): o ecrã marca-se com hazeSource e cada peça com hazeGlass;
//  - por cima, o gradiente do mockup, a aresta de luz por dentro e a sombra por fora
//    (Modifier.dropShadow / innerShadow fazem o mesmo que o box-shadow do CSS).
// Sem Android 12 ou com «Reduzir transparências» não há desfoque e o vidro fica opaco.
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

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
    val blurOn = Uls.metrics.glassBlur && hazeState != null

    // sombra de fora (box-shadow sem inset)
    var m = if (dark) {
        this
            .dropShadow(shape, Shadow(radius = 28.dp, color = Color.Black.copy(alpha = 0.55f), spread = (-6).dp, offset = DpOffset(0.dp, 10.dp)))
            .dropShadow(shape, Shadow(radius = 6.dp, color = Color.Black.copy(alpha = 0.35f), spread = (-2).dp, offset = DpOffset(0.dp, 2.dp)))
    } else {
        this
            .dropShadow(shape, Shadow(radius = 20.dp, color = Color(20, 22, 30).copy(alpha = 0.16f), spread = (-10).dp, offset = DpOffset(0.dp, 8.dp)))
            .dropShadow(shape, Shadow(radius = 3.dp, color = Color(20, 22, 30).copy(alpha = 0.04f), offset = DpOffset(0.dp, 1.dp)))
    }

    if (blurOn) {
        // o Haze só desfoca e refrata: a cor e as arestas são as do mockup, desenhadas a seguir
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

    // Com «Reduzir transparências» ligado (blurOn = false), a superfície fica totalmente opaca e contrastada.
    val lightStopScale = if (blurOn) (if (strong) 0.54f else 0.38f) else 0f
    val lightVeilAlpha = if (blurOn) (if (strong) 0.44f else 0.30f) else 0f
    m = m.drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        if (!blurOn) {
            drawOutline(outline, colors.surface)
            drawOutline(outline, colors.sep, style = Stroke(width = 1.dp.toPx()))
        } else if (dark) {
            val (start, end) = cssGradientLine(size, 135f)
            drawOutline(outline, Brush.linearGradient(*darkStops, start = start, end = end))
            drawOutline(outline, if (strong) darkVeil.copy(alpha = 0.56f) else darkVeil)
        } else {
            val stops = lightStops.map { (p, c) -> p to c.copy(alpha = c.alpha * lightStopScale) }.toTypedArray()
            val (start, end) = cssGradientLine(size, 160f)
            drawOutline(outline, Brush.linearGradient(*stops, start = start, end = end))
            drawOutline(outline, lightVeil.copy(alpha = lightVeilAlpha))
        }
    }

    if (!blurOn) return m

    // aresta de luz por dentro (box-shadow inset) apenas no modo vidro ativo
    return if (dark) {
        m
            .innerShadow(shape, Shadow(radius = 1.dp, color = Color.White.copy(alpha = 0.35f), spread = (-1).dp, offset = DpOffset(1.5.dp, 1.5.dp)))
            .innerShadow(shape, Shadow(radius = 1.dp, color = Color.White.copy(alpha = 0.18f), spread = (-0.5).dp, offset = DpOffset((-1).dp, (-1).dp)))
            .innerShadow(shape, Shadow(radius = 8.dp, color = Color.White.copy(alpha = 0.05f)))
            .innerShadow(shape, Shadow(radius = 18.dp, color = Color.Black.copy(alpha = 0.4f), spread = (-14).dp, offset = DpOffset(0.dp, (-10).dp)))
    } else {
        m
            .innerShadow(shape, Shadow(radius = 0.dp, color = Color.White.copy(alpha = 0.75f), spread = 1.dp))
            .innerShadow(shape, Shadow(radius = 1.dp, color = Color.White, spread = (-0.5).dp, offset = DpOffset(0.dp, 1.5.dp)))
            .innerShadow(shape, Shadow(radius = 14.dp, color = Color.Black.copy(alpha = 0.06f), spread = (-12).dp, offset = DpOffset(0.dp, (-8).dp)))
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
