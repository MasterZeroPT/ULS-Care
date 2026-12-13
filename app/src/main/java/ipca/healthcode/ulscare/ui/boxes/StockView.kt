package ipca.healthcode.ulscare.ui.boxes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.GlassIconButton
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.MyTopBar
import ipca.healthcode.ulscare.ui.components.SectionHeaderWithLink
import ipca.healthcode.ulscare.ui.components.StockDial
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun StockView(
    onBack : () -> Unit,
    onSummary : () -> Unit,
    onSearch : () -> Unit = {},
    onMedicationDetail : (String) -> Unit = {},
    bottomPadding : Dp = 0.dp,
) {
    val viewModel : StockViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    StockContent(
        uiState = uiState,
        onBack = onBack,
        onSummary = onSummary,
        onSearch = onSearch,
        onMedicationDetail = onMedicationDetail,
        onAdjustStock = viewModel::adjustStock,
        bottomPadding = bottomPadding,
    )
}

@Composable
fun StockContent(
    uiState : StockViewState,
    onBack : () -> Unit = {},
    onSummary : () -> Unit = {},
    onSearch : () -> Unit = {},
    onMedicationDetail : (String) -> Unit = {},
    onAdjustStock : (String, Int) -> Unit = { _, _ -> },
    bottomPadding : Dp = 0.dp,
) {
    val colors = Uls.colors
    var editing by rememberSaveable { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .profileWash()
            .verticalScroll(scrollState)
    ) {
        MyTopBar(
            title = "",
            onBack = onBack,
            actions = {
                GlassIconButton(
                    icon = R.drawable.ph_magnifying_glass_bold,
                    contentDescription = "Pesquisar",
                    onClick = onSearch,
                    size = 44.dp,
                    iconSize = 18.dp,
                )
            }
        )

        Column(Modifier.padding(horizontal = Uls.metrics.screenPadding)) {
            Text(
                "Quanto tenho em casa",
                style = Uls.type.largeTitle,
                color = colors.ink,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Contagem feita por si",
                style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink2
            )
        }

        if (uiState.items.isEmpty()) {
            Spacer(Modifier.height(20.dp))
            EmptyState(
                icon = R.drawable.ph_package_fill,
                title = "Sem caixas ativas",
                text = "Adicione uma caixa para acompanhar os dias de medicação em casa.",
                modifier = Modifier.padding(horizontal = Uls.metrics.screenPadding)
            )
            Spacer(Modifier.height(bottomPadding + 24.dp))
            return
        }

        Spacer(Modifier.height(4.dp))
        StockDial(days = uiState.minDays)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Uls.metrics.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Dias de medicação em casa", style = Uls.type.headline, color = colors.ink)
            if (uiState.limitingName.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "A ${uiState.limitingName} é a primeira a acabar",
                    style = Uls.type.sub,
                    color = colors.ink2
                )
            }
            Spacer(Modifier.height(14.dp))
            val isLow = uiState.minDays <= 7
            GlassPill(
                text = "Chega até ${uiState.untilDateLabel}",
                icon = if (isLow) R.drawable.ph_warning_fill else R.drawable.ph_check_bold,
                iconTint = if (isLow) colors.orange else colors.green,
                compact = true,
                onClick = { editing = !editing }
            )
        }

        Column(Modifier.padding(horizontal = Uls.metrics.screenPadding)) {
            Spacer(Modifier.height(22.dp))
            UlsCard(shape = SquircleShape(22.dp), contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Leve a lista à farmácia", style = Uls.type.headline, color = colors.ink)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Mostre o que precisa de comprar e não fique sem medicação.",
                            style = Uls.type.sub,
                            color = colors.ink2
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .height(31.dp)
                                .clip(Capsule)
                                .background(colors.ink)
                                .pressable(onClick = onSummary, pressedScale = 0.965f)
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Ver",
                                style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                                color = if (colors.isDark) colors.well else colors.surface
                            )
                        }
                    }
                    MedBoxArt(
                        bandColor = uiState.items.firstOrNull()?.let { Color(it.medication.colorHex) } ?: colors.accent,
                        strength = uiState.items.firstOrNull()?.medication?.strength.orEmpty(),
                        width = 74.dp,
                        height = 84.dp,
                        modifier = Modifier
                            .rotate(-8f)
                            .dropShadow(
                                shape = SquircleShape(14.dp),
                                shadow = Shadow(
                                    radius = 14.dp,
                                    color = Color.Black.copy(alpha = 0.14f),
                                    offset = DpOffset(0.dp, 8.dp),
                                )
                            )
                    )
                }
            }

            SectionHeaderWithLink(
                title = "Caixas em casa",
                linkLabel = if (editing) "Feito" else "Editar",
                onLinkClick = { editing = !editing }
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.items.forEach { item ->
                    StockMedicationCard(
                        item = item,
                        editing = editing,
                        onClick = if (!editing) ({ onMedicationDetail(item.medication.id) }) else null,
                        onAdjust = { delta -> onAdjustStock(item.medication.id, delta) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "Os dias contam-se pelo que tem em casa e pela dose de cada dia.",
                style = Uls.type.foot,
                color = colors.ink3,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(bottomPadding + 24.dp))
        }
    }
}

