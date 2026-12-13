package ipca.healthcode.ulscare.ocr

import ipca.healthcode.ulscare.models.DayMoment

enum class ScanMode(val routeArg : String) {
    CODE("code"),
    BOX("box"),
    PRESCRIPTION("rx");

    companion object {
        fun fromRouteArg(raw : String?) : ScanMode =
            entries.find { it.routeArg.equals(raw, ignoreCase = true) } ?: CODE
    }
}

enum class ScanOrigin(val badgeLabel : String, val sourceLabel : String) {
    DATAMATRIX("Lido por DataMatrix", "Lido por DataMatrix"),
    EAN13("Lido por EAN-13", "Lido por EAN-13"),
    OCR_BOX("Lido por OCR local", "Lido por OCR da caixa"),
    OCR_PRESCRIPTION("Lido por OCR local", "Lido por OCR da receita"),
}

// Resultado estruturado de uma leitura local (Plano A: código; Plano B: OCR + Anonymizer).
// Passa obrigatoriamente por revisão humana antes de entrar na base de dados Room.
data class ScanDraft(
    val origin : ScanOrigin,
    val mode : ScanMode,
    val name : String = "",
    val activeIngredient : String = "",
    val strength : String = "",
    val purpose : String = "",
    val dose : String = "",
    val instructions : String = "",
    val asNeeded : Boolean = false,
    val moments : List<DayMoment> = listOf(DayMoment.MANHA),
    val times : List<String> = listOf("08:00"),
    val barcodeGtin : String? = null,
    val expiryDate : String? = null,
    val batchNumber : String? = null,
    val rawAnonymizedText : String = "",
    val removedPersonalData : List<String> = emptyList(),
    val catalogMatched : Boolean = false,
    val lowConfidence : Boolean = false,
)
