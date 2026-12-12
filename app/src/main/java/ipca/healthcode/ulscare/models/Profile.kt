package ipca.healthcode.ulscare.models

import androidx.annotation.DrawableRes
import ipca.healthcode.ulscare.R

// Perfil de visualização: muda a forma como a informação aparece, não o conteúdo.
// Os separadores de cada perfil são os da Proposta de Sistema (2.3).
enum class Profile(
    val label : String,
    val description : String,
    val scale : Float,
    val hasDockQuestion : Boolean,
    val hasPlus : Boolean,
) {
    SENIOR("Sénior", "Letra grande e um passo de cada vez", 1.38f, true, false),
    ADULTO("Adulto", "Tudo à mão, sem passos a mais", 1f, true, true),
    CUIDADOR("Cuidador", "Acompanhar quem cuida de si", 1f, false, true),
    CRIANCA("Criança", "Missões e medalhas, com um adulto", 1f, false, false);

    val tabs : List<Tab>
        get() = when (this) {
            SENIOR -> listOf(Tab.SENIOR_HOME, Tab.BOXES, Tab.HELP)
            ADULTO -> listOf(Tab.TODAY, Tab.BOXES, Tab.APPOINTMENTS, Tab.GUIDES)
            CUIDADOR -> listOf(Tab.CARE_PANEL, Tab.CARE_MEDS, Tab.CARE_INVITE, Tab.CARE_PERMISSIONS)
            CRIANCA -> listOf(Tab.MISSIONS, Tab.MEDALS, Tab.FEELINGS)
        }

    val homeRoute : String
        get() = tabs.first().route

    companion object {
        fun fromName(name : String?) : Profile? = entries.find { it.name == name }
    }
}

enum class Tab(val route : String, val label : String, @DrawableRes val icon : Int) {
    TODAY("today", "Hoje", R.drawable.ph_house_fill),
    BOXES("boxes", "Caixas", R.drawable.ph_pill_fill),
    APPOINTMENTS("appointments", "Consultas", R.drawable.ph_calendar_dots_fill),
    GUIDES("guides", "Guias", R.drawable.ph_book_open_text_fill),
    SENIOR_HOME("senior_home", "Início", R.drawable.ph_house_fill),
    HELP("help", "Ajuda", R.drawable.ph_phone_fill),
    CARE_PANEL("care_panel", "Painel", R.drawable.ph_house_fill),
    CARE_MEDS("care_meds", "Medicação", R.drawable.ph_pill_fill),
    CARE_INVITE("care_invite", "Convidar", R.drawable.ph_qr_code_fill),
    CARE_PERMISSIONS("care_permissions", "Permissões", R.drawable.ph_shield_check_fill),
    MISSIONS("missions", "Missões", R.drawable.ph_star_fill),
    MEDALS("medals", "Medalhas", R.drawable.ph_medal_fill),
    FEELINGS("feelings", "Como estou", R.drawable.ph_heart_fill);

    companion object {
        fun fromRoute(route : String?) : Tab? = entries.find { it.route == route }
    }
}
