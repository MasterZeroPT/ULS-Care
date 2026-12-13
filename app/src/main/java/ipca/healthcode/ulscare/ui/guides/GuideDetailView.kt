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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SegmentedPillBar
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.TrafficLightCard
import ipca.healthcode.ulscare.ui.components.TrafficLightItem
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun GuideDetailView(
    guideId : String,
    onBack : () -> Unit,
) {
    val viewModel : GuideDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(guideId) {
        viewModel.loadInitialGuide(guideId)
    }

    GuideDetailContent(
        uiState = uiState,
        onBack = onBack,
        onSelectGuide = viewModel::selectGuide,
        onSelectSection = viewModel::selectSection,
        onSaveCurrentQuestion = viewModel::saveCurrentQuestion,
        onToggleOfficialText = viewModel::toggleOfficialText,
    )
}

@Composable
fun GuideDetailContent(
    uiState : GuideDetailViewState,
    onBack : () -> Unit = {},
    onSelectGuide : (String) -> Unit = {},
    onSelectSection : (Int) -> Unit = {},
    onSaveCurrentQuestion : () -> Unit = {},
    onToggleOfficialText : () -> Unit = {},
) {
    val colors = Uls.colors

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
            "paracetamol" to "Paracetamol",
            "teas" to "Chás",
            "surgery" to "Cirurgia",
            "discharge" to "Alta",
        )
        SegmentedPillBar(
            options = tabs,
            selected = tabs.firstOrNull { it.first == uiState.selectedGuideId } ?: tabs.first(),
            label = { it.second },
            onSelect = { onSelectGuide(it.first) },
        )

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
                                .pressable(
                                    onClick = { onSelectSection(index) },
                                    haptic = if (isSelected) null else HapticFeedbackType.SegmentTick,
                                )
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
                        SpeakPill(
                            speechText = "${activeSection.plain}. ${activeSection.tip}",
                            compact = true,
                        )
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
                    Spacer(Modifier.height(14.dp))
                    RowDivider(startIndent = 0.dp)
                    Spacer(Modifier.height(12.dp))
                    val saved = uiState.isCurrentQuestionSaved
                    val actionBg = if (saved) colors.greenTint else colors.btnSecondaryBg
                    val actionFg = if (saved) colors.green else colors.btnSecondaryFg
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(UlsShapes.small)
                            .background(actionBg)
                            .then(
                                if (!saved) {
                                    Modifier.pressable(
                                        onClick = onSaveCurrentQuestion,
                                        role = Role.Button,
                                        haptic = HapticFeedbackType.Confirm,
                                    )
                                } else Modifier
                            )
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                if (saved) R.drawable.ph_check_bold else R.drawable.ph_question_fill
                            ),
                            contentDescription = null,
                            tint = actionFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (saved) {
                                "Guardada para a próxima consulta"
                            } else {
                                "Não percebi mesmo assim · Guardar para a consulta"
                            },
                            style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                            color = actionFg,
                            maxLines = 2,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    uiState.errorMessage?.let { msg ->
                        Spacer(Modifier.height(10.dp))
                        NoticeBox(text = msg, isError = true)
                    }
                }

                Spacer(Modifier.height(12.dp))
                UlsCard(
                    onClick = onToggleOfficialText,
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
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun GuideDetailViewPreview() {
    ULSCareTheme {
        GuideDetailContent(
            uiState = GuideDetailViewState(
                guides = PreviewFixtures.guides,
                selectedGuideId = "metformina",
                selectedSectionIndex = 0,
                showOfficialText = true,
            )
        )
    }
}
