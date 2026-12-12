package ipca.healthcode.ulscare.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Bolinha verde-água com olhos (nunca roxa, nunca um animal: regra da ULS-BE).
// Aparece na doca, ao lado do campo de pergunta. Pisca os olhos de vez em quando.
@Composable
fun Mascot(modifier : Modifier = Modifier, size : Dp = 36.dp, blink : Boolean = true) {
    val transition = rememberInfiniteTransition(label = "blink")
    val blinkValue by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4200
                1f at 0
                1f at 3900
                0.1f at 4000
                1f at 4120
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "eyes"
    )
    val eyes = if (blink) blinkValue else 1f

    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        // corpo com luz em cima à esquerda
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFB4F2DF), Color(0xFF3CC7A3), Color(0xFF14937A)),
                center = Offset(r * 0.7f, r * 0.55f),
                radius = r * 1.35f
            ),
            radius = r
        )
        // olhos ovais brancos
        val eyeW = r * 0.26f
        val eyeH = r * 0.44f * eyes
        val eyeY = r * 0.95f - eyeH / 2f
        listOf(r * 0.62f, r * 1.12f).forEach { x ->
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(x, eyeY),
                size = Size(eyeW, eyeH),
                cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
            )
        }
    }
}
