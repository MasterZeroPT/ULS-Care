package ipca.healthcode.ulscare.ui.boxes

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.ToggleRow
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.theme.Uls

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditMedicationView(
    medicationId : String?,
    onBack : () -> Unit,
    onDuplicate : () -> Unit,
    onSaved : () -> Unit,
) {
    val viewModel : AddEditMedicationViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val colors = Uls.colors
    val context = LocalContext.current

    LaunchedEffect(medicationId) {
        viewModel.loadIfEditing(medicationId)
    }

    FormScaffold(
        title = if (uiState.isEditing) "Editar caixa" else "Adicionar caixa",
        onBack = onBack,
        isSheet = true
    ) {
        if (!uiState.isEditing) {
            SecondaryButton(
                text = "Fotografar caixa ou receita",
                icon = R.drawable.ph_camera_fill,
                onClick = {
                    Toast.makeText(context, "A câmara e leitura chegam na Fase 2.", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
        }

        UlsCard {
            UlsTextField(
                label = "Nome comercial na embalagem",
                value = uiState.name,
                onValueChange = viewModel::updateName,
                placeholder = "Ex.: Ben-u-ron 500 mg"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Princípio ativo (substância ativa)",
                value = uiState.activeIngredient,
                onValueChange = viewModel::updateActiveIngredient,
                placeholder = "Ex.: Paracetamol"
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Serve para avisar se já tiver outra caixa com a mesma substância ativa.",
                style = Uls.type.foot,
                color = colors.ink3
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Dosagem",
                value = uiState.strength,
                onValueChange = viewModel::updateStrength,
                placeholder = "Ex.: 500 mg"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Para que serve (opcional)",
                value = uiState.purpose,
                onValueChange = viewModel::updatePurpose,
                placeholder = "Ex.: Dor ou febre"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Posologia / Instrução de toma",
                value = uiState.dose,
                onValueChange = viewModel::updateDose,
                placeholder = "Ex.: 1 comprimido ao pequeno-almoço"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Notas ou cuidados (opcional)",
                value = uiState.instructions,
                onValueChange = viewModel::updateInstructions,
                placeholder = "Ex.: Tomar após a refeição"
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Comprimidos em casa",
                value = uiState.stockQtyText,
                onValueChange = viewModel::updateStockQty,
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        }

        Spacer(Modifier.height(14.dp))
        GroupedList {
            ToggleRow(
                title = "Toma apenas se necessário",
                subtitle = "Sem alarme diário (ex.: dor ou febre)",
                checked = uiState.asNeeded,
                onCheckedChange = viewModel::setAsNeeded
            )
        }

        if (!uiState.asNeeded) {
            Spacer(Modifier.height(14.dp))
            UlsCard {
                Text("Momentos e horários", style = Uls.type.headline, color = colors.ink)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DayMoment.entries.forEach { moment ->
                        val selected = moment in uiState.moments
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(Capsule)
                                .background(if (selected) colors.accent else colors.fill)
                                .pressable(onClick = { viewModel.toggleMoment(moment) })
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${moment.label} · ${moment.defaultTime}",
                                style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) colors.onAccent else colors.ink
                            )
                        }
                    }
                }

                if (uiState.times.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text("Horas escolhidas (toque para remover)", style = Uls.type.foot, color = colors.ink3)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.times.forEach { time ->
                            Row(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(Capsule)
                                    .background(colors.accentTint)
                                    .border(1.dp, colors.accent.copy(alpha = 0.25f), Capsule)
                                    .pressable(onClick = { viewModel.removeTime(time) })
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(time, style = Uls.type.bodyStrong, color = colors.accent)
                                Icon(painterResource(R.drawable.ph_x_bold), contentDescription = "Remover $time", tint = colors.accent, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UlsTextField(
                        label = "Outra hora (HH:mm)",
                        value = uiState.newTimeInput,
                        onValueChange = viewModel::updateNewTimeInput,
                        placeholder = "14:30",
                        imeAction = ImeAction.Done,
                        onImeAction = viewModel::addCustomTime,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "Juntar",
                        onClick = viewModel::addCustomTime,
                        modifier = Modifier.width(104.dp)
                    )
                }
            }
        }

        if (uiState.error != null) {
            Spacer(Modifier.height(12.dp))
            NoticeBox(text = uiState.error!!, isError = true)
        }

        Spacer(Modifier.height(18.dp))
        PrimaryButton(
            text = if (uiState.isEditing) "Guardar alterações" else "Guardar caixa",
            icon = R.drawable.ph_check_bold,
            onClick = { viewModel.save(onSaved = onSaved, onDuplicate = onDuplicate) }
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton(
            text = "Cancelar",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
