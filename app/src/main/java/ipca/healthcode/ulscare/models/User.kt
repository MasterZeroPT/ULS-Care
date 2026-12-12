package ipca.healthcode.ulscare.models

import com.google.firebase.Timestamp

// Tipo de perfil inicial da conta (alterável depois).
enum class AccountType(val label : String) {
    UTENTE("Utente"),
    CUIDADOR("Cuidador")
}

// Documento users/{uid} no Firestore. Só existe quando a pessoa cria conta
// para a partilha com o cuidador (Extensão D01).
// Minimização de dados (RGPD): nome curto, tipo de perfil e consentimento.
// Nunca: n.º de utente, NIF, CC, morada, data de nascimento ou diagnóstico.
data class User (
    var id : String? = null,
    var name : String? = null,
    var accountType : String? = AccountType.UTENTE.name,
    var consentVersion : Int? = null,
    var consentAt : Timestamp? = null,
)
