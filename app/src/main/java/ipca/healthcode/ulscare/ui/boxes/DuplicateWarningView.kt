package ipca.healthcode.ulscare.ui.boxes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.repositories.DuplicateConflict
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun DuplicateMedicationView(
    onBack : () -> Unit,
    onGoBoxes : () -> Unit,
    onGoQuestions : () -> Unit,
) {
    val viewModel : DuplicateWarningViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    DuplicateMedicationContent(
        uiState = uiState,
        onBack = { viewModel.cancel(onBack) },
        onSaveQuestion = { viewModel.saveQuestionForNurseOrDoctor(onGoQuestions) },
        onSaveAnyway = { viewModel.saveAnyway(onGoBoxes) },
        onGoBoxes = { viewModel.cancel(onGoBoxes) },
    )
}

@Composable
fun DuplicateMedicationContent(
    uiState : DuplicateWarningViewState,
    onBack : () -> Unit = {},
    onSaveQuestion : () -> Unit = {},
    onSaveAnyway : () -> Unit = {},
    onGoBoxes : () -> Unit = {},
) {
    val colors = Uls.colors
    val conflict = uiState.conflict

    FormScaffold(title = "Caixa nova", onBack = onBack, isSheet = true) {
        if (conflict != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Comparador de princípio ativo",
                    style = Uls.type.sub,
                    color = colors.ink2,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                val ing = conflict.existing.activeIngredient.ifBlank { conflict.existing.name }
                SpeakPill(
                    speechText = "Atenção: são o mesmo medicamento, com princípio ativo $ing. " +
                        "Caixa habitual ${conflict.existing.name} e nova caixa ${conflict.candidate.name}. " +
                        "Termine primeiro a caixa antiga e nunca tome as duas ao mesmo tempo.",
                    compact = true,
                )
            }
        }
        UlsCard(
            containerColor = colors.cardAmber,
            contentPadding = 16.dp,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ph_warning_octagon_fill), contentDescription = null, tint = colors.orange, modifier = Modifier.size(20.dp))
                Text("Atenção: são o mesmo medicamento", style = Uls.type.headline, color = colors.ink)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "A nova caixa tem embalagem ou marca diferentes, mas o princípio ativo é idêntico.",
                style = Uls.type.sub,
                color = colors.ink2
            )
        }

        if (conflict != null) {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompareBoxColumn(
                    badgeText = "Caixa habitual",
                    badgeColor = colors.accent,
                    badgeBg = colors.accentTint,
                    title = "${conflict.existing.name}",
                    ingredient = conflict.existing.activeIngredient,
                    note = conflict.existing.dose.ifBlank { "Tomar conforme receita" },
                    noteColor = colors.ink,
                    boxColor = Color(conflict.existing.colorHex),
                    strength = conflict.existing.strength,
                    modifier = Modifier.weight(1f)
                )
                CompareBoxColumn(
                    badgeText = "Nova da farmácia",
                    badgeColor = colors.orange,
                    badgeBg = colors.orangeTint,
                    title = "${conflict.candidate.name}",
                    ingredient = conflict.candidate.activeIngredient,
                    note = "Não tome as duas juntas!",
                    noteColor = colors.red,
                    boxColor = colors.orange,
                    strength = conflict.candidate.strength,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        UlsCard {
            Text("O que deve fazer:", style = Uls.type.headline, color = colors.ink)
            Spacer(Modifier.height(8.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                        append("1. Termine primeiro a caixa antiga ")
                    }
                    append("antes de abrir a nova.")
                },
                style = Uls.type.sub,
                color = colors.ink2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                        append("2. Nunca tome as duas ao mesmo tempo: ")
                    }
                    append("tomar ambas seria duplicar a dose recomendada.")
                },
                style = Uls.type.sub,
                color = colors.ink2
            )
        }

        Spacer(Modifier.height(16.dp))
        if (uiState.hasPendingCandidate) {
            PrimaryButton(
                text = "Guardar dúvida para o enfermeiro ou médico",
                icon = R.drawable.ph_question_fill,
                onClick = onSaveQuestion
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Guardar na mesma",
                onClick = onSaveAnyway,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Cancelar",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            NoticeBox(
                text = "Modo comparativo: exemplo ilustrativo de caixas com o mesmo princípio ativo.",
                isError = false
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = "Ver as minhas caixas",
                icon = R.drawable.ph_package_fill,
                onClick = onGoBoxes
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Fechar",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CompareBoxColumn(
    badgeText : String,
    badgeColor : Color,
    badgeBg : Color,
    title : String,
    ingredient : String,
    note : String,
    noteColor : Color,
    boxColor : Color,
    strength : String,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    UlsCard(modifier = modifier, contentPadding = 14.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            BadgePill(text = badgeText, color = badgeColor, background = badgeBg)
            Spacer(Modifier.height(10.dp))
            MedBoxArt(bandColor = boxColor, strength = strength, width = 62.dp, height = 72.dp)
            Spacer(Modifier.height(10.dp))
            Text(title, style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold), color = colors.ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text("Princípio ativo:", style = Uls.type.foot, color = colors.ink2)
            Text(ingredient, style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold), color = colors.ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(note, style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold), color = noteColor, textAlign = TextAlign.Center)
        }
    }
}

@UlsLightDarkPreview
@Composable
fun DuplicateMedicationViewPreview() {
    val existing = PreviewFixtures.medications[2]
    val candidate = existing.copy(id = "new-paracetamol", name = "Ben-u-ron 500 mg")
    ULSCareTheme {
        DuplicateMedicationContent(
            uiState = DuplicateWarningViewState(
                conflict = DuplicateConflict(existing = existing, candidate = candidate),
                hasPendingCandidate = true,
            )
        )
    }
}
