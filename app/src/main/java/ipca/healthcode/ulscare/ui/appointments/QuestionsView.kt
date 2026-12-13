package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun QuestionsView(
    onBack : () -> Unit,
    onSummary : () -> Unit,
) {
    val viewModel : QuestionsViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    QuestionsContent(
        uiState = uiState,
        onBack = onBack,
        onDraftChange = viewModel::updateDraft,
        onAddQuestion = viewModel::addQuestion,
        onToggleDone = viewModel::toggleDone,
        onDelete = viewModel::delete,
        onSummary = onSummary,
    )
}

@Composable
fun QuestionsContent(
    uiState : QuestionsViewState,
    onBack : () -> Unit = {},
    onDraftChange : (String) -> Unit = {},
    onAddQuestion : () -> Unit = {},
    onToggleDone : (Question) -> Unit = {},
    onDelete : (String) -> Unit = {},
    onSummary : () -> Unit = {},
) {
    val colors = Uls.colors

    FormScaffold(title = "Dúvidas", onBack = onBack) {
        Text(
            "Guardadas para a próxima consulta",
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
                    "Dúvidas para os profissionais",
                    style = Uls.type.headline,
                    color = colors.ink,
                    modifier = Modifier.weight(1f)
                )
                BadgePill(
                    text = "${uiState.pendingCount} Pendentes",
                    color = colors.ink2,
                    background = colors.fill
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Todas as perguntas nascem com a origem registada e seguem para o resumo.",
                style = Uls.type.sub,
                color = colors.ink2
            )
        }

        Spacer(Modifier.height(12.dp))
        UlsCard(contentPadding = 16.dp) {
            UlsTextField(
                label = "Nova dúvida",
                value = uiState.draft,
                onValueChange = onDraftChange,
                placeholder = "Ex.: Posso tomar com o pequeno-almoço?",
                imeAction = ImeAction.Done,
                onImeAction = onAddQuestion
            )
            uiState.error?.let { err ->
                Spacer(Modifier.height(10.dp))
                NoticeBox(text = err, isError = true)
            }
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = "Guardar dúvida",
                icon = R.drawable.ph_plus_bold,
                onClick = onAddQuestion,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        if (uiState.questions.isEmpty()) {
            EmptyState(
                icon = R.drawable.ph_question_fill,
                title = "Sem dúvidas guardadas",
                text = "Escreva acima qualquer pergunta para não se esquecer na próxima consulta."
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.questions.forEach { question ->
                    UlsCard(contentPadding = 18.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = question.text,
                                style = Uls.type.headline,
                                color = colors.ink,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            BadgePill(
                                text = if (question.done) "Esclarecida" else "Por perguntar",
                                color = if (question.done) colors.green else colors.orange,
                                background = if (question.done) colors.greenTint else colors.orangeTint
                            )
                        }
                        if (question.context.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Origem: ${question.context}",
                                style = Uls.type.sub,
                                color = colors.ink2
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButtonLink(
                                text = if (question.done) "Reabrir pergunta" else "Marcar como esclarecida",
                                onClick = { onToggleDone(question) }
                            )
                            TextButtonLink(
                                text = "Remover",
                                color = colors.red,
                                onClick = { onDelete(question.id) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = "Ver dúvidas no resumo da consulta",
            icon = R.drawable.ph_printer_fill,
            onClick = onSummary
        )
    }
}

@UlsLightDarkPreview
@Composable
fun QuestionsViewPreview() {
    ULSCareTheme {
        QuestionsContent(
            uiState = QuestionsViewState(
                questions = PreviewFixtures.questions,
            )
        )
    }
}
