package ipca.healthcode.ulscare.ui.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.ocr.ScanOrigin
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.Capsule
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.ToggleRow
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

// Revisão humana obrigatória pós-leitura (fiel ao mockup claro-adult-review.png e diagrama 05).
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScanReviewView(
    onBack : () -> Unit,
    onRetryCamera : () -> Unit,
    onManualEntry : () -> Unit,
    onSaved : () -> Unit,
    onDuplicate : () -> Unit,
) {
    val viewModel : ScanReviewViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    ScanReviewContent(
        uiState = uiState,
        onBack = { viewModel.cancel(onBack) },
        onRetryCamera = { viewModel.cancel(onRetryCamera) },
        onManualEntry = { viewModel.cancel(onManualEntry) },
        onNameChange = viewModel::updateName,
        onActiveIngredientChange = viewModel::updateActiveIngredient,
        onStrengthChange = viewModel::updateStrength,
        onDoseChange = viewModel::updateDose,
        onAsNeededChange = viewModel::setAsNeeded,
        onToggleMoment = viewModel::toggleMoment,
        onToggleHumanConfirmation = viewModel::toggleHumanConfirmation,
        onConfirmAndCompare = {
            viewModel.confirmAndCompare(
                onSaved = onSaved,
                onDuplicate = onDuplicate,
            )
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScanReviewContent(
    uiState : ScanReviewViewState,
    onBack : () -> Unit = {},
    onRetryCamera : () -> Unit = {},
    onManualEntry : () -> Unit = {},
    onNameChange : (String) -> Unit = {},
    onActiveIngredientChange : (String) -> Unit = {},
    onStrengthChange : (String) -> Unit = {},
    onDoseChange : (String) -> Unit = {},
    onAsNeededChange : (Boolean) -> Unit = {},
    onToggleMoment : (DayMoment) -> Unit = {},
    onToggleHumanConfirmation : () -> Unit = {},
    onConfirmAndCompare : () -> Unit = {},
) {
    val colors = Uls.colors

    FormScaffold(
        title = "Conferir a leitura",
        onBack = onBack,
        isSheet = true,
    ) {
        // Banner âmbar de revisão obrigatória (claro-adult-review.png)
        UlsCard(
            containerColor = colors.cardAmber,
            contentPadding = 16.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Conferir dados lidos", style = Uls.type.headline, color = colors.ink)
                BadgePill(
                    text = uiState.origin.badgeLabel,
                    color = colors.accent,
                    background = colors.accentTint,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "A leitura da câmara pode ter falhas. Verifique se os dados coincidem com a receita física original.",
                style = Uls.type.sub,
                color = colors.orange,
            )
            if (!uiState.expiryDate.isNullOrBlank() || !uiState.batchNumber.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                val meta = buildList {
                    uiState.expiryDate?.let { add("Validade: $it") }
                    uiState.batchNumber?.let { add("Lote: $it") }
                }.joinToString(" · ")
                Text(meta, style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold), color = colors.ink2)
            }
        }

        if (uiState.removedPersonalData.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            NoticeBox(
                text = "Privacidade local: removidos automaticamente do texto: ${uiState.removedPersonalData.joinToString(", ")}.",
                isError = false,
            )
        }

        if (uiState.lowConfidence) {
            Spacer(Modifier.height(12.dp))
            UlsCard(contentPadding = 14.dp) {
                Text(
                    "Alguns campos ficaram por preencher. Pode completar abaixo, tentar ler novamente ou escrever à mão.",
                    style = Uls.type.sub,
                    color = colors.ink2,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SecondaryButton(
                        text = "Tentar novamente",
                        icon = R.drawable.ph_arrows_clockwise_bold,
                        onClick = onRetryCamera,
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryButton(
                        text = "Escrever à mão",
                        onClick = onManualEntry,
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Cartão principal de campos editáveis + confirmação humana (claro-adult-review.png)
        UlsCard {
            UlsTextField(
                label = "Nome comercial na embalagem",
                value = uiState.name,
                onValueChange = onNameChange,
                placeholder = "Ex.: Paracetamol · Caixa D",
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Princípio ativo (substância ativa)",
                value = uiState.activeIngredient,
                onValueChange = onActiveIngredientChange,
                placeholder = "Ex.: Paracetamol",
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "O princípio ativo é a substância que atua no organismo (ex.: Paracetamol, Losartan).",
                style = Uls.type.foot,
                color = colors.ink3,
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Dosagem",
                value = uiState.strength,
                onValueChange = onStrengthChange,
                placeholder = "Ex.: 500 mg",
            )
            Spacer(Modifier.height(14.dp))
            UlsTextField(
                label = "Posologia / Instrução de toma",
                value = uiState.dose,
                onValueChange = onDoseChange,
                placeholder = "Ex.: 1 comprimido de 8/8h se dor ou febre",
            )

            Spacer(Modifier.height(16.dp))
            GroupedList {
                ToggleRow(
                    title = "Toma apenas se necessário",
                    subtitle = "Sem alarme diário (ex.: dor ou febre)",
                    checked = uiState.asNeeded,
                    onCheckedChange = onAsNeededChange,
                )
            }

            if (!uiState.asNeeded) {
                Spacer(Modifier.height(12.dp))
                Text("Horários de lembrete", style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold), color = colors.ink2)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DayMoment.entries.forEach { moment ->
                        val isSelected = moment in uiState.moments
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(Capsule)
                                .background(if (isSelected) colors.accent else colors.fill)
                                .pressable(onClick = { onToggleMoment(moment) })
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${moment.label} · ${moment.defaultTime}",
                                style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isSelected) colors.onAccent else colors.ink,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            // Checkbox circular obrigatório de revisão humana (claro-adult-review.png, alvo >= 48 dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .pressable(
                        onClick = onToggleHumanConfirmation,
                        role = Role.Checkbox,
                        pressedScale = 0.99f,
                    )
                    .semantics { toggleableState = ToggleableState(uiState.confirmedByHuman) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (uiState.confirmedByHuman) colors.accent else colors.surface)
                        .border(
                            width = 2.dp,
                            color = if (uiState.confirmedByHuman) colors.accent else colors.ink3,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uiState.confirmedByHuman) {
                        Icon(
                            painterResource(R.drawable.ph_check_bold),
                            contentDescription = null,
                            tint = colors.onAccent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                            append("Conferi pessoalmente estes dados ")
                        }
                        append("com a receita física original ou com o farmacêutico.")
                    },
                    style = Uls.type.sub,
                    color = colors.ink2,
                    modifier = Modifier.weight(1f),
                )
            }

            uiState.error?.let { err ->
                Spacer(Modifier.height(12.dp))
                NoticeBox(text = err, isError = true)
            }

            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text = "Comparar com a lista existente",
                icon = R.drawable.ph_shield_check_fill,
                enabled = uiState.confirmedByHuman,
                onClick = onConfirmAndCompare,
            )
            Spacer(Modifier.height(8.dp))
            TextButtonLink(
                text = "Cancelar",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@UlsLightDarkPreview
@Composable
fun ScanReviewViewPreview() {
    ULSCareTheme {
        ScanReviewContent(
            uiState = ScanReviewViewState(
                origin = ScanOrigin.DATAMATRIX,
                mode = ScanMode.CODE,
                name = "Ben-u-ron 500 mg",
                activeIngredient = "Paracetamol",
                strength = "500 mg",
                dose = "1 comprimido de 8/8h se dor ou febre",
                expiryDate = "09/2027",
                batchNumber = "L4821A",
                removedPersonalData = listOf("n.º de utente"),
                confirmedByHuman = true,
                hasDraft = true,
            )
        )
    }
}
