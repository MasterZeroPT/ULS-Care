package ipca.healthcode.ulscare.ui.appointments

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SpeakPill
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun SummaryView(
    settings : UserSettings,
    onBack : () -> Unit,
) {
    val viewModel : SummaryViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val displayName = settings.name.ifBlank { "Utente" }

    SummaryContent(
        uiState = uiState,
        settings = settings,
        onBack = onBack,
        onShare = {
            val plainText = buildSummaryPlainText(displayName, uiState)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Resumo para a consulta · ULS-Care")
                putExtra(Intent.EXTRA_TEXT, plainText)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Partilhar / Guardar resumo"))
        },
        onSaveClinicalNotes = viewModel::saveClinicalNotes,
    )
}

@Composable
fun SummaryContent(
    uiState : SummaryViewState,
    settings : UserSettings,
    onBack : () -> Unit = {},
    onShare : () -> Unit = {},
    onSaveClinicalNotes : (allergies : String, supplements : String) -> Unit = { _, _ -> },
) {
    val colors = Uls.colors
    val displayName = settings.name.ifBlank { "Utente" }
    var editingNotes by rememberSaveable { mutableStateOf(false) }
    var allergiesDraft by remember(uiState.allergiesInput) { mutableStateOf(uiState.allergiesInput) }
    var supplementsDraft by remember(uiState.supplementsInput) { mutableStateOf(uiState.supplementsInput) }
    LaunchedEffect(uiState.allergiesInput, uiState.supplementsInput) {
        if (!editingNotes) {
            allergiesDraft = uiState.allergiesInput
            supplementsDraft = uiState.supplementsInput
        }
    }

    FormScaffold(title = "Resumo para a consulta", onBack = onBack) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Uma página para mostrar ao médico ou enfermeiro",
                style = Uls.type.sub,
                color = colors.ink2,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            SpeakPill(
                speechText = buildSummarySpeech(displayName, uiState),
                compact = true,
            )
        }

        Spacer(Modifier.height(14.dp))

        UlsCard(contentPadding = 18.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        "ULS-Care · Resumo pessoal de consulta",
                        style = Uls.type.headline,
                        color = colors.ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Unidade Local de Saúde de Barcelos/Esposende",
                        style = Uls.type.foot,
                        color = colors.ink2
                    )
                }
                BadgePill(
                    text = "Pronto a mostrar",
                    color = colors.accent,
                    background = colors.accentTint
                )
            }

            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.sep))
            Spacer(Modifier.height(12.dp))

            // Identificação mínima RGPD (nunca n.º de SNS, idade nem nome completo)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(UlsShapes.small)
                    .background(colors.surface2)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SummaryKeyValueLine("Utente", displayName)
                val apt = uiState.nextAppointment
                if (apt != null) {
                    val datePart = listOf(apt.dateText, apt.timeText)
                        .filter { it.isNotBlank() }
                        .joinToString(" às ")
                    val aptText = listOf(apt.title, datePart)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                    SummaryKeyValueLine("Consulta", aptText)
                }
                SummaryKeyValueLine("Alergias", uiState.allergiesDisplay)
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Medicamentos em utilização habitual:",
                style = Uls.type.headline,
                color = colors.ink
            )
            Spacer(Modifier.height(8.dp))

            if (uiState.activeMedications.isEmpty()) {
                Text(
                    "Sem medicamentos ativos registados.",
                    style = Uls.type.sub,
                    color = colors.ink2
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.activeMedications.forEach { med ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(UlsShapes.small)
                                .border(1.dp, colors.sep, UlsShapes.small)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.ink)) {
                                        append(medDisplayTitle(med))
                                    }
                                    append(" — ${med.dose} (${medScheduleText(med)})")
                                },
                                style = Uls.type.sub,
                                color = colors.ink2
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Suplementos e chás:",
                style = Uls.type.headline,
                color = colors.ink
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (uiState.supplementsDisplay.isEmpty()) {
                    "Sem suplementos ou chás registados."
                } else {
                    uiState.supplementsDisplay.joinToString(", ")
                },
                style = Uls.type.sub,
                color = colors.ink2
            )

            Spacer(Modifier.height(16.dp))
            Text(
                "Dúvidas para esclarecer na consulta:",
                style = Uls.type.headline,
                color = colors.ink
            )
            Spacer(Modifier.height(8.dp))

            if (uiState.pendingQuestions.isEmpty()) {
                Text(
                    "Sem dúvidas pendentes.",
                    style = Uls.type.sub,
                    color = colors.ink2
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.pendingQuestions.forEach { question ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(UlsShapes.small)
                                .background(colors.orangeTint)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "• ${question.text}",
                                style = Uls.type.sub.copy(fontWeight = FontWeight.Medium),
                                color = colors.ink
                            )
                            if (question.context.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = question.context,
                                    style = Uls.type.foot,
                                    color = colors.ink2
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = "Partilhar / Guardar resumo",
            icon = R.drawable.ph_download_simple_bold,
            onClick = onShare
        )
        Spacer(Modifier.height(10.dp))
        if (!editingNotes) {
            SecondaryButton(
                text = "Editar alergias e suplementos",
                onClick = { editingNotes = true },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            UlsCard(contentPadding = 16.dp) {
                UlsTextField(
                    label = "Alergias conhecidas (opcional)",
                    value = allergiesDraft,
                    onValueChange = { allergiesDraft = it },
                    placeholder = "Ex.: Penicilina · Nenhuma conhecida"
                )
                Spacer(Modifier.height(12.dp))
                UlsTextField(
                    label = "Suplementos e chás (opcional)",
                    value = supplementsDraft,
                    onValueChange = { supplementsDraft = it },
                    placeholder = "Separados por vírgula (ex.: Camomila)",
                    imeAction = ImeAction.Done,
                    onImeAction = {
                        onSaveClinicalNotes(allergiesDraft, supplementsDraft)
                        editingNotes = false
                    }
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = "Cancelar",
                        onClick = {
                            allergiesDraft = uiState.allergiesInput
                            supplementsDraft = uiState.supplementsInput
                            editingNotes = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryButton(
                        text = "Guardar",
                        onClick = {
                            onSaveClinicalNotes(allergiesDraft, supplementsDraft)
                            editingNotes = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryKeyValueLine(label : String, value : String) {
    val colors = Uls.colors
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.ink)) {
                append("$label: ")
            }
            append(value)
        },
        style = Uls.type.sub,
        color = colors.ink2
    )
}

private fun medDisplayTitle(med : Medication) : String =
    listOf(med.activeIngredient.ifBlank { med.name }, med.strength)
        .filter { it.isNotBlank() }
        .joinToString(" ")

private fun medScheduleText(med : Medication) : String =
    if (med.asNeeded) "Se necessário" else med.times.joinToString(" e ").ifBlank { "Conforme indicação" }

private fun buildSummaryPlainText(displayName : String, state : SummaryViewState) : String = buildString {
    appendLine("ULS-Care · Resumo pessoal de consulta")
    appendLine("Unidade Local de Saúde de Barcelos/Esposende")
    appendLine()
    appendLine("Utente: $displayName")
    state.nextAppointment?.let { apt ->
        val datePart = listOf(apt.dateText, apt.timeText).filter { it.isNotBlank() }.joinToString(" às ")
        appendLine("Consulta: ${listOf(apt.title, datePart).filter { it.isNotBlank() }.joinToString(" · ")}")
    }
    appendLine("Alergias: ${state.allergiesDisplay}")
    appendLine()
    appendLine("Medicamentos em utilização habitual:")
    if (state.activeMedications.isEmpty()) {
        appendLine("- Sem medicamentos ativos registados.")
    } else {
        state.activeMedications.forEach { med ->
            appendLine("- ${medDisplayTitle(med)} — ${med.dose} (${medScheduleText(med)})")
        }
    }
    appendLine()
    appendLine("Suplementos e chás:")
    appendLine(
        if (state.supplementsDisplay.isEmpty()) "Sem suplementos ou chás registados."
        else state.supplementsDisplay.joinToString(", ")
    )
    appendLine()
    appendLine("Dúvidas para esclarecer na consulta:")
    if (state.pendingQuestions.isEmpty()) {
        appendLine("- Sem dúvidas pendentes.")
    } else {
        state.pendingQuestions.forEach { q ->
            val ctx = if (q.context.isNotBlank()) " (${q.context})" else ""
            appendLine("- ${q.text}$ctx")
        }
    }
}

private fun buildSummarySpeech(displayName : String, state : SummaryViewState) : String = buildString {
    append("Resumo para a consulta de $displayName. ")
    append("Alergias: ${state.allergiesDisplay}. ")
    if (state.activeMedications.isNotEmpty()) {
        append("Medicamentos ativos: ")
        append(state.activeMedications.joinToString(". ") { "${medDisplayTitle(it)}, ${it.dose}" })
        append(". ")
    }
    if (state.pendingQuestions.isNotEmpty()) {
        append("Tem ${state.pendingQuestions.size} dúvidas pendentes para a consulta.")
    }
}

@UlsLightDarkPreview
@Composable
fun SummaryViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        SummaryContent(
            uiState = SummaryViewState(
                activeMedications = PreviewFixtures.medications,
                pendingQuestions = PreviewFixtures.questions,
                nextAppointment = PreviewFixtures.appointments.first(),
                allergiesInput = Seed.DEMO_ALLERGIES,
                supplementsInput = Seed.demoSupplements.joinToString(", "),
            ),
            settings = PreviewFixtures.adultSettings,
        )
    }
}
