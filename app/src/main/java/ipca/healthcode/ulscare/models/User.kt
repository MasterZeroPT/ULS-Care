package ipca.healthcode.ulscare.models

// Perfil ativo: muda a forma como a informação é apresentada, não o conteúdo.
enum class UserProfile(val label : String) {
    SENIOR("Sénior"),
    ADULTO("Adulto"),
    CRIANCA("Criança (pais)")
}

data class User (
    var id : String? = null,
    var name : String? = null,
    var email : String? = null,
    var profile : String? = UserProfile.SENIOR.name,
)
