package ipca.healthcode.ulscare.ui.prescription

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ai.PrescriptionItem
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun PrescriptionView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onScreenText : (String) -> Unit = {}
){
    val viewModel : PrescriptionViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val takePhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> bitmap?.let(viewModel::readPhoto) }

    // Também se pode escolher uma fotografia já tirada (útil no emulador)
    val pickPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { viewModel.readPhoto(context.loadBitmap(it)) } }

    LaunchedEffect(uiState.step) {
        onScreenText(
            when (uiState.step) {
                PrescriptionStep.FOTOGRAFAR -> "Fotografe a guia de tratamento ou a nota de alta. A fotografia nunca sai do telemóvel."
                PrescriptionStep.ANONIMIZADO -> "Retirámos os seus dados pessoais. Só isto segue para o servidor: ${uiState.sentText}"
                PrescriptionStep.REVER -> "Confirme se os dados lidos correspondem à sua receita. " +
                    uiState.items.joinToString(". ") { "${it.name} ${it.dose}, ${it.amount}, às ${it.time}" }
            }
        )
    }

    PrescriptionViewContent(
        modifier = modifier,
        uiState = uiState,
        onTakePhoto = { takePhoto.launch(null) },
        onPickPhoto = {
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onOrganize = viewModel::organize,
        onEdit = viewModel::editItem,
        onRemove = viewModel::removeItem,
        onListen = {
            Speaker.speak(uiState.items.joinToString(". ") {
                "${it.name} ${it.dose}. ${it.amount}. Às ${it.time}. ${it.instructions}"
            })
        },
        onConfirm = {
            viewModel.confirm {
                navController.popBackStack(Screen.Medications.route, inclusive = false)
            }
        }
    )
}

fun Context.loadBitmap(uri : Uri) : Bitmap {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, _, _ ->
            decoder.isMutableRequired = true
        }
    } else {
        @Suppress("DEPRECATION")
        MediaStore.Images.Media.getBitmap(contentResolver, uri)
    }
}

@Composable
fun PrescriptionViewContent(
    modifier: Modifier = Modifier,
    uiState : PrescriptionViewState = PrescriptionViewState(),
    onTakePhoto : () -> Unit = {},
    onPickPhoto : () -> Unit = {},
    onOrganize : () -> Unit = {},
    onEdit : (Int, PrescriptionItem) -> Unit = { _, _ -> },
    onRemove : (Int) -> Unit = {},
    onListen : () -> Unit = {},
    onConfirm : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (uiState.step) {
            PrescriptionStep.FOTOGRAFAR -> {
                Text(
                    "Fotografe a guia de tratamento ou a nota de alta.",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "O texto é lido no telemóvel e os seus dados pessoais são retirados antes de qualquer envio.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(modifier = Modifier.fillMaxWidth(), onClick = onTakePhoto) {
                    Text("Fotografar receita")
                }
                OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onPickPhoto) {
                    Text("Escolher fotografia")
                }
            }

            PrescriptionStep.ANONIMIZADO -> {
                Text("Retirado no telemóvel", style = MaterialTheme.typography.titleMedium)
                if (uiState.removed.isEmpty()) {
                    Text("Não encontrámos dados pessoais.", style = MaterialTheme.typography.bodyLarge)
                }
                uiState.removed.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge) }
                Text("Só isto segue para o servidor de IA", style = MaterialTheme.typography.titleMedium)
                Text(
                    uiState.sentText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOrganize,
                    enabled = !uiState.isLoading
                ) {
                    Text("Continuar")
                }
            }

            PrescriptionStep.REVER -> {
                Text(
                    "Confirme se os dados lidos correspondem à sua receita. Os lembretes só começam depois de confirmar.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
                uiState.items.forEachIndexed { index, item ->
                    PrescriptionItemCard(
                        item = item,
                        onChange = { onEdit(index, it) },
                        onRemove = { onRemove(index) }
                    )
                }
                uiState.organizedBy?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onConfirm,
                    enabled = uiState.items.isNotEmpty()
                ) {
                    Text("Está certo · ativar lembretes")
                }
                OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onListen) {
                    Text("Ouvir os dados")
                }
            }
        }
        if (uiState.isLoading) CircularProgressIndicator()
        uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
fun PrescriptionItemCard(
    item : PrescriptionItem,
    onChange : (PrescriptionItem) -> Unit,
    onRemove : () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = item.name,
            onValueChange = { onChange(item.copy(name = it)) },
            label = { Text("Medicamento") }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = item.dose,
                onValueChange = { onChange(item.copy(dose = it)) },
                label = { Text("Dosagem") }
            )
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = item.amount,
                onValueChange = { onChange(item.copy(amount = it)) },
                label = { Text("Quantidade") }
            )
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DayMoment.entries.forEach { moment ->
                FilterChip(
                    selected = item.moment == moment,
                    onClick = { onChange(item.copy(moment = moment)) },
                    label = { Text(moment.label) }
                )
            }
        }
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = item.time,
            onValueChange = { onChange(item.copy(time = it)) },
            label = { Text("Hora (ex.: 20:00)") }
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = item.instructions,
            onValueChange = { onChange(item.copy(instructions = it)) },
            label = { Text("Instrução") }
        )
        TextButton(onClick = onRemove) {
            Text("Não está na minha receita")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrescriptionViewPreview() {
    ULSCareTheme {
        PrescriptionViewContent(
            uiState = PrescriptionViewState(
                step = PrescriptionStep.REVER,
                items = listOf(
                    PrescriptionItem("Metformina", "850 mg", "1 comprimido", DayMoment.JANTAR, "20:00", "Tomar com a refeição")
                ),
                organizedBy = "Organizado pela IA a partir do texto sem dados pessoais."
            )
        )
    }
}
