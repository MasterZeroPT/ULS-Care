package ipca.healthcode.ulscare.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.greeting
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.toHeaderDate
import ipca.healthcode.ulscare.ui.components.AdherenceRing
import ipca.healthcode.ulscare.ui.components.BadgePill
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.LargeTitle
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.NoticeBox
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SegmentedBar
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes
import java.util.Date

// Ecrãs dos perfis Sénior, Criança e Cuidador populados com demonstração local (fluxos interativos completos nas Fases 4–6).
@Composable
fun TabView(
    tab : Tab,
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onLargeText : (Boolean) -> Unit = {},
) {
    val colors = Uls.colors
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    val (eyebrow, title) = headerFor(tab, settings)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .profileWash()
            .verticalScroll(scrollState)
    ) {
        ScreenHeader(
            eyebrow = eyebrow,
            subtitle = Date().toHeaderDate(),
            initials = settings.initials,
            onSearch = onSearch,
            onProfile = onProfile
        )
        LargeTitle(title)

        Column(Modifier.padding(horizontal = Uls.metrics.screenPadding)) {
            when (tab) {
                Tab.SENIOR_HOME -> SeniorHomeDemo(settings = settings, onLargeText = onLargeText)
                Tab.BOXES -> SeniorBoxesDemo()
                Tab.HELP -> SeniorHelpDemo()
                Tab.CARE_PANEL -> CaregiverPanelDemo()
                Tab.CARE_MEDS -> CaregiverMedsDemo()
                Tab.CARE_INVITE -> CaregiverInviteDemo()
                Tab.CARE_PERMISSIONS -> CaregiverPermissionsDemo()
                Tab.MISSIONS -> KidMissionsDemo()
                Tab.MEDALS -> KidMedalsDemo()
                Tab.FEELINGS -> KidFeelingsDemo()
                else -> Unit
            }
        }

        Spacer(Modifier.height(bottomPadding + 16.dp))
    }
}

private fun headerFor(tab : Tab, settings : UserSettings) : Pair<String, String> {
    val helloSenior = if (settings.name.isBlank()) "${greeting()}, D. Maria!" else "${greeting()}, ${settings.name}!"
    val helloName = if (settings.name.isBlank()) greeting() else "${greeting()}, ${settings.name}!"
    return when (tab) {
        Tab.SENIOR_HOME -> "Início" to helloSenior
        Tab.BOXES -> "Caixas" to "As suas caixas"
        Tab.HELP -> "Ajuda" to "Pedir ajuda"
        Tab.CARE_PANEL -> "Painel" to if (settings.name.isBlank()) "Olá, Ana!" else helloName
        Tab.CARE_MEDS -> "Medicação" to "Planos acompanhados"
        Tab.CARE_INVITE -> "Convidar" to "Ligar um familiar"
        Tab.CARE_PERMISSIONS -> "Permissões" to "Quem vê o quê"
        Tab.MISSIONS -> "Missões" to if (settings.name.isBlank()) "Olá, Leonor!" else helloName
        Tab.MEDALS -> "Medalhas" to "As tuas medalhas"
        Tab.FEELINGS -> "Como estou" to "Como te sentes hoje?"
        else -> tab.label to tab.label
    }
}

