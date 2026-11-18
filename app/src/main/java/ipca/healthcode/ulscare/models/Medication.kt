package ipca.healthcode.ulscare.models

import java.util.Date

enum class DayMoment(val label : String) {
    MANHA("Manhã"),
    ALMOCO("Almoço"),
    JANTAR("Jantar"),
    DEITAR("Ao deitar")
}

enum class MedicationStatus {
    ATIVO,
    SUSPENSO,
    TERMINADO
}

data class Medication (
    var id : String? = null,
    var name : String? = null,
    var activeIngredient : String? = null,
    var dose : String? = null,
    var instructions : String? = null,
    var moments : List<String>? = null,
    var times : List<String>? = null,
    var photoText : String? = null,
    var status : String? = MedicationStatus.ATIVO.name,
    var createdBy : String? = null,
    var createdAt : Date? = null,
) {
    fun momentsLabel() : String {
        return moments
            ?.mapNotNull { moment -> DayMoment.entries.find { it.name == moment }?.label }
            ?.joinToString(" e ")
            ?: ""
    }

    // Aviso de possível duplicação: o mesmo princípio ativo em duas caixas diferentes.
    fun sameActiveIngredient(other : Medication) : Boolean {
        val mine = activeIngredient?.trim()?.lowercase()
        val theirs = other.activeIngredient?.trim()?.lowercase()
        return !mine.isNullOrEmpty() && mine == theirs && id != other.id
    }
}
