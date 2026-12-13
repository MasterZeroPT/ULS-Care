package ipca.healthcode.ulscare.ui.senior

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.LargeTitle
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SpeakIconButton
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.boxColorLabelPt

// Separador «Caixas» do perfil Sénior: 1 coluna, letra grande, finalidade clara e botão «Ouvir» por caixa.
@Composable
fun SeniorBoxesView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onLargeText : (Boolean) -> Unit,
    onMedicationDetail : (String) -> Unit,
    onAddMedication : () -> Unit,
) {
    val viewModel : SeniorBoxesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    SeniorBoxesContent(
        uiState = uiState,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
        onLargeText = onLargeText,
        onMedicationDetail = onMedicationDetail,
        onAddMedication = onAddMedication,
    )
}

@Composable
fun SeniorBoxesContent(
    uiState : SeniorBoxesViewState,
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onLargeText : (Boolean) -> Unit = {},
    onMedicationDetail : (String) -> Unit = {},
    onAddMedication : () -> Unit = {},
) {
    val colors = Uls.colors
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .profileWash()
            .verticalScroll(scrollState)
    ) {
        ScreenHeader(
            eyebrow = "Caixas",
            subtitle = "Os meus medicamentos",
            initials = settings.initials,
            onSearch = onSearch,
            onProfile = onProfile,
        )

        LargeTitle("As minhas caixas")

        FixedTextSize {
            Row(
                modifier = Modifier
                    .padding(horizontal = Uls.metrics.screenPadding)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpeakPill(speechText = uiState.speechSummary)
                GlassPill(
                    text = "Letra maior",
                    prefix = "A+",
                    selected = settings.largeText,
                    onClick = { onLargeText(!settings.largeText) },
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = Uls.metrics.screenPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!uiState.isLoading && uiState.active.isEmpty() && uiState.paused.isEmpty()) {
                EmptyState(
                    icon = R.drawable.ph_package_fill,
                    title = "A sua lista está vazia",
                    text = "Os medicamentos, suplementos e chás que toma ficam guardados só neste telemóvel.",
                    showGhostBox = true,
                    ctaLabel = "Adicionar caixa",
                    onCta = onAddMedication,
                )
            } else {
                uiState.active.forEach { med ->
                    SeniorMedicationCard(
                        med = med,
                        onClick = { onMedicationDetail(med.id) },
                    )
                }

                if (uiState.paused.isNotEmpty()) {
                    SectionHeader("Suspensos ou terminados")
                    uiState.paused.forEach { med ->
                        SeniorMedicationCard(
                            med = med,
                            onClick = { onMedicationDetail(med.id) },
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                PrimaryButton(
                    text = "Adicionar nova caixa",
                    icon = R.drawable.ph_camera_fill,
                    onClick = onAddMedication,
                )
            }
        }

        Spacer(Modifier.height(bottomPadding + 20.dp))
    }
}

@Composable
private fun SeniorMedicationCard(
    med : Medication,
    onClick : () -> Unit,
) {
    val colors = Uls.colors
    val title = med.activeIngredient.ifBlank { med.name }
    val meta = listOf(med.strength, boxColorLabelPt(med.colorHex))
        .filter { it.isNotBlank() }
        .joinToString(" · ")
    val days = med.daysRemaining()
    val isLow = days != null && days <= med.stockAlertAt

    UlsCard(onClick = onClick, contentPadding = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MedBoxArt(
                bandColor = Color(med.colorHex),
                strength = med.strength,
                width = 56.dp,
                height = 64.dp,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = Uls.type.title.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                )
                if (meta.isNotBlank()) {
                    Text(meta, style = Uls.type.sub, color = colors.ink2)
                }
            }
            SpeakIconButton(
                speechText = SeniorBoxesViewModel.medicationSpeech(med),
                contentDescription = "Ouvir informações de $title",
            )
        }

        if (med.purpose.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Para: ${med.purpose}",
                style = Uls.type.bodyStrong,
                color = colors.ink,
            )
        }

        Spacer(Modifier.height(6.dp))
        Text(med.dose, style = Uls.type.body, color = colors.ink2)

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(thickness = 0.5.dp, color = colors.sep)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val stockLabel = when {
                days == null -> "${med.stockQty} unidades em casa"
                days == 0 -> "Acabou em casa"
                days == 1 -> "Dá para 1 dia"
                else -> "Dá para $days dias"
            }
            BadgePill(
                text = stockLabel,
                color = if (isLow) colors.orange else colors.accent,
                background = if (isLow) colors.orangeTint else colors.accentTint,
            )
            if (med.times.isNotEmpty() && !med.asNeeded) {
                Text(
                    text = med.times.joinToString(" · "),
                    style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink2,
                )
            } else if (med.asNeeded) {
                Text("Se necessário", style = Uls.type.sub, color = colors.ink2)
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun SeniorBoxesViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        SeniorBoxesContent(
            uiState = SeniorBoxesViewState(
                active = PreviewFixtures.medications,
                paused = listOf(PreviewFixtures.pausedMedication),
                speechSummary = "Tem 3 caixas ativas.",
                isLoading = false,
            ),
            settings = PreviewFixtures.seniorSettings,
            bottomPadding = 120.dp,
        )
    }
}
