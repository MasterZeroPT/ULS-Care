package ipca.healthcode.ulscare.models

// Estado persistido das listas de verificação (preparação de consulta, cirurgia, pós-alta).
data class ChecklistItem(
    val listId : String,
    val itemId : String,
    val checked : Boolean,
) {
    companion object {
        const val LIST_CONSULT = "consult"
        const val LIST_PREOP = "preop"
        const val LIST_FALLS = "falls"
    }
}
