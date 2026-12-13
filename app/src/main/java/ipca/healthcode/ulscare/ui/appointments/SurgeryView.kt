package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.components.CheckRow
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.TrafficLightCard
import ipca.healthcode.ulscare.ui.components.TrafficLightItem
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun SurgeryView(
    onBack : () -> Unit,
) {
    val viewModel : SurgeryViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    SurgeryContent(
        uiState = uiState,
        onBack = onBack,
        onToggle = viewModel::toggle,
    )
}

@Composable
fun SurgeryContent(
    uiState : SurgeryViewState,
    onBack : () -> Unit = {},
    onToggle : (String, Boolean) -> Unit = { _, _ -> },
) {
    val colors = Uls.colors

    FormScaffold(title = "Cirurgia segura", onBack = onBack) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Hérnia inguinal · cirurgia de ambulatório",
                style = Uls.type.sub,
                color = colors.ink2,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            SpeakPill(
                speechText = "Cirurgia segura, ${uiState.doneCount} de 4 preparações feitas: " +
                    "Jejum de 6 horas, banho antissético, acompanhante adulto, sem joias nem metais. " +
                    "Depois da cirurgia: se tiver febre entre 37,5 e 37,9 ou mancha no penso ligue SNS 24; " +
                    "acima de 38 graus, sangue ativo, dor forte ou falta de ar vá à urgência.",
                compact = true,
            )
        }

        SectionHeader("Antes da cirurgia · ${uiState.doneCount} de 4")
        UlsCard(contentPadding = 16.dp) {
            val preOpItems = listOf(
                Triple("fasting", "Jejum de 6 horas", "Sem comida nem líquidos antes da cirurgia."),
                Triple("shower", "Banho antissético", "Na véspera e na manhã da cirurgia."),
                Triple("companion", "Acompanhante adulto", "Obrigatório para o regresso a casa."),
                Triple("metals", "Sem joias nem metais", "Deixe anéis, brincos e relógios em casa."),
            )
            preOpItems.forEachIndexed { index, (id, title, subtitle) ->
                if (index > 0) RowDivider(startIndent = 38.dp)
                CheckRow(
                    title = title,
                    subtitle = subtitle,
                    checked = uiState.checkedMap[id] == true,
                    onCheckedChange = { onToggle(id, it) }
                )
            }
        }

        SectionHeader("Depois da cirurgia")
        TrafficLightCard(
            items = listOf(
                TrafficLightItem(
                    title = "Tudo normal",
                    body = "Desconforto ligeiro, penso limpo e seco, sem febre.",
                    level = TrafficLightItem.Level.GREEN
                ),
                TrafficLightItem(
                    title = "Ligue para a Linha SNS 24",
                    body = "Mancha de sangue no penso, enjoo ou febre entre 37,5 e 37,9 °C.",
                    level = TrafficLightItem.Level.AMBER
                ),
                TrafficLightItem(
                    title = "Vá à urgência",
                    body = "Febre acima de 38 °C, sangue a sair pelo penso, dor forte ou falta de ar.",
                    level = TrafficLightItem.Level.RED
                ),
            )
        )
        Spacer(Modifier.height(8.dp))
    }
}

@UlsLightDarkPreview
@Composable
fun SurgeryViewPreview() {
    ULSCareTheme {
        SurgeryContent(
            uiState = SurgeryViewState(
                checkedMap = PreviewFixtures.checklistMapPreOp,
            )
        )
    }
}
