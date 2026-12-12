package ipca.healthcode.ulscare.models

enum class IntakeStatus(val label : String) {
    TOMADA("Tomada"),
    NAO_TOMADA("Não tomada"),
    DUVIDA("Com dúvida"),
}

// Registo único por (medicamento, data, hora). «Por registar» é derivado da ausência de linha.
data class Intake(
    val id : String,
    val medicationId : String,
    val date : String,
    val time : String,
    val status : IntakeStatus,
    val reason : String = "",
    val registeredBy : String = "Utente",
    val registeredAt : Long = 0L,
) {
    companion object {
        fun key(medicationId : String, date : String, time : String) : String =
            "$medicationId|$date|$time"
    }
}

// Ocorrência diária calculada a partir dos horários ativos + registo e adiamento locais.
data class DoseOccurrence(
    val medication : Medication,
    val date : String,
    val time : String,
    val intake : Intake? = null,
    val snoozedUntilMillis : Long? = null,
)
