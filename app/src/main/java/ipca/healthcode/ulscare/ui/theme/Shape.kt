package ipca.healthcode.ulscare.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.min

// Cantos contínuos (G2) como os do iOS (cornerCurve = .continuous), decisão do grupo:
// «squircles em toda a interface, nunca retângulos de cantos arredondados normais».
// A curva é a mesma que o mockup usa nos SVG: cada canto ocupa 1,528 × o raio
// e a curvatura sobe desde zero, por isso não se vê a «quebra» entre a reta e o arco.
class SquircleShape(private val radius : Dp) : Shape {

    override fun createOutline(size : Size, layoutDirection : LayoutDirection, density : Density) : Outline {
        val r = with(density) { radius.toPx() }
        return Outline.Generic(squirclePath(size, r))
    }

    companion object {
        private const val EXTENT = 1.52866483f

        fun squirclePath(size : Size, radius : Float) : Path {
            val w = size.width
            val h = size.height
            // se o canto não cabe, encolhe o raio (fica uma cápsula contínua)
            val r = min(radius, min(w, h) / 2f / EXTENT)
            val path = Path()
            if (r <= 0f) {
                path.addRect(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
                return path
            }
            path.moveTo(EXTENT * r, 0f)
            // canto superior direito
            path.lineTo(w - EXTENT * r, 0f)
            path.cubicTo(w - 1.08849323f * r, 0f, w - 0.86840689f * r, 0f, w - 0.66993427f * r, 0.06549600f * r)
            path.lineTo(w - 0.63149399f * r, 0.07491100f * r)
            path.cubicTo(w - 0.37282392f * r, 0.16905899f * r, w - 0.16906013f * r, 0.37282401f * r, w - 0.07491176f * r, 0.63149399f * r)
            path.cubicTo(w, 0.86840701f * r, w, 1.08849299f * r, w, EXTENT * r)
            // canto inferior direito
            path.lineTo(w, h - EXTENT * r)
            path.cubicTo(w, h - 1.08849323f * r, w, h - 0.86840689f * r, w - 0.06549600f * r, h - 0.66993427f * r)
            path.lineTo(w - 0.07491100f * r, h - 0.63149399f * r)
            path.cubicTo(w - 0.16905899f * r, h - 0.37282392f * r, w - 0.37282401f * r, h - 0.16906013f * r, w - 0.63149399f * r, h - 0.07491176f * r)
            path.cubicTo(w - 0.86840701f * r, h, w - 1.08849299f * r, h, w - EXTENT * r, h)
            // canto inferior esquerdo
            path.lineTo(EXTENT * r, h)
            path.cubicTo(1.08849323f * r, h, 0.86840689f * r, h, 0.66993427f * r, h - 0.06549600f * r)
            path.lineTo(0.63149399f * r, h - 0.07491100f * r)
            path.cubicTo(0.37282392f * r, h - 0.16905899f * r, 0.16906013f * r, h - 0.37282401f * r, 0.07491176f * r, h - 0.63149399f * r)
            path.cubicTo(0f, h - 0.86840701f * r, 0f, h - 1.08849299f * r, 0f, h - EXTENT * r)
            // canto superior esquerdo
            path.lineTo(0f, EXTENT * r)
            path.cubicTo(0f, 1.08849323f * r, 0f, 0.86840689f * r, 0.06549600f * r, 0.66993427f * r)
            path.lineTo(0.07491100f * r, 0.63149399f * r)
            path.cubicTo(0.16905899f * r, 0.37282392f * r, 0.37282401f * r, 0.16906013f * r, 0.63149399f * r, 0.07491176f * r)
            path.cubicTo(0.86840701f * r, 0f, 1.08849299f * r, 0f, EXTENT * r, 0f)
            path.close()
            return path
        }
    }
}

// Só os cantos de cima (folhas que sobem de baixo): os de baixo ficam fora do ecrã.
class TopSquircleShape(private val radius : Dp) : Shape {
    override fun createOutline(size : Size, layoutDirection : LayoutDirection, density : Density) : Outline {
        val r = with(density) { radius.toPx() }
        return Outline.Generic(SquircleShape.squirclePath(Size(size.width, size.height + r * 4f), r))
    }
}

// Raios medidos no mockup: cartões grandes 22, linhas médias 20, caixas pequenas 11.
object UlsShapes {
    val card = SquircleShape(22.dp)
    val row = SquircleShape(20.dp)
    val small = SquircleShape(11.dp)
    val icon = SquircleShape(9.dp)
    val sheet = SquircleShape(32.dp)
}
