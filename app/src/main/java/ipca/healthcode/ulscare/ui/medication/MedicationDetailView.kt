package ipca.healthcode.ulscare.ui.medication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun MedicationDetailView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    patientId : String,
    medicationId : String,
    onScreenText : (String) -> Unit = {}
){
    val viewModel : MedicationDetailViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(medicationId) {
        viewModel.fetchMedication(patientId, medicationId)
    }

    LaunchedEffect(uiState.medication) {
        uiState.medication?.let { onScreenText(it.toSpeech()) }
    }

    MedicationDetailViewContent(
        modifier = modifier,
        uiState = uiState,
        onListen = { uiState.medication?.let { Speaker.speak(it.toSpeech()) } },
        onRegister = viewModel::register,
        onExplain = viewModel::explain,
        onStop = {
            viewModel.stop()
            navController.popBackStack()
        }
    )
}

fun Medication.toSpeech() : String {
    return "$name. $dose. ${momentsLabel()}. Indicações: ${instructions ?: "sem indicações registadas"}."
}

@Composable
fun MedicationDetailViewContent(
    modifier: Modifier = Modifier,
    uiState : MedicationDetailViewState = MedicationDetailViewState(),
    onListen : () -> Unit = {},
    onRegister : (String, IntakeStatus) -> Unit = { _, _ -> },
    onExplain : () -> Unit = {},
    onStop : () -> Unit = {}
){
    val medication = uiState.medication
    if (medication == null) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.isLoading) CircularProgressIndicator() else Text(uiState.error ?: "Caixa não encontrada.")
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(medication.name ?: "", style = MaterialTheme.typography.headlineMedium)
        InfoLine("Quantidade", medication.dose ?: "")
        InfoLine("Quando", medication.momentsLabel())
        InfoLine("Horas", medication.times?.joinToString(" e ") ?: "")
        medication.activeIngredient?.let { InfoLine("Princípio ativo", it) }
        Text(
            medication.instructions?.ifEmpty { null } ?: "Sem indicações registadas.",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            "Registo pessoal. Siga as indicações que recebeu do profissional.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onListen
        ) {
            Text("Ouvir este registo")
        }

        HorizontalDivider()
        Text("Tomas de hoje", style = MaterialTheme.typography.titleLarge)
        medication.times?.forEach { time ->
            DoseRow(
                time = time,
                intake = uiState.todayIntakes.lastOrNull { it.time == time },
                canRegister = uiState.canRegister,
                onRegister = { status -> onRegister(time, status) }
            )
        }
        if (!uiState.canRegister) {
            Text(
                "Não tem permissão para registar tomas desta pessoa.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        HorizontalDivider()
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onExplain,
            enabled = !uiState.isExplaining
        ) {
            Text("Explicar a minha medicação")
        }
        if (uiState.isExplaining) CircularProgressIndicator()
        uiState.topics.forEach { topic ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (topic.isAlert) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { Speaker.speak("${topic.title}. ${topic.text}") }
                    .padding(12.dp)
            ) {
                Text(topic.title, style = MaterialTheme.typography.titleMedium)
                Text(topic.text, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (uiState.topics.isNotEmpty()) {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { Speaker.speak(uiState.topics.joinToString(". ") { "${it.title}. ${it.text}" }) }
            ) {
                Text("Ouvir tudo")
            }
        }
        uiState.explanationNote?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        if (uiState.isOwner) {
            TextButton(onClick = onStop) {
                Text("Deixei de tomar este medicamento")
            }
        }
    }
}

@Composable
fun InfoLine(label : String, value : String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun DoseRow(
    time : String,
    intake : Intake?,
    canRegister : Boolean,
    onRegister : (IntakeStatus) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(time, style = MaterialTheme.typography.titleMedium)
        val status = IntakeStatus.entries.find { it.name == intake?.status }
        if (status != null) {
            Text(status.label, modifier = Modifier.weight(1f))
        } else if (canRegister) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = { onRegister(IntakeStatus.TOMADA) }
            ) {
                Text("Já tomei")
            }
            OutlinedButton(onClick = { onRegister(IntakeStatus.NAO_TOMADA) }) {
                Text("Não")
            }
        } else {
            Text("Por registar", modifier = Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicationDetailViewPreview() {
    ULSCareTheme {
        MedicationDetailViewContent(
            uiState = MedicationDetailViewState(
                medication = Medication(
                    name = "Metformina 850 mg",
                    dose = "1 comprimido",
                    moments = listOf("ALMOCO", "JANTAR"),
                    times = listOf("13:00", "20:00"),
                    instructions = "Tomar às refeições."
                )
            )
        )
    }
}
