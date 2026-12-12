package ipca.healthcode.ulscare.models

enum class ThemeMode(val label : String) {
    SISTEMA("Automático"),
    CLARO("Claro"),
    ESCURO("Escuro")
}

// Preferências guardadas só neste telemóvel (DataStore). Nada disto sai do telemóvel.
// O nome é curto e opcional (ex.: «D. Maria»): nunca o nome completo oficial.
data class UserSettings(
    val onboardingDone : Boolean = false,
    val profile : Profile = Profile.ADULTO,
    val name : String = "",
    val themeMode : ThemeMode = ThemeMode.SISTEMA,
    val largeText : Boolean = false,
    val readAloud : Boolean = true,
    val reduceTransparency : Boolean = false,
    // desbloqueio por impressão digital ou PIN: desligado até a pessoa o ligar nas Definições
    val appLock : Boolean = false,
) {
    // «Ricardo» -> «R», «D. Maria» -> «DM»
    val initials : String
        get() = name.split(" ", ".")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }

    // Sénior ×1,38 (24 → 33 no título) e «A+» mais 22 %, para leitura confortável sem cortes.
    val textScale : Float
        get() = profile.scale * (if (largeText) 1.22f else 1f)
}
