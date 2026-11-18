package ipca.healthcode.ulscare.models

import java.util.Date

enum class IntakeStatus(val label : String) {
    TOMADA("Tomada"),
    NAO_TOMADA("Não tomada"),
    DUVIDA("Com dúvida")
}

data class Intake (
    var id : String? = null,
    var medicationId : String? = null,
    var medicationName : String? = null,
    var time : String? = null,
    var status : String? = null,
    var registeredBy : String? = null,
    var registeredAt : Date? = null,
)
