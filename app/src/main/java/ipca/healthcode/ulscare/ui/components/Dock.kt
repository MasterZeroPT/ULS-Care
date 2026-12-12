package ipca.healthcode.ulscare.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Stable
class DockCollapseState {
    var collapsed by mutableStateOf(false)
        private set

    fun update(scrollOffset : Int, previousOffset : Int) {
        if (scrollOffset <= 24) {
            collapsed = false
        } else if (scrollOffset - previousOffset > 8) {
            collapsed = true
        } else if (previousOffset - scrollOffset > 8) {
            collapsed = false
        }
    }

    fun expand() {
        collapsed = false
    }
}

val LocalDockCollapseState = staticCompositionLocalOf<DockCollapseState?> { null }

// Observa o scroll de cada separador para recolher a barra da IA para apenas a bolinha ao descer.
@Composable
fun TrackDockScroll(scrollState : ScrollState) {
    val controller = LocalDockCollapseState.current ?: return
    LaunchedEffect(scrollState, controller) {
        var prev = scrollState.value
        snapshotFlow { scrollState.value }.collect { cur ->
            controller.update(cur, prev)
            prev = cur
        }
    }
}

// Doca do mockup: campo «Pergunte sobre os seus medicamentos» com a bolinha,
// separadores em vidro e botão «+». A pílula do separador ativo desliza com mola.
// Ao fazer scroll para baixo, a barra IA recolhe suavemente para a bolinha flutuante.
@Composable
fun Dock(
    tabs : List<Tab>,
    current : Tab?,
    onTab : (Tab) -> Unit,
    showQuestion : Boolean,
    questionHint : String,
    onQuestion : () -> Unit,
    showPlus : Boolean,
    onPlus : () -> Unit,
    modifier : Modifier = Modifier,
    showMic : Boolean = false,
    questionCollapsed : Boolean = false,
) = FixedTextSize {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showQuestion) {
            QuestionField(
                hint = questionHint,
                showMic = showMic,
                collapsed = questionCollapsed,
                onClick = onQuestion,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabBar(tabs = tabs, current = current, onTab = onTab, modifier = Modifier.weight(1f))
            if (showPlus) {
                GlassIconButton(
                    icon = R.drawable.ph_plus_bold,
                    contentDescription = "Adicionar",
                    onClick = onPlus,
                    size = 62.dp,
                    iconSize = 26.dp
                )
            }
        }
    }
}

