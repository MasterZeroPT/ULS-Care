package ipca.healthcode.ulscare.ai

// Filtro de anonimização que corre no telemóvel, logo a seguir ao OCR.
// Só o excerto clínico (medicamento, dose, horário) segue para o servidor de IA.
// A fotografia original nunca sai do telemóvel.

data class AnonymizedText (
    val text : String,
    val removed : List<String>
)

object Anonymizer {

    // Cada regra: o que se mostra ao utente + a expressão que apanha o dado.
    private val rules = listOf(
        // linhas com rótulo: "Utente: Maria ...", "Médico: Dr. ...", "Morada: ..."
        "Nome do utente" to Regex("""(?im)^.*\b(utente|nome|doente|paciente)\b\s*:.*$"""),
        "Nome do médico" to Regex("""(?im)^.*\b(m[eé]dic[oa]|prescritor|dr\.?|dra\.?)\b.*$"""),
        "Morada" to Regex("""(?im)^.*\b(morada|rua|avenida|av\.)\b.*$"""),
        "Código postal" to Regex("""\b\d{4}-\d{3}\b"""),
        "Código de acesso e de opção" to Regex("""(?im)^.*\bc[oó]digo\s+de\s+(acesso|op[cç][aã]o|dispensa)\b.*$"""),
        "N.º da receita" to Regex("""(?i)\b(receita\s*n\.?\s*[º°o]?\s*:?\s*)?\d{19}\b"""),
        "N.º de utente do SNS e NIF" to Regex("""(?i)\b(n\.?\s*[º°o]?\s*(de\s+)?utente|nif|sns)\s*:?\s*\d{9}\b"""),
        "Telefone" to Regex("""\b(\+351\s?)?[29]\d{2}\s?\d{3}\s?\d{3}\b"""),
        "Outros números de 9 dígitos" to Regex("""\b\d{9}\b"""),
        "Email" to Regex("""\b[\w.+-]+@[\w-]+\.[\w.]+\b"""),
        "Data de nascimento" to Regex("""(?im)^.*\bnascimento\b.*$""")
    )

    fun anonymize(text : String) : AnonymizedText {
        var result = text
        val removed = ArrayList<String>()
        for ((label, regex) in rules) {
            if (regex.containsMatchIn(result)) {
                result = regex.replace(result, "[removido]")
                removed.add(label)
            }
        }
        // tira as linhas que ficaram só com "[removido]" e as linhas vazias
        val clean = result.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != "[removido]" }
            .joinToString("\n")
        return AnonymizedText(clean, removed)
    }
}
