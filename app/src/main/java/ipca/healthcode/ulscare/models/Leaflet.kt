package ipca.healthcode.ulscare.models

// Texto validado do Folheto Informativo (Infarmed / Infomed), guardado na coleção "leaflets".
// É a base de conhecimento da IA (RAG): o modelo só reescreve este texto
// em linguagem simples, não inventa informação médica.
data class Leaflet (
    var id : String? = null,
    // princípio ativo em minúsculas, usado na pesquisa (ex.: "metformina")
    var key : String? = null,
    var name : String? = null,
    var activeIngredient : String? = null,
    var dose : String? = null,
    var gtin : String? = null,
    var purpose : String? = null,
    var howToTake : String? = null,
    var missedDose : String? = null,
    var warnings : String? = null,
    var sideEffects : String? = null,
    var source : String? = null,
) {
    // Texto completo enviado ao servidor de IA juntamente com o pedido
    fun fullText() : String {
        return """
            Medicamento: $name ($activeIngredient) $dose
            Para que serve: $purpose
            Como tomar: $howToTake
            Se se esquecer: $missedDose
            Advertências: $warnings
            Efeitos secundários: $sideEffects
        """.trimIndent()
    }
}
