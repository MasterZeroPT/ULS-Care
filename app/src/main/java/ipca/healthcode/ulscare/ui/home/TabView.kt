package ipca.healthcode.ulscare.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.greeting
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.toHeaderDate
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.GlassPill
import ipca.healthcode.ulscare.ui.components.LargeTitle
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.theme.FixedTextSize
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import java.util.Date

// Base dos separadores das fases futuras (Sénior, Criança e Cuidador).
// Mostra o cabeçalho, o título e o estado vazio até à respetiva fase (Fases 4–6).
@Composable
fun TabView(
    tab : Tab,
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onLargeText : (Boolean) -> Unit = {},
) {
    val content = tabContent(tab, settings)
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Uls.colors.bg)
            .profileWash()
            .verticalScroll(scrollState)
    ) {
        ScreenHeader(
            eyebrow = "Hoje",
            subtitle = Date().toHeaderDate(),
            initials = settings.initials,
            onSearch = onSearch,
            onProfile = onProfile
        )
        LargeTitle(content.title)
        if (tab == Tab.SENIOR_HOME) {
            // atalhos do Sénior por baixo da saudação (como no mockup)
            FixedTextSize {
                Row(
                    modifier = Modifier
                        .padding(horizontal = Uls.metrics.screenPadding + 4.dp)
                        .padding(top = 0.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassPill(
                        text = "Ouvir",
                        icon = R.drawable.ph_speaker_high_fill,
                        onClick = { Speaker.speak("${content.title} ${content.emptyTitle}. ${content.emptyText}") }
                    )
                    GlassPill(
                        text = "Letra maior",
                        prefix = "A+",
                        selected = settings.largeText,
                        onClick = { onLargeText(!settings.largeText) }
                    )
                }
            }
        }
        EmptyState(
            icon = content.icon,
            title = content.emptyTitle,
            text = content.emptyText,
            modifier = Modifier.padding(horizontal = Uls.metrics.screenPadding)
        )
        Spacer(Modifier.height(bottomPadding))
    }
}

private data class TabContent(val title : String, val icon : Int, val emptyTitle : String, val emptyText : String)

private fun tabContent(tab : Tab, settings : UserSettings) : TabContent {
    val hello = if (settings.name.isBlank()) "${greeting()}!" else "${greeting()}, ${settings.name}!"
    return when (tab) {
        Tab.TODAY -> TabContent(hello, R.drawable.ph_pill_fill, "Ainda não tem caixas",
            "Toque em + para fotografar a caixa ou ler o código. As tomas do dia aparecem aqui.")
        Tab.BOXES -> TabContent("Caixas", R.drawable.ph_package_fill, "A sua lista está vazia",
            "Medicamentos, suplementos e chás que toma. Ficam só neste telemóvel.")
        Tab.APPOINTMENTS -> TabContent("Consultas", R.drawable.ph_calendar_dots_fill, "Sem consultas marcadas",
            "Escreva as datas e prepare as perguntas para o médico. A app não se liga ao SNS 24.")
        Tab.GUIDES -> TabContent("Guias", R.drawable.ph_book_open_text_fill, "Guias da ULS-BE",
            "Os módulos do e-book de Literacia em Saúde, com áudio e sem Internet.")
        Tab.SENIOR_HOME -> TabContent(hello, R.drawable.ph_pill_fill, "Ainda não há tomas",
            "Peça a um familiar para juntar as suas caixas. Depois aparece aqui uma toma de cada vez.")
        Tab.HELP -> TabContent("Ajuda", R.drawable.ph_phone_fill, "Contactos de ajuda",
            "SNS 24 e 112 num só toque. Em emergência, ligue sempre diretamente.")
        Tab.CARE_PANEL -> TabContent(if (settings.name.isBlank()) "Olá!" else "Olá, ${settings.name}!", R.drawable.ph_users_fill, "Ainda não acompanha ninguém",
            "A pessoa de quem cuida mostra-lhe um código QR ou um PIN de 6 dígitos.")
        Tab.CARE_MEDS -> TabContent("Medicação", R.drawable.ph_pill_fill, "Sem medicação partilhada",
            "Vê aqui as caixas e as tomas de quem acompanha, se tiver autorização.")
        Tab.CARE_INVITE -> TabContent("Convidar", R.drawable.ph_qr_code_fill, "Ligar por código QR ou PIN",
            "O PIN tem 6 dígitos e deixa de funcionar ao fim de 5 minutos.")
        Tab.CARE_PERMISSIONS -> TabContent("Permissões", R.drawable.ph_shield_check_fill, "Quem vê o quê",
            "Cada cuidador tem as suas permissões. A partilha termina quando a pessoa quiser.")
        Tab.MISSIONS -> TabContent(if (settings.name.isBlank()) "Olá!" else "Olá, ${settings.name}!",
            R.drawable.ph_star_fill, "As missões estão a chegar", "Pequenas missões com voz para aprender a estar seguro no hospital.")
        Tab.MEDALS -> TabContent("Medalhas", R.drawable.ph_medal_fill, "Ainda sem medalhas",
            "Cada missão feita dá estrelas e uma medalha nova.")
        Tab.FEELINGS -> TabContent("Como estou", R.drawable.ph_heart_fill, "Como te sentes hoje?",
            "Mostra ao enfermeiro ou aos pais como te sentes, com caras e cores.")
    }
}

@Preview(showBackground = true)
@Composable
fun TabViewPreview() {
    ULSCareTheme {
        TabView(Tab.TODAY, UserSettings(name = "Ricardo", profile = Profile.ADULTO), 160.dp)
    }
}
