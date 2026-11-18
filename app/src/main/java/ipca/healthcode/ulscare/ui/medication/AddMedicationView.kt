package ipca.healthcode.ulscare.ui.medication

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun AddMedicationView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
){
    val viewModel : AddMedicationViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    val takePhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let { viewModel.readPhoto(it) }
    }

    AddMedicationViewContent(
        modifier = modifier,
        uiState = uiState,
        onTakePhoto = { takePhoto.launch(null) },
        onName = viewModel::editName,
        onActiveIngredient = viewModel::editActiveIngredient,
        onDose = viewModel::editDose,
        onInstructions = viewModel::editInstructions,
        onMoment = viewModel::toggleMoment,
        onTimes = viewModel::editTimes,
        onSave = { viewModel.save { navController.popBackStack() } }
    )

    uiState.duplicateOf?.let { other ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDuplicate,
            icon = { Icon(painterResource(R.drawable.ic_warning), contentDescription = null) },
            title = { Text("Estas duas caixas têm o mesmo princípio ativo registado") },
            text = {
                Text("${uiState.name} e ${other.name}. Confirme com um médico ou farmacêutico. " +
                        "Este aviso não confirma um erro nem indica uma alteração ao tratamento.")
            },
            confirmButton = {
                Button(onClick = { viewModel.saveDoubt { navController.popBackStack() } }) {
                    Text("Guardar dúvida para a consulta")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.saveAnyway { navController.popBackStack() } }) {
                    Text("Guardar a caixa na mesma")
                }
            }
        )
    }
}

@Composable
fun AddMedicationViewContent(
    modifier: Modifier = Modifier,
    uiState : AddMedicationViewState = AddMedicationViewState(),
    onTakePhoto : () -> Unit = {},
    onName : (String) -> Unit = {},
    onActiveIngredient : (String) -> Unit = {},
    onDose : (String) -> Unit = {},
    onInstructions : (String) -> Unit = {},
    onMoment : (DayMoment) -> Unit = {},
    onTimes : (String) -> Unit = {},
    onSave : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "A fotografia ajuda a reconhecer a caixa. Os campos devem ser confirmados por si.",
            style = MaterialTheme.typography.bodyMedium
        )
        uiState.photo?.let { photo ->
            Image(
                bitmap = photo.asImageBitmap(),
                contentDescription = "Fotografia da embalagem",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onTakePhoto
        ) {
            Icon(painterResource(R.drawable.ic_camera), contentDescription = null)
            Text(if (uiState.photo == null) "  Fotografar a embalagem" else "  Tirar outra fotografia")
        }
        if (uiState.readFromPhoto) {
            Text(
                "Lemos estes dados da fotografia. Confirme se estão certos antes de guardar.",
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                    .padding(12.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        OutlinedTextField(
            value = uiState.name,
            onValueChange = onName,
            label = { Text("Nome do medicamento, suplemento ou chá") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.activeIngredient,
            onValueChange = onActiveIngredient,
            label = { Text("Princípio ativo (se souber)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.dose,
            onValueChange = onDose,
            label = { Text("Dosagem indicada na caixa (ex.: 50 mg)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.instructions,
            onValueChange = onInstructions,
            label = { Text("Indicações que recebeu") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Momento do dia", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DayMoment.entries.forEach { moment ->
                FilterChip(
                    selected = uiState.moments.contains(moment),
                    onClick = { onMoment(moment) },
                    label = { Text(moment.label) }
                )
            }
        }
        OutlinedTextField(
            value = uiState.times,
            onValueChange = onTimes,
            label = { Text("Horas dos lembretes (ex.: 08:00, 20:00)") },
            modifier = Modifier.fillMaxWidth()
        )
        uiState.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onSave,
            enabled = !uiState.isLoading
        ) {
            Text("Guardar caixa")
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddMedicationViewPreview() {
    ULSCareTheme {
        AddMedicationViewContent(
            uiState = AddMedicationViewState(
                name = "Metformina",
                dose = "850 mg",
                readFromPhoto = true,
                moments = listOf(DayMoment.ALMOCO, DayMoment.JANTAR),
                times = "13:00, 20:00"
            )
        )
    }
}