@Composable
private fun QuestionField(
    hint : String,
    showMic : Boolean,
    collapsed : Boolean,
    onClick : () -> Unit,
) {
    val colors = Uls.colors
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val targetWidth = if (collapsed) 46.dp else maxWidth
        val width by animateDpAsState(
            targetValue = targetWidth,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f),
            label = "questionWidth"
        )
        val textAlpha by animateFloatAsState(
            targetValue = if (collapsed) 0f else 1f,
            animationSpec = tween(durationMillis = 160),
            label = "questionTextAlpha"
        )
        val horizontalPad = if (collapsed) 6.dp else 6.dp

        Row(
            modifier = Modifier
                .width(width)
                .height(48.dp)
                .glass(Capsule)
                .clip(Capsule)
                .pressable(onClick = onClick, pressedScale = 0.96f)
                .padding(horizontal = horizontalPad)
                .semantics { contentDescription = hint },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mascot(size = 34.dp)
            if (width > 80.dp) {
                Spacer(Modifier.width(10.dp))
                Text(
                    hint,
                    style = Uls.type.body.copy(fontSize = 17.sp, fontWeight = FontWeight.Medium),
                    color = if (colors.isDark) colors.ink2 else Color(0xFF8A8B90),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).alpha(textAlpha)
                )
                if (showMic) {
                    // Sénior: microfone verde à direita («Fale comigo, eu ouço»)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .alpha(textAlpha)
                            .clip(CircleShape)
                            .background(colors.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(R.drawable.ph_microphone_fill), contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TabBar(
    tabs : List<Tab>,
    current : Tab?,
    onTab : (Tab) -> Unit,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    BoxWithConstraints(
        modifier = modifier
            .height(62.dp)
            .glass(Capsule)
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / tabs.size
        val index = tabs.indexOf(current).coerceAtLeast(0)
        val offset by animateDpAsState(
            targetValue = tabWidth * index,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 500f),
            label = "tab"
        )
        if (current != null) {
            Box(
                modifier = Modifier
                    .offset(x = offset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(Capsule)
                    .background(if (colors.isDark) Color.White.copy(alpha = 0.12f) else Color(0x2476768C))
            )
        }
        Row(Modifier.fillMaxSize()) {
            tabs.forEach { tab ->
                val isSelected = tab == current
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(Capsule)
                        .pressable(onClick = { onTab(tab) }, role = Role.Tab, pressedScale = 0.92f)
                        .semantics { selected = isSelected },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painterResource(tab.icon),
                        contentDescription = null,
                        tint = if (isSelected) colors.ink else colors.ink.copy(alpha = 0.78f),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        tab.label,
                        style = Uls.type.tab,
                        color = colors.ink,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

data class PlusAction(val id : String, val label : String, @DrawableRes val icon : Int)

val plusActions = listOf(
    PlusAction("photo_box", "Fotografar caixa", R.drawable.ph_camera_fill),
    PlusAction("scan_code", "Ler código", R.drawable.ph_barcode_bold),
    PlusAction("prescription", "Receita", R.drawable.ph_file_text_fill),
    PlusAction("log_intake", "Registar toma", R.drawable.ph_check_bold),
    PlusAction("ask", "Perguntar", R.drawable.ph_chat_circle_text_fill),
    PlusAction("record_question", "Gravar dúvida", R.drawable.ph_microphone_fill),
    PlusAction("places", "Lugares", R.drawable.ph_map_pin_fill),
    PlusAction("count_boxes", "Contar caixas", R.drawable.ph_package_fill),
    PlusAction("search", "Pesquisar", R.drawable.ph_magnifying_glass_bold),
)

// Menu «+» (3 × 3): cresce com mola a partir do botão «+» e desfoque Haze sobre o conteúdo.
@Composable
fun PlusMenu(
    visible : Boolean,
    onDismiss : () -> Unit,
    onAction : (PlusAction) -> Unit,
) {
    val scrimColor = if (Uls.metrics.glassBlur) {
        Color.Black.copy(alpha = 0.24f)
    } else {
        Color.Black.copy(alpha = 0.56f)
    }
    val tileSurface = if (Uls.metrics.glassBlur) {
        Uls.colors.fill
    } else {
        Uls.colors.surface2
    }

    // o «voltar» do Android fecha o menu em vez de sair do ecrã
    BackHandler(enabled = visible, onBack = onDismiss)
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(180)), exit = fadeOut(tween(180))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(scrimColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
                initialScale = 0.14f,
                transformOrigin = TransformOrigin(0.90f, 0.96f)
            ) + fadeIn(tween(140)),
            exit = scaleOut(
                animationSpec = tween(180),
                targetScale = 0.14f,
                transformOrigin = TransformOrigin(0.90f, 0.96f)
            ) + fadeOut(tween(140)),
        ) {
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(16.dp)
                    .padding(bottom = 8.dp)
                    .fillMaxWidth()
                    .glass(UlsShapes.sheet, strong = true, corner = 32.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                plusActions.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { action ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(96.dp)
                                    .clip(UlsShapes.row)
                                    .background(tileSurface)
                                    .pressable(onClick = { onAction(action) }, pressedScale = 0.95f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Uls.colors.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(painterResource(action.icon), contentDescription = null, tint = Uls.colors.ink, modifier = Modifier.size(24.dp))
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    action.label,
                                    style = Uls.type.foot,
                                    color = Uls.colors.ink,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                SecondaryButton(text = "Fechar", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
