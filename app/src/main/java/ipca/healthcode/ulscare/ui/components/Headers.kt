package ipca.healthcode.ulscare.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.Uls

// Cabeçalho dos ecrãs base (separadores): legenda + subtítulo à esquerda,
// cápsula de vidro com «pesquisar» e as iniciais (abre as Definições) à direita.
@Composable
fun ScreenHeader(
    eyebrow : String,
    subtitle : String,
    initials : String,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    modifier : Modifier = Modifier,
    onDateClick : (() -> Unit)? = null,
) = FixedTextSize {
    val colors = Uls.colors
    // medidas do mockup: linha de 44 dp, cápsula 84 × 44 com dois círculos de 32 dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = Uls.metrics.screenPadding, end = 12.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val dateMod = if (onDateClick != null) {
            Modifier.weight(1f).clip(ipca.healthcode.ulscare.ui.theme.UlsShapes.small).pressable(onClick = onDateClick, pressedScale = 0.98f).padding(vertical = 2.dp)
        } else {
            Modifier.weight(1f)
        }
        if (eyebrow.isNotBlank() || subtitle.isNotBlank()) {
            Column(dateMod) {
                if (eyebrow.isNotBlank()) {
                    Text(eyebrow, style = Uls.type.foot.copy(fontWeight = FontWeight.Medium), color = colors.ink3)
                }
                if (subtitle.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(subtitle, style = Uls.type.headline, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (onDateClick != null) {
                            Icon(
                                painterResource(R.drawable.ph_caret_down_bold),
                                contentDescription = "Abrir calendário do mês",
                                tint = colors.ink2,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
        Row(
            modifier = Modifier
                .height(44.dp)
                .glass(Capsule, strong = true)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // no escuro a lupa fica branca, sem cor de fundo (como no mockup)
            HeaderCircle(onClick = onSearch, background = if (colors.isDark) Color.White.copy(alpha = 0.06f) else colors.accentTint, label = "Pesquisar") {
                Icon(painterResource(R.drawable.ph_magnifying_glass_bold), contentDescription = null, tint = if (colors.isDark) colors.ink else colors.accent, modifier = Modifier.size(16.dp))
            }
            HeaderCircle(onClick = onProfile, background = colors.blue.copy(alpha = 0.16f), label = "Definições e perfil") {
                if (initials.isNotEmpty()) {
                    Text(initials, style = Uls.type.caption.copy(letterSpacing = 0.em), color = colors.blue)
                } else {
                    Icon(painterResource(R.drawable.ph_user_fill), contentDescription = null, tint = colors.blue, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// Círculo de 32 dp dentro de uma área de toque de 40 × 44 dp.
@Composable
private fun HeaderCircle(
    onClick : () -> Unit,
    background : Color,
    label : String,
    content : @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 44.dp)
            .clip(Capsule)
            .pressable(onClick = onClick, pressedScale = 0.9f)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(32.dp).clip(CircleShape).background(background),
            contentAlignment = Alignment.Center
        ) { content() }
    }
}

// Título grande no topo de cada ecrã (frase normal, nada em maiúsculas).
@Composable
fun LargeTitle(text : String, modifier : Modifier = Modifier) {
    Text(
        text,
        style = Uls.type.largeTitle,
        color = Uls.colors.ink,
        modifier = modifier
            .padding(horizontal = Uls.metrics.screenPadding)
            .padding(top = 28.dp, bottom = 16.dp)
            .semantics { heading() }
    )
}

// Barra de cima dos ecrãs que não são separadores: ← de vidro e título ao centro.
// (Mesmo papel do MyTopBar dos exemplos de PDM, com o aspeto do mockup.)
@Composable
fun MyTopBar(
    title : String,
    onBack : (() -> Unit)?,
    modifier : Modifier = Modifier,
    isSheet : Boolean = false,
    actions : @Composable () -> Unit = {},
) = FixedTextSize {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isSheet) Modifier else Modifier.windowInsetsPadding(WindowInsets.statusBars))
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(56.dp)) {
            if (onBack != null) {
                GlassIconButton(
                    icon = if (isSheet) R.drawable.ph_x_bold else R.drawable.ph_arrow_left_bold,
                    contentDescription = if (isSheet) "Fechar" else "Voltar",
                    onClick = onBack,
                    size = 44.dp
                )
            }
        }
        Text(
            title,
            style = Uls.type.headline,
            color = Uls.colors.ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        Box(Modifier.width(56.dp), contentAlignment = Alignment.CenterEnd) {
            actions()
        }
    }
}

@Composable
fun BrandMark(modifier : Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Uls.colors.accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ph_heart_fill), contentDescription = null, tint = Uls.colors.onAccent, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "ULS-CARE · BARCELOS / ESPOSENDE",
            style = Uls.type.caption,
            color = Uls.colors.ink2,
            textAlign = TextAlign.Center
        )
    }
}