@Composable
private fun SeniorHomeDemo(
    settings : UserSettings,
    onLargeText : (Boolean) -> Unit,
) {
    val colors = Uls.colors
    var seniorTaken by rememberSaveable { mutableStateOf(false) }

    FixedTextSize {
        Row(
            modifier = Modifier.padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassPill(
                text = "Ouvir",
                icon = R.drawable.ph_speaker_high_fill,
                onClick = {
                    Speaker.speak(
                        "Boa tarde. Próxima toma às 20 horas: Metformina 850 miligramas, 1 comprimido com o jantar."
                    )
                }
            )
            GlassPill(
                text = "Letra maior",
                prefix = "A+",
                selected = settings.largeText,
                onClick = { onLargeText(!settings.largeText) }
            )
        }
    }

    UlsCard(shape = SquircleShape(26.dp), contentPadding = 20.dp) {
        BadgePill(
            text = if (seniorTaken) "TOMA REGISTADA" else "PRÓXIMA TOMA · 20:00",
            color = if (seniorTaken) colors.green else colors.orange,
            background = if (seniorTaken) colors.greenTint else colors.orangeTint
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Metformina 850 mg", style = Uls.type.title, color = colors.ink)
                Spacer(Modifier.height(4.dp))
                Text("1 comprimido com o jantar", style = Uls.type.body, color = colors.ink2)
            }
            MedBoxArt(bandColor = colors.accent, strength = "850 mg")
        }
        Spacer(Modifier.height(18.dp))
        if (!seniorTaken) {
            PrimaryButton(
                text = "Já tomei",
                icon = R.drawable.ph_check_bold,
                onClick = { seniorTaken = true }
            )
        } else {
            SecondaryButton(
                text = "Desfazer",
                onClick = { seniorTaken = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Spacer(Modifier.height(14.dp))
    NoticeBox(
        text = "Acompanhamento ativo: Ana (cuidadora) recebe aviso se uma toma ficar em falta.",
        isError = false
    )
}

@Composable
private fun SeniorBoxesDemo() {
    val colors = Uls.colors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Seed.seniorMeds.forEach { med ->
            UlsCard(shape = SquircleShape(24.dp), contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MedBoxArt(bandColor = Color(med.colorHex), strength = med.strength, width = 56.dp, height = 64.dp)
                    Column(Modifier.weight(1f)) {
                        Text("${med.name} ${med.strength}", style = Uls.type.headline, color = colors.ink)
                        Spacer(Modifier.height(2.dp))
                        Text("${med.time} · ${med.dose}", style = Uls.type.sub, color = colors.ink2)
                        Spacer(Modifier.height(8.dp))
                        SegmentedBar(days = med.days)
                    }
                }
            }
        }
    }
}

@Composable
private fun SeniorHelpDemo() {
    val colors = Uls.colors
    val context = LocalContext.current
    GroupedList {
        ListRow(
            title = "Ligar à Linha SNS 24",
            subtitle = "808 24 24 24 · Aconselhamento clínico",
            onClick = { Toast.makeText(context, "Ligação direta disponível na Fase 4.", Toast.LENGTH_SHORT).show() }
        )
        RowDivider()
        ListRow(
            title = "Emergência Médica · 112",
            subtitle = "Em caso de urgência grave",
            titleColor = colors.red,
            onClick = { Toast.makeText(context, "Ligação direta disponível na Fase 4.", Toast.LENGTH_SHORT).show() }
        )
        RowDivider()
        ListRow(
            title = "Chamar Ana (Familiar)",
            subtitle = "Cuidadora principal ligada",
            onClick = { Toast.makeText(context, "Contacto de familiar disponível na Fase 4.", Toast.LENGTH_SHORT).show() }
        )
    }
}

@Composable
private fun CaregiverPanelDemo() {
    val colors = Uls.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AdherenceRing(
            ratio = 0.82f,
            valueText = "82",
            unitText = "%",
            caption = "Adesão semanal",
            startColor = colors.green,
            endColor = colors.accent,
            onClick = {},
            modifier = Modifier.weight(1f),
        )
        AdherenceRing(
            ratio = 0.5f,
            valueText = "2",
            unitText = "",
            caption = "Utentes",
            startColor = colors.accent,
            endColor = colors.blue,
            onClick = {},
            modifier = Modifier.weight(1f),
        )
    }

    SectionHeader("Utentes acompanhados")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Seed.carePatients.forEach { patient ->
            UlsCard(contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(patient.name, style = Uls.type.headline, color = colors.ink)
                        Text(patient.relation, style = Uls.type.sub, color = colors.ink2)
                    }
                    BadgePill(
                        text = patient.progress,
                        color = if (patient.alert == null) colors.green else colors.orange,
                        background = if (patient.alert == null) colors.greenTint else colors.orangeTint
                    )
                }
                if (patient.alert != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(patient.alert, style = Uls.type.foot.copy(fontWeight = FontWeight.SemiBold), color = colors.orange)
                }
            }
        }
    }
}

@Composable
private fun CaregiverMedsDemo() {
    val colors = Uls.colors
    SectionHeader("D. Maria · Medicação ativa")
    GroupedList {
        Seed.seniorMeds.forEachIndexed { index, med ->
            if (index > 0) RowDivider()
            ListRow(
                title = "${med.name} ${med.strength}",
                subtitle = "${med.time} · ${med.dose}",
                trailing = {
                    val low = med.days < 10
                    BadgePill(
                        text = "${med.days} d",
                        color = if (low) colors.orange else colors.green,
                        background = if (low) colors.orangeTint else colors.greenTint
                    )
                }
            )
        }
    }
}