@Composable
private fun StockMedicationCard(
    item : StockItemUi,
    editing : Boolean,
    onClick : (() -> Unit)?,
    onAdjust : (Int) -> Unit,
) {
    val colors = Uls.colors
    val med = item.medication
    val statusColor = when {
        item.daysLeft == null -> colors.ink3
        item.isLow -> colors.orange
        else -> colors.green
    }
    val statusIcon = when {
        item.daysLeft == null -> R.drawable.ph_info_fill
        item.isLow -> R.drawable.ph_warning_fill
        else -> R.drawable.ph_check_bold
    }
    val daysLabel = when {
        item.daysLeft == null -> "Só se precisar"
        item.isLow && item.endsDateLabel != null -> "Acaba a ${item.endsDateLabel}"
        else -> "${item.daysLeft} dias"
    }

    UlsCard(onClick = onClick, shape = SquircleShape(20.dp), contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    med.activeIngredient.ifBlank { med.name },
                    style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier.size(18.dp).clip(CircleShape).background(statusColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(statusIcon), contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(11.dp))
                    }
                    Text(daysLabel, style = Uls.type.sub, color = colors.ink)
                    Text("•", style = Uls.type.sub, color = colors.ink3)
                    Text("${med.stockQty} comp.", style = Uls.type.sub, color = colors.ink2)
                }

                if (editing) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .height(31.dp)
                                .clip(Capsule)
                                .background(colors.btnSecondaryBg),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 31.dp)
                                    .clip(Capsule)
                                    .pressable(onClick = { onAdjust(-1) }, haptic = HapticFeedbackType.SegmentTick),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("−", style = Uls.type.headline, color = colors.ink)
                            }
                            Text(
                                "${med.stockQty}",
                                style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.ink,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.widthIn(min = 34.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 31.dp)
                                    .clip(Capsule)
                                    .pressable(onClick = { onAdjust(1) }, haptic = HapticFeedbackType.SegmentTick),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", style = Uls.type.headline, color = colors.ink)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .height(31.dp)
                                .clip(Capsule)
                                .background(colors.btnSecondaryBg)
                                .pressable(onClick = { onAdjust(20) }, haptic = HapticFeedbackType.Confirm)
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+ Caixa nova", style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold), color = colors.ink)
                        }
                    }
                }
            }

            if (!editing) {
                StockSparkline(daysLeft = item.daysLeft, isLow = item.isLow)
            }
        }
    }
}

@Composable
private fun StockSparkline(daysLeft : Int?, isLow : Boolean) {
    val colors = Uls.colors
    Canvas(Modifier.size(width = 80.dp, height = 34.dp)) {
        val baseY = 30.dp.toPx()
        drawLine(color = colors.sep, start = Offset(2.dp.toPx(), baseY), end = Offset(78.dp.toPx(), baseY), strokeWidth = 1.dp.toPx())
        if (daysLeft == null) {
            val y = 14.dp.toPx()
            drawLine(color = colors.ink3, start = Offset(4.dp.toPx(), y), end = Offset(70.dp.toPx(), y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color = colors.ink, radius = 3.5.dp.toPx(), center = Offset(72.dp.toPx(), y))
        } else {
            val yEnd = (6f + (22f - daysLeft.coerceAtMost(22)) * 0.9f).dp.toPx()
            val yStart = 6.dp.toPx()
            val path = Path().apply {
                moveTo(4.dp.toPx(), yStart)
                lineTo(26.dp.toPx(), yStart + (yEnd - yStart) * 0.35f)
                lineTo(48.dp.toPx(), yStart + (yEnd - yStart) * 0.7f)
                lineTo(70.dp.toPx(), yEnd)
            }
            drawPath(path, color = colors.ink3, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(color = if (isLow) colors.orange else colors.ink, radius = 3.5.dp.toPx(), center = Offset(72.dp.toPx(), yEnd))
        }
    }
}

@UlsLightDarkPreview
@Composable
fun StockViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        StockContent(
            uiState = StockViewState(
                minDays = 6,
                limitingName = "Metformina",
                untilDateLabel = "26 nov",
                items = listOf(
                    StockItemUi(PreviewFixtures.medications[0], daysLeft = 6, endsDateLabel = "26 nov", isLow = true),
                    StockItemUi(PreviewFixtures.medications[1], daysLeft = 26, endsDateLabel = "16 dez", isLow = false),
                    StockItemUi(PreviewFixtures.medications[2], daysLeft = null, endsDateLabel = null, isLow = false),
                ),
            ),
            bottomPadding = 120.dp,
        )
    }
}
