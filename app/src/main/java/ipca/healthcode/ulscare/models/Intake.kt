package ipca.healthcode.ulscare.models

import java.util.Date

enum class IntakeStatus(val label : String) {
    TOMADA("Já tomei"),
    NAO_TOMADA("Não tomei"),
    DUVIDA("Tenho uma dúvida")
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
