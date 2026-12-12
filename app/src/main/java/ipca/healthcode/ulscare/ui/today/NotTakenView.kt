package ipca.healthcode.ulscare.ui.today

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.UlsTextField
import ipca.healthcode.ulscare.ui.components.pressable
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun NotTakenView(
    medicationId : String,
    date : String,
    time : String,
    onBack : () -> Unit,
    onQuestions : () -> Unit,
) {
    val viewModel : NotTakenViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val colors = Uls.colors

    LaunchedEffect(medicationId, time) {
        viewModel.load(medicationId, time)
    }

    FormScaffold(title = "Não tomei", onBack = onBack, isSheet = true) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                uiState.medicationLabel,
                style = Uls.type.sub,
                color = colors.ink2,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            FixedTextSize {
                GlassPill(
                    text = "Ouvir",
                    icon = R.drawable.ph_speaker_high_fill,
                    onClick = {
                        Speaker.speak(
                            "Não tomei ${uiState.medicationLabel}. Regra de segurança: nunca tome dois comprimidos juntos " +
                                "para compensar o esquecimento. Se já estiver perto da próxima toma, salte esta e continue no horário habitual."
                        )
                    }
                )
            }
        }
        // Cartão âmbar de segurança («não tomar a dobrar»)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(UlsShapes.card)
                .background(colors.orangeTint)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Esqueci-me da toma: o que fazer?", style = Uls.type.headline, color = colors.ink, modifier = Modifier.weight(1f))
                BadgePill(
                    text = "Segurança",
                    color = colors.orange,
                    background = colors.surface,
                    icon = R.drawable.ph_shield_check_fill
                )
            }
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                        append("1. Nunca tome dois comprimidos juntos ")
                    }
                    append("para compensar o esquecimento.")
                },
                style = Uls.type.sub,
                color = colors.ink2
            )
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                        append("2. Se já estiver perto da próxima toma, ")
                    }
                    append("salte esta e continue no horário habitual. Registar ajuda o médico a ajustar o plano.")
                },
                style = Uls.type.sub,
                color = colors.ink2
            )
        }

        Spacer(Modifier.height(14.dp))
        UlsCard(contentPadding = 18.dp) {
            Text(
                "Qual foi o motivo da não toma de ${uiState.medicationLabel}?",
                style = Uls.type.headline,
                color = colors.ink
            )
            Spacer(Modifier.height(12.dp))
            val reasons = listOf(
                Triple(R.drawable.ph_clock_fill, "Esqueci-me do horário", "Passou a hora recomendada para a toma segura."),
                Triple(R.drawable.ph_heart_fill, "Senti indisposição / náuseas", "Sintomas gástricos ou mal-estar momentâneo."),
                Triple(R.drawable.ph_question_fill, "Fiquei com dúvida se já tinha tomado", "Na dúvida, não duplicar a dose sem confirmar."),
                Triple(R.drawable.ph_package_fill, "Acabou a caixa em casa", "Necessidade de renovar receita ou levantar na farmácia."),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                reasons.forEach { (icon, title, desc) ->
                    ReasonRow(
                        icon = icon,
                        title = title,
                        description = desc,
                        onClick = { viewModel.recordMissed(medicationId, date, time, title, onBack) }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        UlsCard(contentPadding = 18.dp) {
            UlsTextField(
                label = "Tenho uma dúvida sobre esta toma (opcional)",
                value = uiState.questionText,
                onValueChange = viewModel::updateQuestionText,
                placeholder = "Ex.: Posso tomar depois do jantar?",
                imeAction = ImeAction.Done,
                onImeAction = {
                    viewModel.saveDoubtAndOpenQuestions(medicationId, date, time, onQuestions)
                }
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = "Guardar dúvida para a consulta",
                icon = R.drawable.ph_question_fill,
                onClick = { viewModel.saveDoubtAndOpenQuestions(medicationId, date, time, onQuestions) }
            )
        }

        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "Cancelar",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ReasonRow(
    @DrawableRes icon : Int,
    title : String,
    description : String,
    onClick : () -> Unit,
) {
    val colors = Uls.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SquircleShape(18.dp))
            .background(colors.fill)
            .pressable(onClick = onClick, pressedScale = 0.985f)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(32.dp).clip(CircleShape).background(colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = colors.ink, modifier = Modifier.size(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = Uls.type.bodyStrong.copy(fontWeight = FontWeight.SemiBold), color = colors.ink)
            Text(description, style = Uls.type.foot, color = colors.ink2)
        }
    }
}
