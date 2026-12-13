package ipca.healthcode.ulscare.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import kotlinx.coroutines.delay

enum class AskContext {
    TODAY,
    BOXES,
    BOX_DETAIL,
    STOCK,
    APPOINTMENTS,
    GUIDES,
    INTAKE_OR_NOT_TAKEN,
    SURGERY_OR_POST_DISCHARGE,
    SENIOR,
}

// Frases contextuais da barra IA por ecrã (1.ª fixa igual ao mockup, sem dados pessoais).
fun askHintsFor(context : AskContext, medicationName : String? = null) : List<String> = when (context) {
    AskContext.TODAY -> listOf(
        "Pergunte sobre os seus medicamentos",
        "Posso tomar isto com o jantar?",
        "E se me esquecer de uma toma?",
    )
    AskContext.BOXES -> listOf(
        "Pergunte sobre esta caixa",
        "Tenho duas caixas iguais, e agora?",
        "Para que serve este medicamento?",
    )
    AskContext.BOX_DETAIL -> {
        val clean = medicationName?.takeIf { it.isNotBlank() }
        if (clean != null) {
            listOf("Pergunte sobre $clean", "Posso tomar $clean em jejum?")
        } else {
            listOf("Pergunte sobre este medicamento", "Posso tomar este medicamento em jejum?")
        }
    }
    AskContext.STOCK -> listOf(
        "Quando devo comprar mais?",
        "Quanto dura esta caixa?",
    )
    AskContext.APPOINTMENTS -> listOf(
        "O que devo perguntar ao médico?",
        "Ajude-me a preparar a consulta",
    )
    AskContext.GUIDES -> listOf(
        "Explique-me isto em palavras simples",
        "Procure nos guias da ULS-BE",
    )
    AskContext.INTAKE_OR_NOT_TAKEN -> listOf("Esqueci-me de uma toma, o que faço?")
    AskContext.SURGERY_OR_POST_DISCHARGE -> listOf(
        "O que devo fazer antes da cirurgia?",
        "Quando devo ligar para o SNS 24?",
    )
    AskContext.SENIOR -> listOf("Fale comigo, eu ouço")
}

@Stable
class DockCollapseState {
    var collapsed by mutableStateOf(false)
        private set

    var isScrolling by mutableStateOf(false)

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
        snapshotFlow { scrollState.value to scrollState.isScrollInProgress }.collect { (cur, scrolling) ->
            controller.isScrolling = scrolling
            controller.update(cur, prev)
            prev = cur
        }
    }
}

// Holder não-reativo para guardar as coordenadas do botão «+» sem causar recomposição por frame
// enquanto a Doca entra/sai durante transições do NavHost.
class BoundsRef(var value : Rect = Rect.Zero)

// Doca do mockup: barra IA com frases contextuais rotativas e orb,
// separadores em vidro e botão «+» que morfa para o menu rápido.
@Composable
fun Dock(
    tabs : List<Tab>,
    current : Tab?,
    onTab : (Tab) -> Unit,
    showQuestion : Boolean,
    questionHints : List<String>,
    onQuestion : () -> Unit,
    showPlus : Boolean,
    onPlus : () -> Unit,
    modifier : Modifier = Modifier,
    showMic : Boolean = false,
    questionCollapsed : Boolean = false,
    isScrolling : Boolean = false,
    plusOpen : Boolean = false,
    onPlusBounds : (Rect) -> Unit = {},
) = FixedTextSize {
    val plusIconAlphaState = animateFloatAsState(
        targetValue = if (plusOpen) 0f else 1f,
        animationSpec = tween(140),
        label = "plusAlpha"
    )
    val plusIconRotState = animateFloatAsState(
        targetValue = if (plusOpen) 45f else 0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f),
        label = "plusRot"
    )
    val colors = Uls.colors
    val backdropFade = if (showMic) {
        // Sénior (letra grande): fade mais denso atrás da Doca para legibilidade máxima.
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.12f to colors.bg.copy(alpha = 0.84f),
            0.36f to colors.bg.copy(alpha = 0.97f),
            0.55f to colors.bg,
            1f to colors.bg,
        )
    } else {
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.22f to colors.bg.copy(alpha = 0.65f),
            0.55f to colors.bg.copy(alpha = 0.95f),
            0.75f to colors.bg,
            1f to colors.bg,
        )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backdropFade)
            .padding(top = 18.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showQuestion) {
            QuestionField(
                hints = questionHints,
                showMic = showMic,
                collapsed = questionCollapsed,
                isScrolling = isScrolling,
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
                    iconSize = 26.dp,
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            onPlusBounds(coords.boundsInRoot())
                        }
                        .graphicsLayer {
                            alpha = plusIconAlphaState.value
                            rotationZ = plusIconRotState.value
                        }
                )
            }
        }
    }
}

