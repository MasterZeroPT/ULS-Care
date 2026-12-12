package ipca.healthcode.ulscare.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.ui.theme.Uls

// Cor suave no topo do ecrã, diferente em cada perfil (o «wash» do mockup):
// duas manchas elípticas, uma à esquerda e outra à direita, que desaparecem a meio.
private class Wash(val left : Color, val right : Color)

private fun washFor(profile : Profile, dark : Boolean) : Wash? = when (profile) {
    Profile.ADULTO -> if (dark) Wash(Color(0x2926B08F), Color(0x1A5C9DFF)) else null
    Profile.SENIOR -> if (dark) Wash(Color(0x24FFAA5A), Color(0x1A26B08F)) else Wash(Color(0x4DFFD68C), Color(0x2EFFBEA0))
    Profile.CRIANCA -> if (dark) Wash(Color(0x335C9DFF), Color(0x1FFFD65A)) else Wash(Color(0x59AACDFF), Color(0x52FFE896))
    Profile.CUIDADOR -> if (dark) Wash(Color(0x24FF9678), Color(0x1A26B08F)) else Wash(Color(0x42FFCDB4), Color(0x38C8E1FF))
}

@Composable
fun Modifier.profileWash() : Modifier {
    val colors = Uls.colors
    val wash = washFor(Uls.metrics.profile, colors.isDark) ?: return this
    // no escuro as manchas sobem um pouco (como no mockup)
    val lift = if (colors.isDark) 20.dp else 0.dp
    return drawBehind {
        ellipse(wash.left, Offset(size.width * 0.18f, (-40).dp.toPx() - lift.toPx()), size.width * 0.9f, 300.dp - lift, 0.72f)
        ellipse(wash.right, Offset(size.width * 0.92f, (-20).dp.toPx() - lift.toPx()), size.width * 0.8f, 260.dp - lift, 0.70f)
    }
}

// radial-gradient(rx ry at x y, cor, transparente stop%)
private fun DrawScope.ellipse(color : Color, center : Offset, rx : Float, ry : Dp, stop : Float) {
    val r = ry.toPx()
    scale(scaleX = rx / r, scaleY = 1f, pivot = center) {
        drawCircle(
            brush = Brush.radialGradient(0f to color, stop to color.copy(alpha = 0f), center = center, radius = r),
            radius = r,
            center = center
        )
    }
}
