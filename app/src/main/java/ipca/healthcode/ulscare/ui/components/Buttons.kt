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
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

// Cápsula (botões com texto): «botões e etiquetas com texto são cápsulas perfeitas».
val Capsule = RoundedCornerShape(percent = 50)

// Toque: o botão afunda ligeiramente (0.965) e regressa com mola tátil (como no mockup).
@Composable
fun Modifier.pressable(
    onClick : () -> Unit,
    enabled : Boolean = true,
    role : Role = Role.Button,
    pressedScale : Float = 0.965f,
    haptic : HapticFeedbackType? = null,
) : Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (Uls.metrics.reduceMotion) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.82f, stiffness = 500f)
        },
        label = "press"
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = {
                if (haptic != null) haptics.performHapticFeedback(haptic)
                onClick()
            }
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
    compact : Boolean = false,
) {
    val colors = Uls.colors
    val density = LocalDensity.current
    val alpha = if (enabled) 1f else 0.45f
    val minH = if (compact) 31.dp else Uls.metrics.controlHeight
    val hPad = if (compact) 16.dp else 18.dp
    val vPad = if (compact) 5.dp else 12.dp
    val textStyle = (if (compact) Uls.type.button.copy(fontSize = 15.sp) else Uls.type.button).copy(
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.12f),
            offset = Offset(0f, with(density) { 0.5.dp.toPx() }),
            blurRadius = 0f,
        )
    )
    Row(
        modifier = modifier
            .then(if (compact) Modifier else Modifier.fillMaxWidth())
            .defaultMinSize(minHeight = minH)
            .graphicsLayer { this.alpha = alpha }
            .primaryButtonElevation(shape = Capsule, accent = colors.accent, enabled = enabled)
            .pressable(onClick = onClick, enabled = enabled && !isLoading, pressedScale = 0.965f)
            .padding(horizontal = hPad, vertical = vPad),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = colors.onAccent,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(if (compact) 16.dp else 20.dp)
            )
            Spacer(Modifier.width(if (compact) 8.dp else 12.dp))
        } else if (icon != null) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = colors.onAccent,
                modifier = Modifier.size(if (compact) 17.dp else 22.dp)
            )
            Spacer(Modifier.width(if (compact) 6.dp else 10.dp))
        }
        Text(text, style = textStyle, color = colors.onAccent, textAlign = TextAlign.Center, maxLines = 2)
    }
}

