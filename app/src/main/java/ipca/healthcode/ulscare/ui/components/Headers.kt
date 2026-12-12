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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.R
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
) {
    val colors = Uls.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = Uls.metrics.screenPadding, end = 16.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(eyebrow, style = Uls.type.sub, color = colors.ink3)
            Text(subtitle, style = Uls.type.headline, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(
            modifier = Modifier
                .glass(Capsule, strong = true)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.accentTint)
                    .pressable(onClick = onSearch, pressedScale = 0.9f),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ph_magnifying_glass_bold), contentDescription = "Pesquisar", tint = colors.accent, modifier = Modifier.size(20.dp))
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.blue.copy(alpha = 0.14f))
                    .pressable(onClick = onProfile, pressedScale = 0.9f)
                    .semantics { contentDescription = "Definições e perfil" },
                contentAlignment = Alignment.Center
            ) {
                if (initials.isNotEmpty()) {
                    Text(initials, style = Uls.type.headline, color = colors.blue)
                } else {
                    Icon(painterResource(R.drawable.ph_user_fill), contentDescription = null, tint = colors.blue, modifier = Modifier.size(20.dp))
                }
            }
        }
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
            .padding(top = 18.dp, bottom = 16.dp)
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
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isSheet) Modifier else Modifier.windowInsetsPadding(WindowInsets.statusBars))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(56.dp)) {
            if (onBack != null) {
                GlassIconButton(
                    icon = if (isSheet) R.drawable.ph_x_bold else R.drawable.ph_arrow_left_bold,
                    contentDescription = if (isSheet) "Fechar" else "Voltar",
                    onClick = onBack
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
