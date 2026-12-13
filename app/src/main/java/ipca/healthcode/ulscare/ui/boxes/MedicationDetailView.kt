package ipca.healthcode.ulscare.ui.boxes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.LessonsRepository
import ipca.healthcode.ulscare.toTimeHHmm
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GlassIconButton
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SegmentedBar
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls

@Composable
fun MedicationDetailView(
    medicationId : String,
    onBack : () -> Unit,
    onEdit : (String) -> Unit,
    onGuide : (String) -> Unit,
    onStock : () -> Unit,
) {
    val viewModel : MedicationDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(medicationId) {
        viewModel.load(medicationId)
    }

    MedicationDetailContent(
        uiState = uiState,
        onBack = onBack,
        onEdit = onEdit,
        onGuide = onGuide,
        onStock = onStock,
        onSuspend = viewModel::suspend,
        onResume = viewModel::resume,
        onRequestFinishConfirmation = viewModel::requestFinishConfirmation,
        onConfirmFinish = viewModel::finish,
    )
}

@Composable
fun MedicationDetailContent(
    uiState : MedicationDetailViewState,
    onBack : () -> Unit = {},
    onEdit : (String) -> Unit = {},
    onGuide : (String) -> Unit = {},
    onStock : () -> Unit = {},
    onSuspend : () -> Unit = {},
    onResume : () -> Unit = {},
    onRequestFinishConfirmation : (Boolean) -> Unit = {},
    onConfirmFinish : () -> Unit = {},
) {
    val colors = Uls.colors

    val med = uiState.medication
    FormScaffold(
        title = med?.activeIngredient?.ifBlank { med.name } ?: "Medicamento",
        onBack = onBack,
        actions = {
            if (med != null) {
                GlassIconButton(
                    icon = R.drawable.ph_pencil_simple_fill,
                    contentDescription = "Editar caixa",
                    onClick = { onEdit(med.id) },
                    size = 44.dp
                )
            }
        }
    ) {
        if (med == null) return@FormScaffold

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                med.purpose.ifBlank { med.status.label },
                style = Uls.type.sub,
                color = colors.ink2,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            val schedule = if (med.asNeeded) "apenas se necessário" else med.times.joinToString(" e ")
            SpeakPill(
                speechText = "${med.name} ${med.strength}. ${med.dose}. Horário: $schedule. " +
                    "${med.instructions} Em casa: ${med.stockQty} unidades.",
                compact = true,
            )
        }

        val (statusColor, statusBg) = when (med.status) {
            MedicationStatus.ATIVO -> colors.green to colors.greenTint
            MedicationStatus.SUSPENSO -> colors.orange to colors.orangeTint
            MedicationStatus.TERMINADO -> colors.ink2 to colors.fill
        }

        UlsCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    BadgePill(text = med.status.label, color = statusColor, background = statusBg)
                    Spacer(Modifier.height(10.dp))
                    Text("${med.name}", style = Uls.type.title, color = colors.ink)
                    if (med.strength.isNotBlank()) {
                        Text("Dosagem: ${med.strength}", style = Uls.type.sub, color = colors.ink2)
                    }
                    if (med.purpose.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Para que serve: ${med.purpose}", style = Uls.type.sub, color = colors.ink2)
                    }
                }
                MedBoxArt(bandColor = Color(med.colorHex), strength = med.strength)
            }

            Spacer(Modifier.height(14.dp))
            Text("Posologia", style = Uls.type.foot, color = colors.ink3)
            Text(med.dose, style = Uls.type.bodyStrong, color = colors.ink)

            Spacer(Modifier.height(10.dp))
            Text("Horário", style = Uls.type.foot, color = colors.ink3)
            Text(
                if (med.asNeeded) "Apenas se necessário"
                else med.times.joinToString(" · ").ifBlank { "Sem horários definidos" },
                style = Uls.type.bodyStrong,
                color = colors.ink
            )

            if (med.instructions.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text("Notas", style = Uls.type.foot, color = colors.ink3)
                Text(med.instructions, style = Uls.type.sub, color = colors.ink2)
            }

            if (med.source.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(med.source, style = Uls.type.foot, color = colors.ink3)
            }
        }

        Spacer(Modifier.height(12.dp))
        UlsCard(onClick = onStock) {
            val days = med.daysRemaining()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Em casa", style = Uls.type.headline, color = colors.ink)
                    Text(
                        if (days != null) "${med.stockQty} unidades · dá para $days dias"
                        else "${med.stockQty} unidades disponíveis",
                        style = Uls.type.sub,
                        color = colors.ink2
                    )
                }
                Text("Gerir", style = Uls.type.bodyStrong, color = colors.accent)
            }
            Spacer(Modifier.height(10.dp))
            SegmentedBar(days = days)
        }

        val guideId = LessonsRepository.guideIdFor(med)
        if (guideId != null) {
            Spacer(Modifier.height(14.dp))
            SecondaryButton(
                text = "Explicar este medicamento",
                icon = R.drawable.ph_book_open_text_fill,
                onClick = { onGuide(guideId) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(10.dp))
        when (med.status) {
            MedicationStatus.ATIVO -> {
                SecondaryButton(
                    text = "Suspender temporariamente",
                    onClick = onSuspend,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Deixei de tomar",
                    tint = colors.red,
                    onClick = { onRequestFinishConfirmation(true) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            MedicationStatus.SUSPENSO -> {
                PrimaryButton(
                    text = "Retomar medicação",
                    icon = R.drawable.ph_check_bold,
                    onClick = onResume
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Deixei de tomar",
                    tint = colors.red,
                    onClick = { onRequestFinishConfirmation(true) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            MedicationStatus.TERMINADO -> {
                PrimaryButton(
                    text = "Reativar medicação",
                    onClick = onResume
                )
            }
        }

        if (uiState.confirmFinish) {
            Spacer(Modifier.height(12.dp))
            NoticeBox(
                text = "Tem a certeza que deixou de tomar esta caixa? Os lembretes serão desligados e a caixa passa para Terminados.",
                isError = true
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(
                    text = "Cancelar",
                    onClick = { onRequestFinishConfirmation(false) },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Confirmar",
                    tint = colors.red,
                    onClick = onConfirmFinish,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        SectionHeader("Registos recentes")
        if (uiState.intakes.isEmpty()) {
            UlsCard {
                Text("Ainda sem registos de tomas para esta caixa.", style = Uls.type.sub, color = colors.ink2)
            }
        } else {
            GroupedList {
                uiState.intakes.forEachIndexed { index, intake ->
                    if (index > 0) RowDivider()
                    val timeAt = intake.registeredAt.toTimeHHmm()
                    ListRow(
                        title = "${intake.date} · ${intake.time}",
                        subtitle = if (intake.reason.isNotBlank()) "${intake.reason} (${intake.registeredBy})" else "Registado às $timeAt (${intake.registeredBy})",
                        value = intake.status.label,
                        titleColor = when (intake.status) {
                            IntakeStatus.TOMADA -> colors.green
                            IntakeStatus.NAO_TOMADA -> colors.red
                            IntakeStatus.DUVIDA -> colors.orange
                        }
                    )
                }
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun MedicationDetailViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        MedicationDetailContent(
            uiState = MedicationDetailViewState(
                medication = PreviewFixtures.medications.first(),
                intakes = listOf(PreviewFixtures.takenMorningIntake),
            )
        )
    }
}
