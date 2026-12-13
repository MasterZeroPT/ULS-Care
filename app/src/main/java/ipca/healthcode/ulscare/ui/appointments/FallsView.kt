package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.CheckRow
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun FallsView(
    onBack : () -> Unit,
) {
    val viewModel : FallsViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    FallsContent(
        uiState = uiState,
        onBack = onBack,
        onToggle = viewModel::toggle,
    )
}

@Composable
fun FallsContent(
    uiState : FallsViewState,
    onBack : () -> Unit = {},
    onToggle : (String, Boolean) -> Unit = { _, _ -> },
) {
    val colors = Uls.colors

    FormScaffold(title = "Depois da cirurgia", onBack = onBack) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "O que fazer nos primeiros 7 dias",
                style = Uls.type.sub,
                color = colors.ink2,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            SpeakPill(
                speechText = "Depois da cirurgia, cuidados nos primeiros 7 dias: mantenha o penso limpo e seco, " +
                    "evite esforços, previna quedas em casa retirando tapetes soltos e usando calçado fechado. " +
                    "Com febre acima de 38 graus ou sangue ativo no penso, contacte a unidade ou a Linha SNS 24.",
                compact = true,
            )
        }
        Spacer(Modifier.height(14.dp))

        UlsCard(contentPadding = 18.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Orientações de alta da cirurgia",
                    style = Uls.type.headline,
                    color = colors.ink,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                BadgePill(
                    text = "Ambulatório ULS-BE",
                    color = colors.accent,
                    background = colors.accentTint,
                    icon = R.drawable.ph_shield_check_fill
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.ink)) {
                        append("Intervenção: ")
                    }
                    append("Hérnia inguinal (ambulatório).")
                },
                style = Uls.type.sub,
                color = colors.ink2
            )
        }

        Spacer(Modifier.height(14.dp))
        UlsCard(contentPadding = 18.dp) {
            Text(
                "Cuidados nos primeiros 7 dias",
                style = Uls.type.headline,
                color = colors.ink
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Orientações entregues pelo enfermeiro de ambulatório:",
                style = Uls.type.sub,
                color = colors.ink2
            )
            Spacer(Modifier.height(12.dp))

            val careSteps = listOf(
                "1. Penso limpo e seco" to "Não molhar o penso nas primeiras 48 horas. Se descolar, contactar o hospital antes de mudar.",
                "2. Analgesia escalonada" to "Tomar o Paracetamol 500 mg às primeiras dores conforme a receita médica; não esperar pela dor forte.",
                "3. Repouso sem esforço físico" to "Não levantar pesos superiores a 3 kg nem conduzir nas primeiras 48 horas pós-anestesia.",
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                careSteps.forEach { (title, body) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(UlsShapes.small)
                            .background(colors.surface2)
                            .padding(14.dp)
                    ) {
                        Text(title, style = Uls.type.bodyStrong, color = colors.ink)
                        Spacer(Modifier.height(3.dp))
                        Text(body, style = Uls.type.sub, color = colors.ink2)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(UlsShapes.card)
                .background(colors.redTint)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Quando ligar à linha de apoio",
                    style = Uls.type.headline,
                    color = colors.red,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                BadgePill(
                    text = "Urgente",
                    color = colors.red,
                    background = colors.surface
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Febre acima de 38 °C, aumento súbito do inchaço ou penso com sangue ativo: ligue de imediato para a Unidade de Cirurgia de Ambulatório ou Linha SNS 24 (808 24 24 24).",
                style = Uls.type.sub,
                color = colors.ink
            )
        }

        SectionHeader("Casa segura · ${uiState.doneCount} de 4")
        UlsCard(contentPadding = 16.dp) {
            val fallsItems = listOf(
                Triple("rugs", "Retirar tapetes soltos", "Tapetes sem fixação antiderrapante são a causa mais comum de quedas em casa."),
                Triple("nightlight", "Luz de presença noturna", "Manter iluminação suave no corredor entre o quarto e a casa de banho."),
                Triple("shoes", "Calçado fechado antiderrapante", "Evitar chinelos abertos ou andar de meias no chão liso."),
                Triple("rails", "Apoio no duche ou banheira", "Colocar tapete de borracha e barras de suporte seguras na parede."),
            )
            fallsItems.forEachIndexed { index, (id, title, subtitle) ->
                if (index > 0) RowDivider(startIndent = 38.dp)
                CheckRow(
                    title = title,
                    subtitle = subtitle,
                    checked = uiState.checkedMap[id] == true,
                    onCheckedChange = { onToggle(id, it) }
                )
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun FallsViewPreview() {
    ULSCareTheme {
        FallsContent(
            uiState = FallsViewState(
                checkedMap = PreviewFixtures.checklistMapFalls,
            )
        )
    }
}
