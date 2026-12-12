package ipca.healthcode.ulscare.models

// Dúvida guardada para esclarecer na próxima consulta.
data class Question(
    val id : String,
    val text : String,
    val context : String = "",
    val byVoice : Boolean = false,
    val done : Boolean = false,
    val createdAt : Long = 0L,
    val intakeId : String? = null,
)
