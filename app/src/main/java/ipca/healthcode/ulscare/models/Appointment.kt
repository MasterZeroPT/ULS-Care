package ipca.healthcode.ulscare.models

// Consulta agendada localmente pelo utente ou cuidador (sem ligação ao SNS 24).
data class Appointment(
    val id : String,
    val title : String,
    val dateText : String,
    val timeText : String,
    val place : String,
    val contact : String = "",
    val notes : String = "",
    val createdAt : Long = 0L,
)
