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
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun AppointmentEditView(
    appointmentId : String?,
    onBack : () -> Unit,
) {
    val viewModel : AppointmentEditViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(appointmentId) {
        viewModel.loadIfEditing(appointmentId)
    }

    AppointmentEditContent(
        uiState = uiState,
        onBack = onBack,
        onTitleChange = viewModel::updateTitle,
        onDateTextChange = viewModel::updateDateText,
        onTimeTextChange = viewModel::updateTimeText,
        onPlaceChange = viewModel::updatePlace,
        onContactChange = viewModel::updateContact,
        onNotesChange = viewModel::updateNotes,
        onSave = { viewModel.save(onBack) },
        onDelete = { viewModel.delete(onBack) },
    )
}

@Composable
fun AppointmentEditContent(
    uiState : AppointmentEditViewState,
    onBack : () -> Unit = {},
    onTitleChange : (String) -> Unit = {},
    onDateTextChange : (String) -> Unit = {},
    onTimeTextChange : (String) -> Unit = {},
    onPlaceChange : (String) -> Unit = {},
    onContactChange : (String) -> Unit = {},
    onNotesChange : (String) -> Unit = {},
    onSave : () -> Unit = {},
    onDelete : () -> Unit = {},
) {
    val colors = Uls.colors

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
                onValueChange = onTitleChange,
                placeholder = "Ex.: Consulta de Medicina Geral e Familiar"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Data",
                value = uiState.dateText,
                onValueChange = onDateTextChange,
                placeholder = "Ex.: 28 nov"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Hora",
                value = uiState.timeText,
                onValueChange = onTimeTextChange,
                placeholder = "Ex.: 10:30"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Local e médico (opcional)",
                value = uiState.place,
                onValueChange = onPlaceChange,
                placeholder = "Ex.: USF Barcelos Saúde · Dr. Silva Santos"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Contacto da unidade (opcional)",
                value = uiState.contact,
                onValueChange = onContactChange,
                placeholder = "Ex.: 253 800 100",
                keyboardType = KeyboardType.Phone
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Notas para levar (opcional)",
                value = uiState.notes,
                onValueChange = onNotesChange,
                placeholder = "Ex.: Levar saco com as caixas e resumo",
                imeAction = ImeAction.Done,
                onImeAction = onSave
            )
        }

        uiState.error?.let { err ->
            Spacer(Modifier.height(12.dp))
            NoticeBox(text = err, isError = true)
        }

        Spacer(Modifier.height(18.dp))
        PrimaryButton(
            text = if (uiState.isEditing) "Guardar alterações" else "Guardar consulta",
            icon = R.drawable.ph_check_bold,
            isLoading = uiState.isSaving,
            onClick = onSave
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
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@UlsLightDarkPreview
@Composable
fun AppointmentEditViewPreview() {
    ULSCareTheme {
        AppointmentEditContent(
            uiState = AppointmentEditViewState(
                title = "Consulta de Medicina Geral e Familiar",
                dateText = "28 nov",
                timeText = "10:30",
                place = "USF Barcelos Saúde · Dr. Silva Santos",
                contact = "253 800 100",
                notes = "Levar saco com as caixas e resumo de 1 página",
                isEditing = true,
            )
        )
    }
}