// Botão secundário: claro #EFEFF1 (#F0F0F2 em dose-hero) + ink sem sombra; escuro accent-tint + accent.
@Composable
fun SecondaryButton(
    text : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    @DrawableRes icon : Int? = null,
    enabled : Boolean = true,
    tint : Color? = null,
    compact : Boolean = false,
    inHero : Boolean = false,
) {
    val colors = Uls.colors
    val minH = if (compact) 31.dp else Uls.metrics.controlHeight
    val hPad = if (compact) 16.dp else 18.dp
    val vPad = if (compact) 5.dp else 12.dp
    val bg = if (inHero) colors.btnSecondaryHeroBg else colors.btnSecondaryBg
    val fg = tint ?: colors.btnSecondaryFg
    val style = if (compact) Uls.type.button.copy(fontSize = 15.sp) else Uls.type.button
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = minH)
            .clip(Capsule)
            .background(bg)
            .pressable(onClick = onClick, enabled = enabled, pressedScale = 0.965f)
            .padding(horizontal = hPad, vertical = vPad),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = fg, modifier = Modifier.size(if (compact) 16.dp else 20.dp))
            Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
        }
        Text(text, style = style, color = fg, textAlign = TextAlign.Center, maxLines = 2)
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
        val pillOffset = animateDpAsState(
            targetValue = (itemWidth + gap) * idx,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 500f),
            label = "pickerOffset"
        )
        Box(
            modifier = Modifier
                .offset { IntOffset(pillOffset.value.roundToPx(), 0) }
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
                        .pressable(
                            onClick = { onSelect(option) },
                            role = Role.RadioButton,
                            haptic = HapticFeedbackType.SegmentTick
                        ),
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
    val animOffset = animateDpAsState(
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
                    .offset { IntOffset(animOffset.value.roundToPx(), 0) }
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
                        .pressable(
                            onClick = { onSelect(option) },
                            role = Role.Tab,
                            haptic = HapticFeedbackType.SegmentTick
                        )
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

// Cápsula de vidro de 44 dp (ou 31 dp compacta) com ícone ou prefixo («Ouvir», «A+ Letra maior»).
@Composable
fun GlassPill(
    text : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    @DrawableRes icon : Int? = null,
    prefix : String? = null,
    selected : Boolean = false,
    compact : Boolean = false,
    iconTint : Color? = null,
) {
    val colors = Uls.colors
    val height = if (compact) 31.dp else 44.dp
    val hPad = if (compact) 12.dp else 16.dp
    // Garante alvo de toque >= 48 dp mantendo a cápsula visual de 31 dp / 44 dp do mockup.
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressable(onClick = onClick, pressedScale = 0.965f)
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .height(height)
                .glass(Capsule, strong = true)
                .clip(Capsule)
                .then(if (selected) Modifier.background(colors.accentTint) else Modifier)
                .padding(horizontal = hPad),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = iconTint ?: colors.accent,
                    modifier = Modifier.size(if (compact) 15.dp else 20.dp)
                )
            }
            if (prefix != null) {
                Text(
                    prefix,
                    style = (if (compact) Uls.type.sub else Uls.type.bodyStrong).copy(fontWeight = FontWeight.Bold),
                    color = colors.ink
                )
            }
            Text(
                text,
                style = (if (compact) Uls.type.sub else Uls.type.bodyStrong).copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink,
                maxLines = 1,
            )
        }
    }
}

// Pílula de leitura por voz que alterna entre «Ouvir» e «Parar» enquanto lê.
@Composable
fun SpeakPill(
    speechText : String,
    modifier : Modifier = Modifier,
    compact : Boolean = false,
) {
    val speaking by Speaker.isSpeaking.collectAsState()
    FixedTextSize {
        GlassPill(
            text = if (speaking) "Parar" else "Ouvir",
            icon = if (speaking) R.drawable.ph_x_bold else R.drawable.ph_speaker_high_fill,
            selected = speaking,
            compact = compact,
            onClick = { Speaker.speak(speechText) },
            modifier = modifier,
        )
    }
}

// Botão circular discreto de áudio («Ouvir» / «Parar») com alvo de toque mínimo de 48 dp.
@Composable
fun SpeakIconButton(
    speechText : String,
    modifier : Modifier = Modifier,
    contentDescription : String = "Ouvir",
) {
    val colors = Uls.colors
    val speaking by Speaker.isSpeaking.collectAsState()
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressable(onClick = { Speaker.speak(speechText) }, pressedScale = 0.92f)
            .semantics {
                this.selected = speaking
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (speaking) colors.accentTint else colors.fill),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(if (speaking) R.drawable.ph_x_bold else R.drawable.ph_speaker_high_fill),
                contentDescription = if (speaking) "Parar leitura" else contentDescription,
                tint = if (speaking) colors.accent else colors.ink2,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Preview(name = "Botões ULS", showBackground = true, widthDp = 402)
@Composable
fun ButtonsPreview() {
    ULSCareTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Uls.colors.bg)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PrimaryButton(text = "Já tomei", icon = R.drawable.ph_check_bold, onClick = {})
            SecondaryButton(text = "Adiar 20 min", onClick = {}, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPill(text = "Ouvir", icon = R.drawable.ph_speaker_high_fill, onClick = {})
                GlassPill(text = "Letra maior", prefix = "A+", selected = true, onClick = {})
            }
            SegmentedPicker(
                options = listOf("Automático", "Claro", "Escuro"),
                selected = "Claro",
                label = { it },
                onSelect = {},
            )
        }
    }
}
