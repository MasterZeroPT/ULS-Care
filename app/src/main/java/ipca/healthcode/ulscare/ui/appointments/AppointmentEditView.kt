package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun AppointmentEditView(
    appointmentId : String?,
    onBack : () -> Unit,
) {
    val viewModel : AppointmentEditViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val colors = Uls.colors

    LaunchedEffect(appointmentId) {
        viewModel.loadIfEditing(appointmentId)
    }

    FormScaffold(
        title = if (uiState.isEditing) "Editar consulta" else "Nova consulta",
        onBack = onBack,
        isSheet = true
    ) {
        Text(
            "Os dados ficam guardados apenas neste telemóvel.",
            style = Uls.type.sub,
            color = colors.ink2
        )
        Spacer(Modifier.height(14.dp))

        UlsCard {
            UlsTextField(
                label = "Nome da consulta",
                value = uiState.title,
                onValueChange = viewModel::updateTitle,
                placeholder = "Ex.: Consulta de Medicina Geral e Familiar"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Data",
                value = uiState.dateText,
                onValueChange = viewModel::updateDateText,
                placeholder = "Ex.: 28 nov"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Hora",
                value = uiState.timeText,
                onValueChange = viewModel::updateTimeText,
                placeholder = "Ex.: 10:30"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Local e médico (opcional)",
                value = uiState.place,
                onValueChange = viewModel::updatePlace,
                placeholder = "Ex.: USF Barcelos Saúde · Dr. Silva Santos"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Contacto da unidade (opcional)",
                value = uiState.contact,
                onValueChange = viewModel::updateContact,
                placeholder = "Ex.: 253 800 100",
                keyboardType = KeyboardType.Phone
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Notas para levar (opcional)",
                value = uiState.notes,
                onValueChange = viewModel::updateNotes,
                placeholder = "Ex.: Levar saco com as caixas e resumo",
                imeAction = ImeAction.Done,
                onImeAction = { viewModel.save(onBack) }
            )
        }

        if (uiState.error != null) {
            Spacer(Modifier.height(12.dp))
            NoticeBox(text = uiState.error!!, isError = true)
        }

        Spacer(Modifier.height(18.dp))
        PrimaryButton(
            text = if (uiState.isEditing) "Guardar alterações" else "Guardar consulta",
            icon = R.drawable.ph_check_bold,
            isLoading = uiState.isSaving,
            onClick = { viewModel.save(onBack) }
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton(
            text = "Cancelar",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.isEditing) {
            Spacer(Modifier.height(10.dp))
            TextButtonLink(
                text = "Apagar consulta",
                color = colors.red,
                onClick = { viewModel.delete(onBack) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
