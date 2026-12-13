package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.CheckRow
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun PrepareView(
    onBack : () -> Unit,
    onSummary : () -> Unit,
    onQuestions : () -> Unit,
) {
    val viewModel : PrepareViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    PrepareContent(
        uiState = uiState,
        onBack = onBack,
        onToggle = viewModel::toggle,
        onSummary = onSummary,
        onQuestions = onQuestions,
    )
}

@Composable
fun PrepareContent(
    uiState : PrepareViewState,
    onBack : () -> Unit = {},
    onToggle : (String, Boolean) -> Unit = { _, _ -> },
    onSummary : () -> Unit = {},
    onQuestions : () -> Unit = {},
) {
    val colors = Uls.colors
    val allReady = uiState.doneCount == 4

    FormScaffold(title = "Preparar a consulta", onBack = onBack) {
        Text(
            "O que levar e o que perguntar",
            style = Uls.type.sub,
            color = colors.ink2
        )
        Spacer(Modifier.height(14.dp))

        UlsCard(contentPadding = 18.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "O que levar na mala / saco",
                    style = Uls.type.headline,
                    color = colors.ink,
                    modifier = Modifier.weight(1f)
                )
                BadgePill(
                    text = "${uiState.doneCount}/4 Pronto",
                    color = if (allReady) colors.accent else colors.ink2,
                    background = if (allReady) colors.accentTint else colors.fill
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Ter tudo reunido reduz o tempo perdido e evita esquecimentos importantes.",
                style = Uls.type.sub,
                color = colors.ink2
            )
            Spacer(Modifier.height(10.dp))

            val items = listOf(
                Triple(
                    "meds",
                    "As caixas dos medicamentos",
                    "Levar as embalagens reais que toma em casa, incluindo o que comprou sem receita."
                ),
                Triple(
                    "supplements",
                    "Suplementos, vitaminas e chás",
                    "Chás, plantas medicinais, vitaminas ou suplementos sem receita."
                ),
                Triple(
                    "docs",
                    "Receitas e notas de alta anteriores",
                    "Documentos com o histórico e alterações recentes."
                ),
                Triple(
                    "questions",
                    "A minha lista de perguntas",
                    "${uiState.pendingQuestionsCount} dúvida(s) guardada(s) nesta aplicação."
                ),
            )

            items.forEachIndexed { index, (id, title, subtitle) ->
                if (index > 0) RowDivider(startIndent = 38.dp)
                CheckRow(
                    title = title,
                    subtitle = subtitle,
                    checked = uiState.checkedMap[id] == true,
                    onCheckedChange = { onToggle(id, it) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = "Abrir resumo clínico para a consulta",
            icon = R.drawable.ph_printer_fill,
            onClick = onSummary
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "Gerir dúvidas para perguntar",
            icon = R.drawable.ph_chat_circle_text_fill,
            onClick = onQuestions,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@UlsLightDarkPreview
@Composable
fun PrepareViewPreview() {
    ULSCareTheme {
        PrepareContent(
            uiState = PrepareViewState(
                checkedMap = PreviewFixtures.checklistMapConsult,
                pendingQuestionsCount = PreviewFixtures.questions.size,
            )
        )
    }
}