@Composable
private fun QuestionField(
    hints : List<String>,
    showMic : Boolean,
    collapsed : Boolean,
    isScrolling : Boolean,
    onClick : () -> Unit,
) {
    val colors = Uls.colors
    val reduceMotion = Uls.metrics.reduceMotion
    var hintIdx by remember(hints) { mutableIntStateOf(0) }
    LaunchedEffect(hints, collapsed, isScrolling, reduceMotion) {
        if (hints.size > 1 && !collapsed && !isScrolling && !reduceMotion) {
            while (true) {
                delay(7000L)
                hintIdx = (hintIdx + 1) % hints.size
            }
        }
    }
    val currentHint = hints.getOrElse(hintIdx) { hints.firstOrNull().orEmpty() }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val targetWidth = if (collapsed) 46.dp else maxWidth
        val width by animateDpAsState(
            targetValue = targetWidth,
            animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.84f, stiffness = 420f),
            label = "questionWidth"
        )
        val textAlpha by animateFloatAsState(
            targetValue = if (collapsed) 0f else 1f,
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else 160),
            label = "questionTextAlpha"
        )

        Row(
            modifier = Modifier
                .width(width)
                .height(48.dp)
                .glass(Capsule)
                .clip(Capsule)
                .pressable(onClick = onClick, pressedScale = 0.965f)
                .padding(horizontal = 6.dp)
                .semantics { contentDescription = currentHint },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mascot(size = 34.dp)
            if (width > 80.dp) {
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f).alpha(textAlpha)) {
                    AnimatedContent(
                        targetState = currentHint,
                        transitionSpec = {
                            if (reduceMotion) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                (fadeIn(tween(220)) + slideInVertically(tween(220)) { 12 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutVertically(tween(180)) { -12 })
                            }
                        },
                        label = "askHintSwap"
                    ) { txt ->
                        Text(
                            txt,
                            style = Uls.type.body.copy(fontSize = 17.sp, fontWeight = FontWeight.Medium),
                            color = colors.dockHint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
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
        val offset = animateDpAsState(
            targetValue = tabWidth * index,
            animationSpec = if (Uls.metrics.reduceMotion) tween(0) else spring(dampingRatio = 0.82f, stiffness = 500f),
            label = "tab"
        )
        if (current != null) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(offset.value.roundToPx(), 0) }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(Capsule)
                    .background(colors.dockPillBg)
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
                        .pressable(
                            onClick = { onTab(tab) },
                            role = Role.Tab,
                            pressedScale = 0.92f,
                            haptic = HapticFeedbackType.SegmentTick
                        )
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

// Menu «+» (3 × 3): morfa a partir das coordenadas reais do botão «+» com cascata e háptica.
@Composable
fun PlusMenu(
    visible : Boolean,
    onDismiss : () -> Unit,
    onAction : (PlusAction) -> Unit,
    plusBoundsProvider : () -> Rect = { Rect.Zero },
) {
    val haptics = LocalHapticFeedback.current
    val reduceMotion = Uls.metrics.reduceMotion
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
    var rootWidthPx by remember { mutableFloatStateOf(0f) }
    val origin = remember(visible, rootWidthPx) {
        val bounds = plusBoundsProvider()
        if (bounds != Rect.Zero && rootWidthPx > 0f) {
            TransformOrigin(
                pivotFractionX = (bounds.center.x / rootWidthPx).coerceIn(0.10f, 0.96f),
                pivotFractionY = 0.94f,
            )
        } else {
            TransformOrigin(0.90f, 0.96f)
        }
    }

    LaunchedEffect(visible) {
        if (visible) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // o «voltar» do Android fecha o menu em vez de sair do ecrã
    BackHandler(enabled = visible, onBack = onDismiss)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reduceMotion) 0 else 180)),
        exit = fadeOut(tween(if (reduceMotion) 0 else 180))
    ) {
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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                val w = coords.size.width.toFloat()
                if (w > 0f && w != rootWidthPx) rootWidthPx = w
            },
        contentAlignment = Alignment.BottomEnd
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = if (reduceMotion) fadeIn(tween(0)) else scaleIn(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
                initialScale = 0.16f,
                transformOrigin = origin
            ) + fadeIn(tween(140)),
            exit = if (reduceMotion) fadeOut(tween(0)) else scaleOut(
                animationSpec = tween(180),
                targetScale = 0.16f,
                transformOrigin = origin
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
                plusActions.chunked(3).forEachIndexed { rowIdx, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEachIndexed { colIdx, action ->
                            val idx = rowIdx * 3 + colIdx
                            val tileAlphaState = animateFloatAsState(
                                targetValue = if (visible) 1f else 0f,
                                animationSpec = tween(
                                    durationMillis = if (reduceMotion) 0 else 200,
                                    delayMillis = if (visible && !reduceMotion) idx * 18 else 0
                                ),
                                label = "tileAlpha$idx"
                            )
                            val tileShiftState = animateDpAsState(
                                targetValue = if (visible) 0.dp else 8.dp,
                                animationSpec = tween(
                                    durationMillis = if (reduceMotion) 0 else 220,
                                    delayMillis = if (visible && !reduceMotion) idx * 18 else 0
                                ),
                                label = "tileShift$idx"
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(96.dp)
                                    .graphicsLayer {
                                        alpha = tileAlphaState.value
                                        translationY = tileShiftState.value.toPx()
                                    }
                                    .clip(UlsShapes.row)
                                    .background(tileSurface)
                                    .pressable(
                                        onClick = { onAction(action) },
                                        pressedScale = 0.95f,
                                        haptic = HapticFeedbackType.Confirm
                                    ),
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

@Preview(name = "Doca Adulto", showBackground = true, widthDp = 402)
@Composable
fun DockAdultPreview() {
    ULSCareTheme {
        Dock(
            tabs = Profile.ADULTO.tabs,
            current = Tab.TODAY,
            onTab = {},
            showQuestion = true,
            questionHints = askHintsFor(AskContext.TODAY),
            onQuestion = {},
            showPlus = true,
            onPlus = {},
        )
    }
}

@Preview(name = "Menu +", showBackground = true, widthDp = 402, heightDp = 640)
@Composable
fun PlusMenuPreview() {
    ULSCareTheme {
        PlusMenu(visible = true, onDismiss = {}, onAction = {})
    }
}
