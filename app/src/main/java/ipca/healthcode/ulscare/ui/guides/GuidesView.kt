package ipca.healthcode.ulscare.ui.guides

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun GuidesView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onGuideDetail : (String) -> Unit,
    onSurgery : () -> Unit,
    onFalls : () -> Unit,
    onPrepare : () -> Unit,
) {
    val viewModel : GuidesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    GuidesContent(
        uiState = uiState,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
        onGuideDetail = onGuideDetail,
        onSurgery = onSurgery,
        onFalls = onFalls,
        onPrepare = onPrepare,
    )
}

@Composable
fun GuidesContent(
    uiState : GuidesViewState,
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onGuideDetail : (String) -> Unit = {},
    onSurgery : () -> Unit = {},
    onFalls : () -> Unit = {},
    onPrepare : () -> Unit = {},
) {
    val colors = Uls.colors
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .profileWash()
            .verticalScroll(scrollState)
    ) {
        ScreenHeader(
            eyebrow = "",
            subtitle = "",
            initials = settings.initials,
            onSearch = onSearch,
            onProfile = onProfile,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Uls.metrics.screenPadding)
                .padding(top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "Guias",
                    style = Uls.type.largeTitle,
                    color = colors.ink,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Escritos e validados pela equipa da ULS-BE",
                    style = Uls.type.sub,
                    color = colors.ink2
                )
            }
            val termsSummary = uiState.terms.joinToString(". ") { "${it.term}: ${it.definition}" }
            SpeakPill(
                speechText = "Guias práticos de saúde validados pela equipa da ULS Barcelos Esposende. Dicionário rápido: $termsSummary",
                compact = true
            )
        }

        Column(Modifier.padding(horizontal = Uls.metrics.screenPadding)) {
            UlsCard(contentPadding = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Guias práticos de saúde",
                        style = Uls.type.headline,
                        color = colors.ink,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    BadgePill(
                        text = "Validados",
                        color = colors.accent,
                        background = colors.accentTint
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Orientações preparadas pela equipa de enfermagem da ULS-BE:",
                    style = Uls.type.sub,
                    color = colors.ink2
                )
            }

            Spacer(Modifier.height(14.dp))
            GroupedList {
                ListRow(
                    title = "Compreender a minha medicação",
                    subtitle = "Explicação simples das bulas e documentos oficiais",
                    leading = { GuideTileIcon(R.drawable.ph_book_open_text_fill) },
                    onClick = { onGuideDetail("metformina") }
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Chás, suplementos e alimentação",
                    subtitle = "Semáforo do que pode beber e o que deve evitar",
                    leading = { GuideTileIcon(R.drawable.ph_leaf_fill) },
                    onClick = { onGuideDetail("teas") }
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Losartan e tensão arterial",
                    subtitle = "Horários, café e cuidados ao levantar-se",
                    leading = { GuideTileIcon(R.drawable.ph_heart_fill) },
                    onClick = { onGuideDetail("losartan") }
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Guia da cirurgia segura de ambulatório",
                    subtitle = "Jejum, medicação prévia e sinais de alarme",
                    leading = { GuideTileIcon(R.drawable.ph_first_aid_kit_fill) },
                    onClick = onSurgery
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Guia de prevenção de quedas em casa",
                    subtitle = "Adaptação do domicílio e calçado seguro",
                    leading = { GuideTileIcon(R.drawable.ph_person_simple_walk_fill) },
                    onClick = onFalls
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Como preparar uma consulta sem esquecimentos",
                    subtitle = "O que levar no saco e como fazer perguntas",
                    leading = { GuideTileIcon(R.drawable.ph_calendar_dots_fill) },
                    onClick = onPrepare
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Nota de alta · Cuidados domiciliários",
                    subtitle = "Penso cirúrgico, pontos e revisão na USF",
                    leading = { GuideTileIcon(R.drawable.ph_clipboard_text_fill) },
                    onClick = { onGuideDetail("discharge") }
                )
            }

            Spacer(Modifier.height(18.dp))
            UlsCard(contentPadding = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Termos do hospital em palavras simples",
                        style = Uls.type.headline,
                        color = colors.ink,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    BadgePill(
                        text = "Dicionário",
                        color = colors.accent,
                        background = colors.accentTint,
                        icon = R.drawable.ph_file_text_fill
                    )
                }
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.terms.forEach { term ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(UlsShapes.small)
                                .background(colors.surface2)
                                .pressable(onClick = {
                                    Speaker.speak("${term.term}. ${term.definition}")
                                })
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(term.term, style = Uls.type.bodyStrong, color = colors.ink)
                                Spacer(Modifier.height(3.dp))
                                Text(term.definition, style = Uls.type.sub, color = colors.ink2)
                            }
                            Icon(
                                painter = painterResource(R.drawable.ph_speaker_high_fill),
                                contentDescription = "Ouvir definição de ${term.term}",
                                tint = colors.accent,
                                modifier = Modifier.padding(top = 2.dp).size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.height(bottomPadding))
    }
}

@Composable
private fun GuideTileIcon(@DrawableRes icon : Int) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(UlsShapes.icon)
            .background(Uls.colors.accentTint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Uls.colors.accent,
            modifier = Modifier.size(18.dp)
        )
    }
}

@UlsLightDarkPreview
@Composable
fun GuidesViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        GuidesContent(
            uiState = GuidesViewState(
                guides = PreviewFixtures.guides,
                terms = PreviewFixtures.glossaryTerms,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}