@Composable
private fun CaregiverInviteDemo() {
    val colors = Uls.colors
    val context = LocalContext.current
    UlsCard(contentPadding = 20.dp) {
        Text("Ligar por código QR ou PIN", style = Uls.type.headline, color = colors.ink)
        Spacer(Modifier.height(6.dp))
        Text("O utente gera um código de 6 dígitos válido por 5 minutos.", style = Uls.type.sub, color = colors.ink2)
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(UlsShapes.row)
                .background(colors.accentTint)
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("482 910", style = Uls.type.display, color = colors.accent)
        }
        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            text = "Gerar novo código",
            icon = R.drawable.ph_qr_code_fill,
            onClick = { Toast.makeText(context, "Ligação em tempo real disponível na Fase 6.", Toast.LENGTH_SHORT).show() }
        )
    }
}

@Composable
private fun CaregiverPermissionsDemo() {
    GroupedList {
        ListRow(title = "Ver caixas e planos", subtitle = "Ativo para D. Maria e Ricardo", value = "Permitido")
        RowDivider()
        ListRow(title = "Registar tomas à distância", subtitle = "Ativo para D. Maria", value = "Permitido")
        RowDivider()
        ListRow(title = "Ler dúvidas para consultas", subtitle = "Ativo para D. Maria e Ricardo", value = "Permitido")
    }
}

@Composable
private fun KidMissionsDemo() {
    val colors = Uls.colors
    Box(Modifier.fillMaxWidth().padding(bottom = 14.dp), contentAlignment = Alignment.Center) {
        AdherenceRing(
            ratio = 2f / 3f,
            valueText = "2",
            unitText = "/3",
            caption = "Missões de hoje",
            startColor = colors.sun,
            endColor = colors.accent,
            onClick = {}
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Seed.kidMissions.forEach { mission ->
            UlsCard(contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (mission.done) colors.greenTint else colors.accentTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painterResource(if (mission.done) R.drawable.ph_check_bold else R.drawable.ph_star_fill),
                                contentDescription = null,
                                tint = if (mission.done) colors.green else colors.sun,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(mission.title, style = Uls.type.bodyStrong, color = colors.ink)
                            Text("${mission.stars} estrelas", style = Uls.type.foot, color = colors.ink2)
                        }
                    }
                    BadgePill(
                        text = if (mission.done) "Feita" else "Por fazer",
                        color = if (mission.done) colors.green else colors.accent,
                        background = if (mission.done) colors.greenTint else colors.accentTint
                    )
                }
            }
        }
    }
}

@Composable
private fun KidMedalsDemo() {
    val colors = Uls.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Seed.kidMedals.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { medal ->
                    UlsCard(modifier = Modifier.weight(1f), contentPadding = 16.dp) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(colors.accentTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(painterResource(R.drawable.ph_medal_fill), contentDescription = null, tint = colors.sun, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(medal, style = Uls.type.bodyStrong, color = colors.ink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KidFeelingsDemo() {
    val colors = Uls.colors
    var selectedMood by rememberSaveable { mutableStateOf("Alegre e bem-disposto") }
    val moods = listOf(
        "Alegre e bem-disposto" to colors.green,
        "Com um pouco de sono" to colors.blue,
        "Com dor ligeira" to colors.orange,
        "Preciso de chamar um adulto" to colors.red,
    )
    UlsCard(contentPadding = 18.dp) {
        Text("Escolhe como te sentes:", style = Uls.type.headline, color = colors.ink)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            moods.forEach { (mood, tone) ->
                val active = selectedMood == mood
                UlsCard(
                    onClick = { selectedMood = mood },
                    shape = SquircleShape(18.dp),
                    contentPadding = 14.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(14.dp).clip(CircleShape).background(tone))
                        Text(
                            mood,
                            style = if (active) Uls.type.bodyStrong else Uls.type.body,
                            color = colors.ink,
                            modifier = Modifier.weight(1f)
                        )
                        if (active) {
                            Icon(painterResource(R.drawable.ph_check_bold), contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TabViewPreview() {
    ULSCareTheme {
        TabView(Tab.SENIOR_HOME, UserSettings(name = "D. Maria", profile = Profile.SENIOR), 160.dp)
    }
}
