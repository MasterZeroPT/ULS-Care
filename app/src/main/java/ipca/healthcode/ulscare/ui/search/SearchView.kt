package ipca.healthcode.ulscare.ui.search

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun SearchView(
    onBack : () -> Unit,
    onMedication : (String) -> Unit,
    onGuide : (String) -> Unit,
    onSurgery : () -> Unit,
    onFalls : () -> Unit,
    onSummary : () -> Unit,
    onQuestions : () -> Unit = {},
) {
    val viewModel : SearchViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    SearchContent(
        uiState = uiState,
        onBack = onBack,
        onQueryChange = viewModel::onQueryChange,
        onMedication = onMedication,
        onGuide = onGuide,
        onSurgery = onSurgery,
        onFalls = onFalls,
        onSummary = onSummary,
        onQuestions = onQuestions,
    )
}

@Composable
fun SearchContent(
    uiState : SearchViewState,
    onBack : () -> Unit = {},
    onQueryChange : (String) -> Unit = {},
    onMedication : (String) -> Unit = {},
    onGuide : (String) -> Unit = {},
    onSurgery : () -> Unit = {},
    onFalls : () -> Unit = {},
    onSummary : () -> Unit = {},
    onQuestions : () -> Unit = {},
) {
    val colors = Uls.colors

    FormScaffold(title = "Pesquisar", onBack = onBack, isSheet = true) {
        UlsCard {
            Text("Encontre medicamentos e guias", style = Uls.type.headline, color = colors.ink)
            Spacer(Modifier.height(4.dp))
            Text(
                "Procure caixas, guias de cirurgia, termos do hospital ou dúvidas guardadas.",
                style = Uls.type.sub,
                color = colors.ink2
            )
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(Capsule)
                .background(colors.fill)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(painterResource(R.drawable.ph_magnifying_glass_bold), contentDescription = null, tint = colors.ink2, modifier = Modifier.size(18.dp))
            Box(Modifier.weight(1f)) {
                if (uiState.query.isEmpty()) {
                    Text("Escreva o nome do medicamento ou guia…", style = Uls.type.body, color = colors.ink3)
                }
                BasicTextField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = Uls.type.body.copy(color = colors.ink),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Pesquisar medicamentos e guias" }
                )
            }
        }

        if (uiState.medications.isNotEmpty()) {
            SectionHeader("Medicamentos registados")
            GroupedList {
                uiState.medications.forEachIndexed { index, med ->
                    if (index > 0) RowDivider(startIndent = 52.dp)
                    ListRow(
                        title = "${med.activeIngredient.ifBlank { med.name }} ${med.strength}".trim(),
                        subtitle = medSubtitle(med),
                        leading = { AccentIcon(R.drawable.ph_pill_fill) },
                        onClick = { onMedication(med.id) }
                    )
                }
            }
        }

        SectionHeader("Guias e checklists de segurança")
        GroupedList {
            var count = 0
            val q = uiState.query.trim()
            val staticShortcuts = listOf(
                Triple(R.drawable.ph_first_aid_kit_fill, "Cirurgia segura de ambulatório", "Jejum de 6h, banho e sinais de alarme") to onSurgery,
                Triple(R.drawable.ph_person_simple_walk_fill, "Prevenção de quedas e pós-alta", "Casa segura, tapetes e calçado antiderrapante") to onFalls,
                Triple(R.drawable.ph_printer_fill, "Resumo clínico de 1 página", "Lista para mostrar ao médico ou enfermeiro") to onSummary,
            ).filter { (meta, _) ->
                q.isBlank() || meta.second.contains(q, ignoreCase = true) || meta.third.contains(q, ignoreCase = true)
            }

            staticShortcuts.forEach { (meta, action) ->
                if (count++ > 0) RowDivider(startIndent = 52.dp)
                ListRow(
                    title = meta.second,
                    subtitle = meta.third,
                    leading = { AccentIcon(meta.first) },
                    onClick = action
                )
            }
            uiState.guides.forEach { guide ->
                if (count++ > 0) RowDivider(startIndent = 52.dp)
                ListRow(
                    title = guide.title,
                    subtitle = guide.subtitle,
                    leading = { AccentIcon(R.drawable.ph_book_open_text_fill) },
                    onClick = { onGuide(guide.id) }
                )
            }
        }

        if (uiState.terms.isNotEmpty()) {
            SectionHeader("Dicionário do hospital")
            GroupedList {
                uiState.terms.forEachIndexed { index, term ->
                    if (index > 0) RowDivider()
                    ListRow(
                        title = term.term,
                        subtitle = term.definition,
                        onClick = { Speaker.speak("${term.term}. ${term.definition}") }
                    )
                }
            }
        }

        if (uiState.questions.isNotEmpty() && uiState.query.isNotBlank()) {
            SectionHeader("Dúvidas guardadas")
            GroupedList {
                uiState.questions.forEachIndexed { index, question ->
                    if (index > 0) RowDivider()
                    ListRow(
                        title = question.text,
                        subtitle = question.context,
                        onClick = onQuestions
                    )
                }
            }
        }

        if (uiState.query.isNotBlank() && uiState.medications.isEmpty() && uiState.guides.isEmpty() && uiState.terms.isEmpty() && uiState.questions.isEmpty()) {
            Spacer(Modifier.height(16.dp))
            EmptyState(
                icon = R.drawable.ph_magnifying_glass_bold,
                title = "Sem resultados",
                text = "Experimente outro nome de medicamento, guia ou palavra-chave."
            )
        }
    }
}

@Composable
private fun AccentIcon(@DrawableRes icon : Int) {
    Icon(painterResource(icon), contentDescription = null, tint = Uls.colors.accent, modifier = Modifier.size(22.dp))
}

private fun medSubtitle(med : Medication) : String {
    val schedule = if (med.asNeeded) "Se necessário" else "${med.times.size} toma(s)/dia (${med.times.joinToString(", ")})"
    return listOf(med.purpose, schedule).filter { it.isNotBlank() }.joinToString(" · ")
}

@UlsLightDarkPreview
@Composable
fun SearchViewPreview() {
    ULSCareTheme {
        SearchContent(
            uiState = SearchViewState(
                query = "Metformina",
                medications = listOf(PreviewFixtures.medications.first()),
                guides = PreviewFixtures.guides.take(2),
                terms = PreviewFixtures.glossaryTerms.take(2),
                questions = PreviewFixtures.questions.take(1),
            )
        )
    }
}
