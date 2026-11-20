package ipca.healthcode.ulscare.ui.medication

import androidx.compose.material3.FilledTonalButton
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.reminders.ReminderScheduler
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun MedicationsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    patientId : String? = null,
    onScreenText : (String) -> Unit = {}
){
    val viewModel : MedicationsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isOwnList = patientId == null

    LaunchedEffect(patientId) {
        viewModel.fetchMedications(patientId = patientId)
    }

    LaunchedEffect(uiState.medications) {
        // Os lembretes só são agendados no telemóvel do próprio utente.
        if (isOwnList) {
            ReminderScheduler.scheduleAll(context, uiState.medications)
        }
        onScreenText(uiState.medications.joinToString(". ") { "${it.name}, ${it.momentsLabel()}" })
    }

    MedicationsViewContent(
        modifier = modifier,
        uiState = uiState,
        canAdd = isOwnList,
        onOpen = { medication ->
            navController.navigate(
                Screen.MedicationDetail.route
                    .replace("{patientId}", uiState.patientId ?: "")
                    .replace("{medicationId}", medication.id ?: "")
            )
        },
        onAdd = { navController.navigate(Screen.AddMedication.route) },
        onScan = { navController.navigate(Screen.Scan.route) },
        onPrescription = { navController.navigate(Screen.Prescription.route) },
        onShareList = {
            val intentShare = Intent(Intent.ACTION_SEND)
            intentShare.setType("text/plain")
            intentShare.putExtra(Intent.EXTRA_SUBJECT, "Lista para a consulta")
            intentShare.putExtra(Intent.EXTRA_TEXT, viewModel.consultationList())
            context.startActivity(Intent.createChooser(intentShare, "Partilhar"))
        }
    )
}

@Composable
fun MedicationsViewContent(
    modifier: Modifier = Modifier,
    uiState : MedicationsViewState = MedicationsViewState(),
    canAdd : Boolean = true,
    onOpen : (Medication) -> Unit = {},
    onAdd : () -> Unit = {},
    onScan : () -> Unit = {},
    onPrescription : () -> Unit = {},
    onShareList : () -> Unit = {}
){
    Column(modifier = modifier.fillMaxSize()) {
        // Atalhos com leitura no telemóvel: código da caixa e receita
        if (canAdd) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(modifier = Modifier.weight(1f), onClick = onScan) {
                    Text("Confirmar caixa")
                }
                FilledTonalButton(modifier = Modifier.weight(1f), onClick = onPrescription) {
                    Text("Fotografar receita")
                }
            }
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.error != null -> Text(uiState.error, modifier = Modifier.padding(16.dp))
                uiState.isLoading -> CircularProgressIndicator()
                uiState.medications.isEmpty() -> Text(
                    "Ainda não tem caixas. Adicione a primeira.",
                    modifier = Modifier.padding(16.dp)
                )
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(
                        items = uiState.medications
                    ) { _, medication ->
                        MedicationViewRow(
                            modifier = Modifier.clickable { onOpen(medication) },
                            medication = medication
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = onShareList
            ) {
                Text("Lista para a consulta")
            }
            if (canAdd) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onAdd
                ) {
                    Text("Adicionar caixa")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicationsViewPreview() {
    ULSCareTheme {
        MedicationsViewContent(
            uiState = MedicationsViewState(
                medications = listOf(
                    Medication(name = "Metformina 850 mg", dose = "1 comprimido", moments = listOf("ALMOCO", "JANTAR")),
                    Medication(name = "Losartan 50 mg", dose = "1 comprimido", moments = listOf("MANHA"))
                )
            )
        )
    }
}
