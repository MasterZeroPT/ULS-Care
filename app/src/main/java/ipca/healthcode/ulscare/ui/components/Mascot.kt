package ipca.healthcode.ulscare.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.ui.theme.Uls

// Bolinha verde-água 3D da IA (.orb do mockup: #D9FFF3 → #7FE3C6 → #2FB894 → #138069).
// Olhos 7×10 dp em escala 34 dp com brilho branco suave, respiração 3.8 s e piscar 4.8 s.
// Os valores animados são lidos apenas em graphicsLayer/Canvas (fase de desenho), sem recompor.
@Composable
fun Mascot(modifier : Modifier = Modifier, size : Dp = 34.dp, blink : Boolean = true) {
    val reduceMotion = Uls.metrics.reduceMotion || !blink
    val transition = rememberInfiniteTransition(label = "orb")

    val breathState : State<Float> = if (reduceMotion) {
        rememberUpdatedState(1f)
    } else {
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orbBreath"
        )
    }

    val eyeState : State<Float> = if (reduceMotion) {
        rememberUpdatedState(1f)
    } else {
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 4800
                    1f at 0
                    1f at 4460
                    0.14f at 4600
                    1f at 4740
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "orbBlink"
        )
    }

    val unit = size / 34.dp
    Canvas(
        modifier
            .size(size)
            .graphicsLayer {
                val b = breathState.value
                scaleX = b
                scaleY = b
            }
            .dropShadow(
                shape = CircleShape,
                shadow = Shadow(
                    radius = 12.dp * unit,
                    spread = (-2).dp * unit,
                    color = Color(0xFF138069).copy(alpha = 0.55f),
                    offset = DpOffset(0.dp, 4.dp * unit),
                )
            )
            .innerShadow(
                shape = CircleShape,
                shadow = Shadow(
                    radius = 6.dp * unit,
                    color = Color(0xFF003C32).copy(alpha = 0.25f),
                    offset = DpOffset(0.dp, (-3).dp * unit),
                )
            )
    ) {
        val d = this.size.minDimension
        val r = d / 2f
        val s = d / 34f
        val eyes = eyeState.value

        // Gradiente radial 4 paragens centrado em (34%, 28%)
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color(0xFFD9FFF3),
                0.28f to Color(0xFF7FE3C6),
                0.62f to Color(0xFF2FB894),
                1f to Color(0xFF138069),
                center = Offset(d * 0.34f, d * 0.28f),
                radius = r * 1.48f,
            ),
            radius = r,
        )

        // Olhos ovais brancos 7×10 dp (gap 5 dp, deslocados -1 dp para cima) com aura branca
        val eyeW = 7f * s
        val eyeH = (10f * s * eyes).coerceAtLeast(1.4f * s)
        val gap = 5f * s
        val eyesWidth = eyeW * 2f + gap
        val leftX = (d - eyesWidth) / 2f
        val centerY = r - 1f * s
        val topY = centerY - eyeH / 2f
        val glowPad = 1.6f * s

        listOf(leftX, leftX + eyeW + gap).forEach { x ->
            drawRoundRect(
                color = Color.White.copy(alpha = 0.36f),
                topLeft = Offset(x - glowPad, topY - glowPad),
                size = Size(eyeW + glowPad * 2f, eyeH + glowPad * 2f),
                cornerRadius = CornerRadius((eyeW + glowPad * 2f) / 2f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(x, topY),
                size = Size(eyeW, eyeH),
                cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f),
            )
        }
    }
}
