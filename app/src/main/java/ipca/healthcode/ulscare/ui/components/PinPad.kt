package ipca.healthcode.ulscare.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.repositories.PinHash
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

// Quatro pontos que se preenchem à medida que se escreve o PIN.
@Composable
fun PinDots(count : Int, modifier : Modifier = Modifier, isError : Boolean = false) {
    val colors = Uls.colors
    Row(
        modifier = modifier.semantics { contentDescription = "$count de ${PinHash.LENGTH} algarismos escritos" },
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        repeat(PinHash.LENGTH) { index ->
            val filled = index < count
            val fill by animateColorAsState(
                when {
                    isError -> colors.red
                    filled -> colors.accent
                    else -> Color.Transparent
                },
                label = "dot"
            )
            Box(
                Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(fill)
                    .border(2.dp, if (isError) colors.red else if (filled) colors.accent else colors.ink3, CircleShape)
            )
        }
    }
}

// Teclado numérico grande (alvos de 64 dp ou mais, bom para o perfil Sénior).
// A tecla do canto esquerdo é opcional (ex.: voltar à impressão digital).
@Composable
fun PinPad(
    onDigit : (Char) -> Unit,
    onDelete : () -> Unit,
    modifier : Modifier = Modifier,
    enabled : Boolean = true,
    extraKey : (@Composable () -> Unit)? = null,
) {
    val rows = listOf("123", "456", "789")
    Column(
        modifier = modifier.widthIn(max = 360.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { digit ->
                    PinKey(Modifier.weight(1f), enabled, onClick = { onDigit(digit) }) {
                        Text(digit.toString(), style = Uls.type.title, color = Uls.colors.ink)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(Uls.metrics.controlHeight + 8.dp), contentAlignment = Alignment.Center) {
                extraKey?.invoke()
            }
            PinKey(Modifier.weight(1f), enabled, onClick = { onDigit('0') }) {
                Text("0", style = Uls.type.title, color = Uls.colors.ink)
            }
            PinKey(Modifier.weight(1f), enabled, filled = false, onClick = onDelete, description = "Apagar") {
                Text("Apagar", style = Uls.type.bodyStrong, color = Uls.colors.ink2)
            }
        }
    }
}

@Composable
private fun PinKey(
    modifier : Modifier,
    enabled : Boolean,
    onClick : () -> Unit,
    filled : Boolean = true,
    description : String? = null,
    content : @Composable () -> Unit,
) {
    val colors = Uls.colors
    Box(
        modifier = modifier
            .height(Uls.metrics.controlHeight + 8.dp)
            .clip(UlsShapes.row)
            .background(if (filled) colors.surface else Color.Transparent)
            .pressable(onClick = onClick, enabled = enabled, pressedScale = 0.94f)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// Botão redondo e grande da impressão digital.
@Composable
fun FingerprintButton(onClick : () -> Unit, modifier : Modifier = Modifier, size : Int = 132) {
    val colors = Uls.colors
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(colors.accentTint)
            .border(2.dp, colors.accent.copy(alpha = 0.35f), CircleShape)
            .pressable(onClick = onClick, pressedScale = 0.95f)
            .semantics { contentDescription = "Usar impressão digital" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.ph_fingerprint_simple_fill),
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size((size * 0.48f).dp)
        )
    }
}
