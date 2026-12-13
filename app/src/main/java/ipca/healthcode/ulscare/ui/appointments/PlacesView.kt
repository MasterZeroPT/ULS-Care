package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SegmentedPicker
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun PlacesView(
    onBack : () -> Unit,
) {
    val viewModel : PlacesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    PlacesContent(
        uiState = uiState,
        onBack = onBack,
        onTogglePlace = viewModel::togglePlace,
        onOpenAdd = viewModel::openAdd,
        onCancelAdd = viewModel::cancelAdd,
        onNewNameChange = viewModel::updateNewName,
        onNewTriggerChange = viewModel::updateNewTrigger,
        onNewRadiusChange = viewModel::updateNewRadius,
        onNewRuleChange = viewModel::updateNewRule,
        onSaveNewPlace = viewModel::saveNewPlace,
    )
}

@Composable
fun PlacesContent(
    uiState : PlacesViewState,
    onBack : () -> Unit = {},
    onTogglePlace : (String) -> Unit = {},
    onOpenAdd : () -> Unit = {},
    onCancelAdd : () -> Unit = {},
    onNewNameChange : (String) -> Unit = {},
    onNewTriggerChange : (String) -> Unit = {},
    onNewRadiusChange : (String) -> Unit = {},
    onNewRuleChange : (String) -> Unit = {},
    onSaveNewPlace : () -> Unit = {},
) {
    val colors = Uls.colors

    FormScaffold(title = "Lugares", onBack = onBack) {
        Text(
            "Avisos ao chegar ou ao sair",
            style = Uls.type.sub,
            color = colors.ink2
        )
        Spacer(Modifier.height(14.dp))

        PlacesMapCard()

        Spacer(Modifier.height(18.dp))
        Text("Lugares guardados", style = Uls.type.headline, color = colors.ink)
        Spacer(Modifier.height(10.dp))

        GroupedList {
            uiState.places.forEachIndexed { index, item ->
                if (index > 0) RowDivider(startIndent = 64.dp)
                val place = item.place
                val iconRes = when (place.id) {
                    "farmacia" -> R.drawable.ph_pill_fill
                    "casa" -> R.drawable.ph_house_fill
                    "usf" -> R.drawable.ph_calendar_dots_fill
                    else -> R.drawable.ph_map_pin_fill
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 68.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(UlsShapes.small)
                            .background(colors.accentTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(iconRes),
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = place.name,
                                style = Uls.type.headline,
                                color = if (item.active) colors.ink else colors.ink2
                            )
                            BadgePill(
                                text = place.radius,
                                color = colors.ink2,
                                background = colors.fill
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${place.trigger}: ${place.rule}",
                            style = Uls.type.sub,
                            color = colors.ink2
                        )
                    }
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(Capsule)
                            .background(if (item.active) colors.green else colors.fill)
                            .pressable(
                                onClick = { onTogglePlace(place.id) },
                                role = Role.Switch
                            )
                            .semantics {
                                contentDescription = if (item.active) {
                                    "Pausar aviso em ${place.name}"
                                } else {
                                    "Ativar aviso em ${place.name}"
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (item.active) colors.onAccent else colors.ink3)
                        )
                        Text(
                            text = if (item.active) "Ativo" else "Pausa",
                            style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold),
                            color = if (item.active) colors.onAccent else colors.ink2
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        if (!uiState.isAdding) {
            SecondaryButton(
                text = "Adicionar lugar",
                icon = R.drawable.ph_plus_bold,
                onClick = onOpenAdd,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            UlsCard(contentPadding = 16.dp) {
                Text("Novo lugar", style = Uls.type.headline, color = colors.ink)
                Spacer(Modifier.height(12.dp))
                UlsTextField(
                    label = "Nome do lugar",
                    value = uiState.newName,
                    onValueChange = onNewNameChange,
                    placeholder = "Ex.: Hospital Santa Maria Maior"
                )
                Spacer(Modifier.height(12.dp))
                Text("Quando avisar", style = Uls.type.bodyStrong, color = colors.ink)
                Spacer(Modifier.height(8.dp))
                SegmentedPicker(
                    options = listOf("Ao chegar", "Ao sair"),
                    selected = uiState.newTrigger,
                    label = { it },
                    onSelect = onNewTriggerChange
                )
                Spacer(Modifier.height(12.dp))
                UlsTextField(
                    label = "Raio",
                    value = uiState.newRadius,
                    onValueChange = onNewRadiusChange,
                    placeholder = "150 m"
                )
                Spacer(Modifier.height(12.dp))
                UlsTextField(
                    label = "Aviso a mostrar",
                    value = uiState.newRule,
                    onValueChange = onNewRuleChange,
                    placeholder = "Ex.: Mostrar resumo da consulta"
                )
                uiState.error?.let { err ->
                    Spacer(Modifier.height(10.dp))
                    NoticeBox(text = err, isError = true)
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = "Guardar lugar",
                    icon = R.drawable.ph_check_bold,
                    onClick = onSaveNewPlace
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Cancelar",
                    onClick = onCancelAdd,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        NoticeBox(
            text = "Privacidade local: A localização é verificada apenas neste telemóvel para disparar os avisos na hora certa.",
            isError = false
        )
    }
}

@Composable
private fun PlacesMapCard() {
    val colors = Uls.colors
    val mapBg = colors.mapBg
    val roadColor = colors.mapRoad
    val markerInk = Color.White

    UlsCard(contentPadding = 0.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .background(mapBg)
                .semantics {
                    contentDescription = "Mapa esquemático de Barcelos com zonas de aviso: Casa, Farmácia Central e USF Barcelos Saúde"
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val roadWidth = 12.dp.toPx()

                // Ruas esquemáticas
                drawLine(roadColor, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = roadWidth)
                drawLine(roadColor, Offset(0f, h * 0.72f), Offset(w, h * 0.72f), strokeWidth = roadWidth)
                drawLine(roadColor, Offset(w * 0.29f, 0f), Offset(w * 0.29f, h), strokeWidth = roadWidth)
                drawLine(roadColor, Offset(w * 0.70f, 0f), Offset(w * 0.70f, h), strokeWidth = roadWidth)
                drawLine(roadColor, Offset(w * 0.29f, h * 0.35f), Offset(w * 0.70f, h * 0.72f), strokeWidth = 8.dp.toPx())

                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                // Zona Casa
                val casaCenter = Offset(w * 0.28f, h * 0.62f)
                val casaR = 34.dp.toPx()
                drawCircle(colors.green.copy(alpha = 0.14f), radius = casaR, center = casaCenter)
                drawCircle(colors.green, radius = casaR, center = casaCenter, style = Stroke(width = 1.8.dp.toPx(), pathEffect = dash))
                drawCircle(colors.accent, radius = 15.dp.toPx(), center = casaCenter)
                val hs = 6.dp.toPx()
                val housePath = Path().apply {
                    moveTo(casaCenter.x - hs, casaCenter.y + 1.dp.toPx())
                    lineTo(casaCenter.x, casaCenter.y - hs)
                    lineTo(casaCenter.x + hs, casaCenter.y + 1.dp.toPx())
                    lineTo(casaCenter.x + hs * 0.7f, casaCenter.y + 1.dp.toPx())
                    lineTo(casaCenter.x + hs * 0.7f, casaCenter.y + hs)
                    lineTo(casaCenter.x - hs * 0.7f, casaCenter.y + hs)
                    lineTo(casaCenter.x - hs * 0.7f, casaCenter.y + 1.dp.toPx())
                    close()
                }
                drawPath(housePath, markerInk)

                // Zona Farmácia Central
                val farmCenter = Offset(w * 0.68f, h * 0.37f)
                val farmR = 40.dp.toPx()
                drawCircle(colors.blue.copy(alpha = 0.16f), radius = farmR, center = farmCenter)
                drawCircle(colors.blue, radius = farmR, center = farmCenter, style = Stroke(width = 1.8.dp.toPx(), pathEffect = dash))
                drawCircle(colors.blue, radius = 15.dp.toPx(), center = farmCenter)
                rotate(degrees = -35f, pivot = farmCenter) {
                    val pw = 12.dp.toPx()
                    val ph = 6.dp.toPx()
                    drawRoundRect(
                        color = markerInk,
                        topLeft = Offset(farmCenter.x - pw / 2f, farmCenter.y - ph / 2f),
                        size = Size(pw, ph),
                        cornerRadius = CornerRadius(ph / 2f, ph / 2f)
                    )
                }

                // Zona USF Barcelos Saúde
                val usfCenter = Offset(w * 0.82f, h * 0.76f)
                val usfR = 24.dp.toPx()
                drawCircle(colors.orange.copy(alpha = 0.16f), radius = usfR, center = usfCenter)
                drawCircle(colors.accent, radius = usfR, center = usfCenter, style = Stroke(width = 1.6.dp.toPx(), pathEffect = dash))
                drawCircle(colors.orange, radius = 13.dp.toPx(), center = usfCenter)

                // Cruz USF
                val cross = 5.dp.toPx()
                drawLine(markerInk, Offset(usfCenter.x - cross, usfCenter.y), Offset(usfCenter.x + cross, usfCenter.y), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(markerInk, Offset(usfCenter.x, usfCenter.y - cross), Offset(usfCenter.x, usfCenter.y + cross), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
            }

            // Ícones dentro dos marcadores Casa e Farmácia
            Box(Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(Capsule)
                        .background(colors.surface.copy(alpha = 0.92f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        "Mapa · Barcelos",
                        style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink
                    )
                }
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun PlacesViewPreview() {
    ULSCareTheme {
        PlacesContent(
            uiState = PlacesViewState(
                places = PreviewFixtures.carePlaces.mapIndexed { idx, place ->
                    PlaceItemState(place = place, active = idx != 2)
                }
            )
        )
    }
}
