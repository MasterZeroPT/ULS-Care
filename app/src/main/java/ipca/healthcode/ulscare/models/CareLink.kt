package ipca.healthcode.ulscare.models

import java.util.Date

enum class CareLinkStatus(val label : String) {
    PENDENTE("Convite enviado"),
    ATIVA("Ativa"),
    RECUSADA("Recusada"),
    REVOGADA("Terminada")
}

enum class CarePermission(val label : String) {
    VER_MEDICACAO("Ver a medicação"),
    REGISTAR_TOMAS("Registar tomas"),
    VER_PERGUNTAS("Ver as perguntas para a consulta")
}

data class CareLink (
    var id : String? = null,
    var patientId : String? = null,
    var patientName : String? = null,
    var caregiverEmail : String? = null,
    var caregiverId : String? = null,
    var permissions : List<String>? = null,
    var status : String? = CareLinkStatus.PENDENTE.name,
    var createdAt : Date? = null,
) {
    fun can(permission : CarePermission) : Boolean {
        return status == CareLinkStatus.ATIVA.name &&
                permissions?.contains(permission.name) == true
    }

    companion object {
        // O identificador é fixo para as regras do Firestore conseguirem verificar o acesso.
        fun documentId(patientId : String, caregiverEmail : String) : String {
            return "${patientId}_${caregiverEmail.trim().lowercase()}"
        }
    }
}
