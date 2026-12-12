package ipca.healthcode.ulscare.ui.guides

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.TrafficLightCard
import ipca.healthcode.ulscare.ui.components.TrafficLightItem
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun GuideDetailView(
    guideId : String,
    onBack : () -> Unit,
) {
    val viewModel : GuideDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val colors = Uls.colors

    LaunchedEffect(guideId) {
        viewModel.loadInitialGuide(guideId)
    }

    val guide = uiState.currentGuide
    val sections = guide?.sections.orEmpty()
    val selectedIdx = uiState.selectedSectionIndex.coerceIn(0, (sections.size - 1).coerceAtLeast(0))
    val activeSection = sections.getOrNull(selectedIdx)

    FormScaffold(title = "Explicar a medicação", onBack = onBack) {
        Text(
            "Só a partir do folheto oficial",
            style = Uls.type.sub,
            color = colors.ink2
        )
        Spacer(Modifier.height(14.dp))

        val tabs = listOf(
            "metformina" to "Metformina",
            "losartan" to "Losartan",
            "teas" to "Chás",
            "surgery" to "Cirurgia",
            "discharge" to "Alta",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(Capsule)
                .background(colors.fill)
                .horizontalScroll(rememberScrollState())
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (id, label) ->
                val selected = uiState.selectedGuideId == id
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(Capsule)
                        .background(if (selected) colors.surface else Color.Transparent)
                        .pressable(onClick = { viewModel.selectGuide(id) }, role = Role.Tab)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = if (selected) Uls.type.sub.copy(fontWeight = FontWeight.SemiBold) else Uls.type.sub,
                        color = if (selected) colors.ink else colors.ink2,
                        maxLines = 1
                    )
                }
            }
        }

        if (guide != null) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = guide.title,
                style = Uls.type.title,
                color = colors.ink
            )

            if (guide.id == "teas") {
                Spacer(Modifier.height(14.dp))
                TrafficLightCard(
                    items = listOf(
                        TrafficLightItem(
                            title = "Seguros (sem problema habitual)",
                            body = "Camomila, erva-cidreira, tília. Não interferem com os medicamentos e ajudam a descansar.",
                            level = TrafficLightItem.Level.GREEN
                        ),
                        TrafficLightItem(
                            title = "Moderação e com intervalo",
                            body = "Café, chá verde, chá preto. Deixe pelo menos 30 a 60 minutos entre a toma do medicamento e a bebida.",
                            level = TrafficLightItem.Level.AMBER
                        ),
                        TrafficLightItem(
                            title = "Evitar sem falar com o médico",
                            body = "Hipericão (erva-de-são-joão), cavalinha, sene e sumo de toranja. Podem anular ou aumentar perigosamente o efeito da medicação.",
                            level = TrafficLightItem.Level.RED
                        ),
                    )
                )
            }

            if (sections.isNotEmpty()) {
                SectionHeader("Qual é a sua dúvida?")
                GroupedList {
                    sections.forEachIndexed { index, section ->
                        if (index > 0) RowDivider()
                        val isSelected = index == selectedIdx
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .pressable(onClick = { viewModel.selectSection(index) })
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = section.question,
                                style = if (isSelected) Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold) else Uls.type.body,
                                color = if (isSelected) colors.accent else colors.ink,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    painter = painterResource(R.drawable.ph_check_bold),
                                    contentDescription = "Selecionada",
                                    tint = colors.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (activeSection != null) {
                Spacer(Modifier.height(16.dp))
                UlsCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EM PALAVRAS SIMPLES",
                            style = Uls.type.caption,
                            color = colors.accent
                        )
                        FixedTextSize {
                            GlassPill(
                                text = "Ouvir",
                                icon = R.drawable.ph_speaker_high_fill,
                                onClick = {
                                    Speaker.speak("${activeSection.plain}. ${activeSection.tip}")
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = activeSection.plain,
                        style = Uls.type.body.copy(fontSize = 18.sp, lineHeight = 25.sp),
                        color = colors.ink
                    )
                    Spacer(Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(UlsShapes.small)
                            .background(colors.surface2)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = activeSection.tip,
                            style = Uls.type.sub,
                            color = colors.ink2
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                UlsCard(
                    onClick = viewModel::toggleOfficialText,
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ver texto oficial do folheto",
                            style = Uls.type.bodyStrong,
                            color = colors.ink
                        )
                        Icon(
                            painter = painterResource(
                                if (uiState.showOfficialText) R.drawable.ph_caret_down_bold
                                else R.drawable.ph_caret_right_bold
                            ),
                            contentDescription = null,
                            tint = colors.ink2,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    AnimatedVisibility(visible = uiState.showOfficialText) {
                        Column(Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "«${activeSection.excerpt}»",
                                style = Uls.type.sub,
                                color = colors.ink2
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = guide.subtitle,
                                style = Uls.type.foot,
                                color = colors.ink3
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                SecondaryButton(
                    text = "Guardar dúvida para a consulta",
                    icon = R.drawable.ph_question_fill,
                    onClick = viewModel::saveCurrentQuestion,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.savedMessage != null) {
                    Spacer(Modifier.height(10.dp))
                    NoticeBox(text = uiState.savedMessage!!, isError = false)
                }
            }
        }
    }
}
