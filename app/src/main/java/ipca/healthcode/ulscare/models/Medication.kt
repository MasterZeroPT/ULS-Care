package ipca.healthcode.ulscare.models

import ipca.healthcode.ulscare.LOCALE_PT
import java.text.Normalizer

enum class DayMoment(val label : String, val defaultTime : String, val withMomentLabel : String) {
    MANHA("Manhã", "08:00", "de manhã"),
    ALMOCO("Almoço", "13:00", "ao almoço"),
    JANTAR("Jantar", "20:00", "com o jantar"),
    DEITAR("Deitar", "22:00", "ao deitar"),
}

enum class MedicationStatus(val label : String) {
    ATIVO("Ativo"),
    SUSPENSO("Suspenso"),
    TERMINADO("Terminado"),
}

// Caixa de medicação ou suplemento guardada localmente no telemóvel.
data class Medication(
    val id : String,
    val name : String,
    val activeIngredient : String,
    val strength : String = "",
    val purpose : String = "",
    val form : String = "",
    val dose : String,
    val instructions : String = "",
    val moments : List<DayMoment> = emptyList(),
    val times : List<String> = emptyList(),
    val asNeeded : Boolean = false,
    val status : MedicationStatus = MedicationStatus.ATIVO,
    val stockQty : Int = 0,
    val stockAlertAt : Int = 7,
    val colorHex : Long = 0xFF1A5F54L,
    val photoText : String = "",
    val barcodeGtin : String? = null,
    val source : String = "Registo manual",
    val createdAt : Long = 0L,
) {
    val unitsPerDay : Int
        get() = if (asNeeded || status != MedicationStatus.ATIVO) 0 else times.size

    fun daysRemaining() : Int? {
        val perDay = unitsPerDay
        if (perDay <= 0) return null
        return stockQty / perDay
    }

    // Deteta duplicação pelo princípio ativo normalizado; caixas terminadas não contam.
    fun sameActiveIngredient(other : Medication) : Boolean {
        if (status == MedicationStatus.TERMINADO || other.status == MedicationStatus.TERMINADO) {
            return false
        }
        val a = normalizeIngredient(activeIngredient)
        val b = normalizeIngredient(other.activeIngredient)
        return a.isNotBlank() && a == b
    }

    companion object {
        private val DIACRITICS = Regex("\\p{InCombiningDiacriticalMarks}+")
        private val SPACES = Regex("\\s+")

        fun normalizeIngredient(raw : String) : String {
            val decomposed = Normalizer.normalize(raw.trim().lowercase(LOCALE_PT), Normalizer.Form.NFD)
            return DIACRITICS.replace(decomposed, "").replace(SPACES, " ").trim()
        }
    }
}
