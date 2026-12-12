package ipca.healthcode.ulscare.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

// Cartão branco sem borda, sombra quase nula no claro e nenhuma no escuro.
@Composable
fun UlsCard(
    modifier : Modifier = Modifier,
    onClick : (() -> Unit)? = null,
    contentPadding : androidx.compose.ui.unit.Dp = 20.dp,
    shape : Shape = UlsShapes.card,
    content : @Composable ColumnScope.() -> Unit
) {
    val colors = Uls.colors
    var mod = modifier
        .fillMaxWidth()
        .shadow(
            elevation = if (colors.isDark) 0.dp else 8.dp,
            shape = shape,
            ambientColor = colors.shadow.copy(alpha = 0.08f),
            spotColor = colors.shadow.copy(alpha = 0.10f)
        )
        .clip(shape)
        .background(colors.surface)
    if (onClick != null) mod = mod.pressable(onClick = onClick, pressedScale = 0.985f)
    Column(modifier = mod.padding(contentPadding), content = content)
}

// Título de secção de uma lista agrupada («Leitura», «Geral»…).
@Composable
fun SectionHeader(text : String, modifier : Modifier = Modifier) {
    Text(
        text,
        style = Uls.type.headline,
        color = if (Uls.colors.isDark) Uls.colors.ink2 else Color(0xFF616267),
        modifier = modifier.padding(start = 4.dp, top = 28.dp, bottom = 10.dp)
    )
}

// Lista agrupada: linhas com separadores finos dentro de um cartão (cantos de 30 dp, como no mockup).
private val GroupShape = SquircleShape(30.dp)

@Composable
fun GroupedList(
    modifier : Modifier = Modifier,
    content : @Composable ColumnScope.() -> Unit
) {
    UlsCard(modifier = modifier, contentPadding = 0.dp, shape = GroupShape, content = content)
}

@Composable
fun RowDivider(startIndent : androidx.compose.ui.unit.Dp = 16.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent, end = 16.dp),
        thickness = 0.5.dp,
        color = Uls.colors.sep
    )
}

// Ícone colorido em squircle: só nas Definições (decisão de 10 dez).
@Composable
fun SettingsIcon(@DrawableRes icon : Int, background : Color) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(SquircleShape(14.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
    }
}

@Composable
fun ListRow(
    title : String,
    modifier : Modifier = Modifier,
    subtitle : String? = null,
    value : String? = null,
    leading : (@Composable () -> Unit)? = null,
    onClick : (() -> Unit)? = null,
    titleColor : Color? = null,
    trailing : (@Composable () -> Unit)? = null,
) {
    var mod = modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp)
    if (onClick != null) mod = mod.pressable(onClick = onClick, pressedScale = 0.99f)
    Row(
        modifier = mod.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = Uls.type.headline, color = titleColor ?: Uls.colors.ink)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = Uls.type.sub, color = Uls.colors.ink3)
            }
        }
        if (value != null) {
            Spacer(Modifier.width(8.dp))
            Text(value, style = Uls.type.body.copy(fontSize = 17.sp), color = Uls.colors.ink3)
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (onClick != null) {
            Spacer(Modifier.width(8.dp))
            Icon(
                painterResource(R.drawable.ph_caret_right_bold),
                contentDescription = null,
                tint = Uls.colors.ink3,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

// Linha com interruptor. A linha inteira é o alvo de toque (TalkBack lê «ligado/desligado»).
@Composable
fun ToggleRow(
    title : String,
    checked : Boolean,
    onCheckedChange : (Boolean) -> Unit,
    modifier : Modifier = Modifier,
    subtitle : String? = null,
    leading : (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = Uls.type.headline, color = Uls.colors.ink)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = Uls.type.sub, color = Uls.colors.ink3)
            }
        }
        Spacer(Modifier.width(14.dp))
        UlsSwitch(checked = checked)
    }
}

// Interruptor do mockup (estilo iOS): 63 × 28, botão branco de 37 × 24 que desliza.
// Só desenha: o toque é tratado pela linha inteira (ToggleRow).
@Composable
fun UlsSwitch(checked : Boolean, modifier : Modifier = Modifier) {
    val colors = Uls.colors
    val knobX by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 600f),
        label = "switch"
    )
    val track by animateColorAsState(
        targetValue = when {
            checked -> Color(0xFF65C466)
            colors.isDark -> Color.White.copy(alpha = 0.14f)
            else -> Color(0x26767680)
        },
        label = "track"
    )
    Box(
        modifier = modifier
            .size(width = 63.dp, height = 28.dp)
            .clip(Capsule)
            .background(track)
            .padding(2.dp)
    ) {
        Box(
            Modifier
                .offset(x = knobX)
                .size(width = 37.dp, height = 24.dp)
                .shadow(3.dp, Capsule, ambientColor = Color.Black.copy(alpha = 0.15f), spotColor = Color.Black.copy(alpha = 0.15f))
                .background(Color.White, Capsule)
        )
    }
}

// Mensagem de erro ou aviso dentro de um formulário.
@Composable
fun NoticeBox(
    text : String,
    modifier : Modifier = Modifier,
    isError : Boolean = true,
) {
    val colors = Uls.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(UlsShapes.small)
            .background(if (isError) colors.redTint else colors.accentTint)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(if (isError) R.drawable.ph_warning_fill else R.drawable.ph_info_fill),
            contentDescription = null,
            tint = if (isError) colors.red else colors.accent,
            modifier = Modifier.size(20.dp)
        )
        Text(text, style = Uls.type.body, color = colors.ink)
    }
}

// Ainda sem conteúdo nesta fase (os ecrãs chegam nas próximas fases).
@Composable
fun EmptyState(
    @DrawableRes icon : Int,
    title : String,
    text : String,
    modifier : Modifier = Modifier,
) {
    UlsCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(UlsShapes.small)
                .background(Uls.colors.accentTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = Uls.colors.accent, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = Uls.type.headline, color = Uls.colors.ink)
        Spacer(Modifier.height(4.dp))
        Text(text, style = Uls.type.body, color = Uls.colors.ink2)
    }
}
