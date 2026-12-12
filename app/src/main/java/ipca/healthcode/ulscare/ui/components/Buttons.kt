package ipca.healthcode.ulscare.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.ui.theme.Uls

// Cápsula (botões com texto): «botões e etiquetas com texto são cápsulas perfeitas».
val Capsule = RoundedCornerShape(percent = 50)

// Toque: o botão afunda um pouco e volta com mola, como no mockup.
@Composable
fun Modifier.pressable(
    onClick : () -> Unit,
    enabled : Boolean = true,
    role : Role = Role.Button,
    pressedScale : Float = 0.97f,
) : Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "press"
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}

@Composable
fun PrimaryButton(
    text : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    @DrawableRes icon : Int? = null,
    enabled : Boolean = true,
    isLoading : Boolean = false,
) {
    val colors = Uls.colors
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Uls.metrics.controlHeight)
            .graphicsLayer { this.alpha = alpha }
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = Capsule,
                ambientColor = colors.accent.copy(alpha = 0.5f),
                spotColor = colors.accent.copy(alpha = 0.5f)
            )
            .clip(Capsule)
            .background(
                Brush.verticalGradient(
                    listOf(lerp(colors.accent, Color.White, 0.10f), colors.accent)
                )
            )
            .pressable(onClick = onClick, enabled = enabled && !isLoading)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = colors.onAccent,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
        } else if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = Uls.type.button, color = colors.onAccent, textAlign = TextAlign.Center)
    }
}

// Botão secundário: cápsula cinzenta, como «Adiar 30 min» / «Não tomei».
@Composable
fun SecondaryButton(
    text : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    @DrawableRes icon : Int? = null,
    enabled : Boolean = true,
    tint : Color? = null,
) {
    val colors = Uls.colors
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = Uls.metrics.controlHeight)
            .clip(Capsule)
            .background(if (colors.isDark) colors.surface2 else colors.fill)
            .pressable(onClick = onClick, enabled = enabled)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val color = tint ?: colors.ink
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = Uls.type.button, color = color, textAlign = TextAlign.Center)
    }
}

// Ligação de texto (ex.: «Esqueci-me da palavra-passe»), com alvo de toque ≥ 48 dp.
@Composable
fun TextButtonLink(
    text : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    color : Color? = null,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(Capsule)
            .pressable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = Uls.type.bodyStrong, color = color ?: Uls.colors.accent, textAlign = TextAlign.Center)
    }
}

// Botão redondo de vidro (← voltar, ✕ fechar, ✓ guardar, «+»).
@Composable
fun GlassIconButton(
    @DrawableRes icon : Int,
    contentDescription : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    size : Dp = 48.dp,
    iconSize : Dp = 20.dp,
    tint : Color? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .glass(CircleShape, strong = true)
            .clip(CircleShape)
            .pressable(onClick = onClick, pressedScale = 0.92f),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            contentDescription = contentDescription,
            tint = tint ?: Uls.colors.ink,
            modifier = Modifier.size(iconSize)
        )
    }
}

// Seletor de opções em cápsula com pílula ativa deslizante (ex.: Automático / Claro / Escuro).
@Composable
fun <T> SegmentedPicker(
    options : List<T>,
    selected : T,
    label : (T) -> String,
    onSelect : (T) -> Unit,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(Capsule)
            .background(colors.fill)
            .padding(3.dp)
    ) {
        val count = options.size.coerceAtLeast(1)
        val gap = 3.dp
        val itemWidth = (maxWidth - gap * (count - 1)) / count
        val idx = options.indexOf(selected).coerceAtLeast(0)
        val pillOffset by animateDpAsState(
            targetValue = (itemWidth + gap) * idx,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 500f),
            label = "pickerOffset"
        )
        Box(
            modifier = Modifier
                .offset(x = pillOffset)
                .width(itemWidth)
                .height(44.dp)
                .shadow(2.dp, Capsule, ambientColor = colors.shadow.copy(alpha = 0.10f), spotColor = colors.shadow.copy(alpha = 0.12f))
                .clip(Capsule)
                .background(colors.surface)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(Capsule)
                        .pressable(onClick = { onSelect(option) }, role = Role.RadioButton),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label(option),
                        style = if (isSelected) Uls.type.bodyStrong else Uls.type.body,
                        color = if (isSelected) colors.ink else colors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// Barra de separadores com scroll horizontal e pílula ativa deslizante suave.
@Composable
fun <T> SegmentedPillBar(
    options : List<T>,
    selected : T,
    label : (T) -> String,
    onSelect : (T) -> Unit,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    val density = LocalDensity.current
    val bounds = remember { mutableStateMapOf<Int, Pair<Dp, Dp>>() }
    val activeIdx = options.indexOf(selected).coerceAtLeast(0)
    val activeBounds = bounds[activeIdx]
    val animOffset by animateDpAsState(
        targetValue = activeBounds?.first ?: 0.dp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 500f),
        label = "pillOffset"
    )
    val animWidth by animateDpAsState(
        targetValue = activeBounds?.second ?: 0.dp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 500f),
        label = "pillWidth"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(Capsule)
            .background(colors.fill)
            .horizontalScroll(rememberScrollState())
            .padding(4.dp)
    ) {
        if (activeBounds != null && animWidth > 0.dp) {
            Box(
                modifier = Modifier
                    .offset(x = animOffset)
                    .width(animWidth)
                    .height(44.dp)
                    .shadow(2.dp, Capsule, ambientColor = colors.shadow.copy(alpha = 0.10f), spotColor = colors.shadow.copy(alpha = 0.12f))
                    .clip(Capsule)
                    .background(colors.surface)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEachIndexed { index, option ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .onGloballyPositioned { coords ->
                            val xDp = with(density) { coords.positionInParent().x.toDp() }
                            val wDp = with(density) { coords.size.width.toDp() }
                            if (bounds[index] != (xDp to wDp)) {
                                bounds[index] = xDp to wDp
                            }
                        }
                        .clip(Capsule)
                        .pressable(onClick = { onSelect(option) }, role = Role.Tab)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label(option),
                        style = if (isSelected) Uls.type.sub.copy(fontWeight = FontWeight.SemiBold) else Uls.type.sub,
                        color = if (isSelected) colors.ink else colors.ink2,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

// Cápsula de vidro de 44 dp com ícone ou prefixo («Ouvir», «A+ Letra maior» no Sénior).
@Composable
fun GlassPill(
    text : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    @DrawableRes icon : Int? = null,
    prefix : String? = null,
    selected : Boolean = false,
) {
    val colors = Uls.colors
    Row(
        modifier = modifier
            .height(44.dp)
            .glass(Capsule, strong = true)
            .clip(Capsule)
            .then(if (selected) Modifier.background(colors.accentTint) else Modifier)
            .pressable(onClick = onClick, pressedScale = 0.95f)
            .semantics { this.selected = selected }
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
        }
        if (prefix != null) {
            Text(prefix, style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.Bold), color = colors.ink)
        }
        Text(text, style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold), color = colors.ink)
    }
}
