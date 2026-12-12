package ipca.healthcode.ulscare.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.ui.theme.Uls

// «Vidro» da doca e dos botões redondos: o conteúdo de trás aparece desfocado.
// O ecrã é gravado numa GraphicsLayer e cada peça de vidro volta a desenhá-la
// com um BlurEffect, recortada à sua forma
// (developer.android.com/develop/ui/compose/graphics/draw/modifiers#graphicsLayer).
// Sem Android 12 ou com «Reduzir transparências», fica um fundo opaco, sem desfoque.
class Backdrop(val layer : GraphicsLayer) {
    var origin by mutableStateOf(Offset.Zero)
}

val LocalBackdrop = staticCompositionLocalOf<Backdrop?> { null }

@Composable
fun rememberBackdrop() : Backdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { Backdrop(layer) }
}

// Marca o conteúdo que fica por trás do vidro.
fun Modifier.backdropSource(backdrop : Backdrop) : Modifier = this
    .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
    .drawWithContent {
        backdrop.layer.record { this@drawWithContent.drawContent() }
        drawLayer(backdrop.layer)
    }

@Composable
fun Modifier.glass(
    shape : Shape,
    strong : Boolean = false,
    blurRadius : Float = 28f,
) : Modifier {
    val colors = Uls.colors
    val blurOn = Uls.metrics.glassBlur
    val backdrop = LocalBackdrop.current
    val blurLayer = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    val tint = when {
        !blurOn || backdrop == null -> colors.glassStrong.copy(alpha = if (colors.isDark) 1f else 0.97f)
        strong -> colors.glassStrong
        else -> colors.glass
    }
    val edge = colors.glassEdge
    val rim = if (colors.isDark) Color.White.copy(alpha = 0.08f) else colors.shadow.copy(alpha = 0.07f)

    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        .drawBehind {
            val outline = shape.createOutline(size, layoutDirection, this)
            val path = Path().apply {
                when (outline) {
                    is Outline.Generic -> addPath(outline.path)
                    is Outline.Rounded -> addRoundRect(outline.roundRect)
                    is Outline.Rectangle -> addRect(outline.rect)
                }
            }
            clipPath(path) {
                if (blurOn && backdrop != null && backdrop.layer.size.width > 0) {
                    blurLayer.renderEffect = BlurEffect(blurRadius, blurRadius, TileMode.Clamp)
                    blurLayer.record(size = backdrop.layer.size) {
                        drawLayer(backdrop.layer)
                    }
                    translate(
                        left = backdrop.origin.x - position.x,
                        top = backdrop.origin.y - position.y
                    ) {
                        drawLayer(blurLayer)
                    }
                }
                drawRect(tint)
            }
            // aresta de luz por dentro e contorno fino por fora
            drawOutline(outline, edge, style = Stroke(width = 1.dp.toPx()))
            drawOutline(outline, rim, style = Stroke(width = 0.5.dp.toPx()))
        }
}
