package ipca.healthcode.ulscare.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.ui.theme.Uls

// Fundações 3D do mockup (uls.css --csh, --csh-hi, --card-rim e .btn-primary).
// Mantém apenas 1 dropShadow calibrada + clip + drawWithCache (preenchimento + aresta de luz
// em cache, zero passes innerShadow) para fluidez estável a 120Hz.

private val LightShadowBase = Color(0xFF101413)
private val LightCardRimTop = Color.White
private val LightCardRimUpper = Color.White.copy(alpha = 0.45f)
private val LightCardRimLower = Color(0xFF101413).copy(alpha = 0.04f)
private val LightCardRimBottom = Color(0xFF101413).copy(alpha = 0.075f)

private val DarkCardRimTop = Color.White.copy(alpha = 0.17f)
private val DarkCardRimUpper = Color.White.copy(alpha = 0.06f)
private val DarkCardRimLower = Color.White.copy(alpha = 0.015f)
private val DarkCardRimBottom = Color.White.copy(alpha = 0.05f)

@Composable
fun Modifier.cardElevation(
    shape : Shape,
    hi : Boolean = false,
    containerColor : Color? = null,
    elevated : Boolean = true,
) : Modifier {
    val colors = Uls.colors
    val dark = colors.isDark

    val shadowed = if (elevated) {
        if (dark) {
            this.dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = if (hi) 24.dp else 18.dp,
                    spread = (-8).dp,
                    color = Color.Black.copy(alpha = if (hi) 0.45f else 0.34f),
                    offset = DpOffset(0.dp, if (hi) 12.dp else 8.dp),
                )
            )
        } else {
            this.dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = if (hi) 22.dp else 15.dp,
                    spread = if (hi) (-9).dp else (-6).dp,
                    color = LightShadowBase.copy(alpha = if (hi) 0.11f else 0.07f),
                    offset = DpOffset(0.dp, if (hi) 9.dp else 5.dp),
                )
            )
        }
    } else this

    return shadowed
        .clip(shape)
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val fillBrush = when {
                containerColor != null && dark -> Brush.verticalGradient(
                    listOf(containerColor, lerp(containerColor, Color.Black, 0.12f))
                )
                containerColor != null -> Brush.verticalGradient(listOf(containerColor, containerColor))
                dark -> Brush.verticalGradient(listOf(colors.cardTop, colors.cardBottom))
                else -> Brush.verticalGradient(listOf(colors.surface, colors.surface))
            }
            val rimBrush = if (dark) {
                Brush.verticalGradient(
                    0f to DarkCardRimTop,
                    0.28f to DarkCardRimUpper,
                    0.65f to DarkCardRimLower,
                    1f to DarkCardRimBottom,
                )
            } else {
                Brush.verticalGradient(
                    0f to LightCardRimTop,
                    0.30f to LightCardRimUpper,
                    0.70f to LightCardRimLower,
                    1f to LightCardRimBottom,
                )
            }
            val rimStroke = Stroke(width = 1.5.dp.toPx())
            onDrawBehind {
                drawOutline(outline = outline, brush = fillBrush)
                if (elevated) {
                    drawOutline(outline = outline, brush = rimBrush, style = rimStroke)
                }
            }
        }
}

@Composable
fun Modifier.primaryButtonElevation(
    shape : Shape,
    accent : Color,
    enabled : Boolean = true,
) : Modifier {
    val shadowed = if (enabled) {
        this.dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = 18.dp,
                spread = (-8).dp,
                color = accent.copy(alpha = 0.44f),
                offset = DpOffset(0.dp, 8.dp),
            )
        )
    } else this

    return shadowed
        .clip(shape)
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val grad = Brush.verticalGradient(
                0f to lerp(accent, Color.White, 0.18f),
                0.55f to accent,
                1f to lerp(accent, Color.Black, 0.08f),
            )
            val bevelBrush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.38f),
                0.45f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.12f),
            )
            val bevelStroke = Stroke(width = 1.dp.toPx())
            onDrawBehind {
                drawOutline(outline = outline, brush = grad)
                if (enabled) {
                    drawOutline(outline = outline, brush = bevelBrush, style = bevelStroke)
                }
            }
        }
}
