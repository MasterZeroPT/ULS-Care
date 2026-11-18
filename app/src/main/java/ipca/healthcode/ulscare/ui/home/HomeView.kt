package ipca.healthcode.ulscare.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.NextDose
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.toLongDate
import ipca.healthcode.ulscare.ui.components.MenuRow
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import java.util.Date

@Composable
fun HomeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onScreenText : (String) -> Unit = {}
){
    val viewModel : HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchToday()
    }

    LaunchedEffect(uiState.nextDose) {
        val dose = uiState.nextDose
        onScreenText(
            if (dose != null) "Lembrete das ${dose.time}. ${dose.medication.name}. Já tomou este medicamento?"
            else "Não tem tomas por registar."
        )
    }

    HomeViewContent(
        modifier = modifier,
        uiState = uiState,
        onAnswer = viewModel::answer,
        onNavigate = { route -> navController.navigate(route) }
    )
}

@Composable
fun HomeViewContent(
    modifier: Modifier = Modifier,
    uiState : HomeViewState = HomeViewState(),
    onAnswer : (IntakeStatus) -> Unit = {},
    onNavigate : (String) -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            Date().toLongDate(),
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium
        )

        uiState.nextDose?.let { dose ->
            NextDoseCard(dose = dose, onAnswer = onAnswer)
        } ?: run {
            Text(
                "Não tem tomas por registar neste momento.",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        if (uiState.lastAnswer == IntakeStatus.NAO_TOMADA) {
            // Texto informativo, a validar pela ULSBE: a app não altera a medicação.
            Text(
                "Siga as indicações que recebeu. Não tome a dose a dobrar sem indicação de um profissional. Se tiver dúvidas, ligue para o SNS 24.",
                modifier = Modifier
                    .padding(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                    .padding(12.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            "O que quer fazer?",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleLarge
        )
        MenuRow(
            icon = R.drawable.ic_medication,
            title = "Ver as minhas caixas",
            subtitle = "Medicamentos e horários",
            onClick = { onNavigate(Screen.Medications.route) }
        )
        MenuRow(
            icon = R.drawable.ic_care,
            title = "Preparar os meus cuidados",
            subtitle = "Consulta, cirurgia e regresso a casa",
            onClick = { onNavigate(Screen.Care.route) }
        )
        MenuRow(
            icon = R.drawable.ic_learn,
            title = "Ouvir uma dica",
            subtitle = "Um minuto para cuidar com mais segurança",
            onClick = { onNavigate(Screen.Learn.route) }
        )
        MenuRow(
            icon = R.drawable.ic_phone,
            title = "Tenho dúvidas. A quem ligar?",
            subtitle = "112, SNS 24 e Gabinete do Cidadão",
            onClick = { onNavigate(Screen.Help.route) }
        )
    }
}

@Composable
fun NextDoseCard(
    dose : NextDose,
    onAnswer : (IntakeStatus) -> Unit = {}
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Lembrete · ${dose.time}", style = MaterialTheme.typography.labelLarge)
        Text(dose.medication.name ?: "", style = MaterialTheme.typography.titleLarge)
        Text(
            "${dose.medication.dose ?: ""} · ${dose.medication.momentsLabel()}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text("Já tomou este medicamento?", style = MaterialTheme.typography.bodyLarge)
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onAnswer(IntakeStatus.TOMADA) }
        ) {
            Text("Sim, já tomei")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { onAnswer(IntakeStatus.NAO_TOMADA) }
            ) {
                Text("Ainda não")
            }
            TextButton(
                modifier = Modifier.weight(1f),
                onClick = { onAnswer(IntakeStatus.DUVIDA) }
            ) {
                Text("Tenho uma dúvida")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeViewPreview() {
    ULSCareTheme {
        HomeViewContent(
            uiState = HomeViewState(
                nextDose = NextDose(
                    medication = Medication(
                        id = "1",
                        name = "Metformina 850 mg",
                        dose = "1 comprimido",
                        moments = listOf("ALMOCO")
                    ),
                    time = "13:00"
                )
            )
        )
    }
}
