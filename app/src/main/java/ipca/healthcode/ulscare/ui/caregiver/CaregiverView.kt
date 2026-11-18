package ipca.healthcode.ulscare.ui.caregiver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.models.CareLink
import ipca.healthcode.ulscare.models.CareLinkStatus
import ipca.healthcode.ulscare.models.CarePermission
import ipca.healthcode.ulscare.ui.components.MenuRow
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun CaregiverView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onScreenText : (String) -> Unit = {}
){
    val viewModel : CaregiverViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchLinks()
        onScreenText("De quem vai cuidar? Pode também convidar quem o ajuda.")
    }

    CaregiverViewContent(
        modifier = modifier,
        uiState = uiState,
        onInviteEmail = viewModel::editInviteEmail,
        onPermission = viewModel::togglePermission,
        onInvite = viewModel::invite,
        onAnswer = viewModel::answerInvite,
        onRevoke = viewModel::askRevoke,
        onOpenPerson = { link ->
            navController.navigate(
                Screen.PatientMedications.route
                    .replace("{patientId}", link.patientId ?: "")
                    .replace("{patientName}", link.patientName ?: "")
            )
        }
    )

    uiState.linkToRevoke?.let { link ->
        AlertDialog(
            onDismissRequest = { viewModel.askRevoke(null) },
            title = { Text("Terminar a partilha?") },
            text = {
                Text("${link.caregiverEmail} deixa de ver e registar a sua informação. " +
                        "O que já foi visto não é apagado do telemóvel dessa pessoa.")
            },
            confirmButton = {
                Button(onClick = viewModel::confirmRevoke) { Text("Terminar partilha") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.askRevoke(null) }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun CaregiverViewContent(
    modifier: Modifier = Modifier,
    uiState : CaregiverViewState = CaregiverViewState(),
    onInviteEmail : (String) -> Unit = {},
    onPermission : (CarePermission) -> Unit = {},
    onInvite : () -> Unit = {},
    onAnswer : (CareLink, Boolean) -> Unit = { _, _ -> },
    onRevoke : (CareLink) -> Unit = {},
    onOpenPerson : (CareLink) -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "De quem vai cuidar?",
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleLarge
        )
        if (uiState.peopleICare.isEmpty()) {
            Text(
                "Ainda ninguém o convidou. Peça ao utente para o convidar com o seu email.",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        uiState.peopleICare.forEach { link ->
            if (link.status == CareLinkStatus.PENDENTE.name) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("${link.patientName} convidou-o para acompanhar:", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        link.permissions?.joinToString(", ") { permission ->
                            CarePermission.entries.find { it.name == permission }?.label ?: permission
                        } ?: "",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onAnswer(link, true) }) { Text("Aceitar") }
                        OutlinedButton(onClick = { onAnswer(link, false) }) { Text("Recusar") }
                    }
                }
            } else if (link.status == CareLinkStatus.ATIVA.name) {
                MenuRow(
                    icon = R.drawable.ic_person,
                    title = link.patientName ?: "",
                    subtitle = "Ver caixas e registar tomas",
                    onClick = { onOpenPerson(link) }
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Quem me ajuda", style = MaterialTheme.typography.titleLarge)
            Text("Convide um familiar e escolha o que ele pode fazer.", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = uiState.inviteEmail,
                onValueChange = onInviteEmail,
                label = { Text("Email do cuidador") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            CarePermission.entries.forEach { permission ->
                FilterChip(
                    selected = uiState.invitePermissions.contains(permission),
                    onClick = { onPermission(permission) },
                    label = { Text(permission.label) }
                )
            }
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(modifier = Modifier.fillMaxWidth(), onClick = onInvite) {
                Text("Enviar convite")
            }
            uiState.myCaregivers.forEach { link ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(link.caregiverEmail ?: "", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            CareLinkStatus.entries.find { it.name == link.status }?.label ?: "",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (link.status == CareLinkStatus.ATIVA.name || link.status == CareLinkStatus.PENDENTE.name) {
                        TextButton(onClick = { onRevoke(link) }) { Text("Terminar") }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CaregiverViewPreview() {
    ULSCareTheme {
        CaregiverViewContent(
            uiState = CaregiverViewState(
                peopleICare = listOf(
                    CareLink(patientName = "Maria", status = CareLinkStatus.ATIVA.name),
                    CareLink(patientName = "António", status = CareLinkStatus.PENDENTE.name,
                        permissions = listOf(CarePermission.VER_MEDICACAO.name))
                ),
                myCaregivers = listOf(
                    CareLink(caregiverEmail = "filho@exemplo.pt", status = CareLinkStatus.ATIVA.name)
                )
            )
        )
    }
}
