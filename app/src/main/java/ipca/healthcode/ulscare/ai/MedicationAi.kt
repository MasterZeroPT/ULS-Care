package ipca.healthcode.ulscare.ai

import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Leaflet
import ipca.healthcode.ulscare.models.UserProfile
import org.json.JSONObject

// Um tópico curto do ecrã "Explicar a minha medicação" (pensado para ser ouvido)
data class Topic (
    val title : String,
    val text : String,
    val isAlert : Boolean = false
)

// Uma linha da receita, já organizada, para o utente confirmar
data class PrescriptionItem (
    val name : String = "",
    val dose : String = "",
    val amount : String = "",
    val moment : DayMoment? = null,
    val time : String = "",
    val instructions : String = ""
)

// Pedidos ao servidor de IA. Não há chat: cada ecrã faz um pedido fechado,
// com o texto validado (RAG) ou o texto já anonimizado, e recebe JSON.
object MedicationAi {

    private const val RULES = """
        Responde sempre em português de Portugal.
        Usa apenas a informação do texto que te é dado. Não inventes doses, medicamentos nem conselhos.
        Não sugiras parar ou mudar o tratamento.
    """

    // --- Explicar a medicação (RAG): reescrever o folheto conforme o perfil ---

    fun explainSystemPrompt(profile : UserProfile, forCaregiver : Boolean) : String {
        val style = when {
            forCaregiver -> """
                O leitor é um cuidador (familiar) que acompanha o utente depois da alta.
                Destaca o que deve vigiar em casa: risco de quedas, tonturas e efeitos secundários.
            """
            profile == UserProfile.SENIOR -> """
                O leitor é uma pessoa idosa. Frases muito curtas, palavras do dia a dia,
                pensadas para serem lidas em voz alta.
            """
            else -> "O leitor é um adulto. Linguagem clara, sem termos técnicos."
        }
        return """
            $RULES
            $style
            Devolve só JSON: {"topicos":[{"titulo":"...","texto":"...","alerta":false}]}
            com exatamente 4 tópicos: "Para que serve", "Como tomar", "Se se esquecer", "Sinais de alerta"
            (este último com "alerta": true). Máximo 2 frases por tópico.
        """.trimIndent()
    }

    fun parseTopics(json : String) : List<Topic> {
        val array = JSONObject(json).getJSONArray("topicos")
        val topics = ArrayList<Topic>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            topics.add(Topic(item.getString("titulo"), item.getString("texto"), item.optBoolean("alerta")))
        }
        return topics
    }

    // Sem servidor de IA (ou sem rede) mostra-se o próprio texto validado, sem alterações.
    fun leafletTopics(leaflet : Leaflet) : List<Topic> {
        return listOf(
            Topic("Para que serve", leaflet.purpose ?: ""),
            Topic("Como tomar", leaflet.howToTake ?: ""),
            Topic("Se se esquecer", leaflet.missedDose ?: ""),
            Topic("Sinais de alerta", leaflet.warnings ?: "", isAlert = true)
        ).filter { it.text.isNotBlank() }
    }

    // --- Fotografar receita: extração estruturada do texto anonimizado ---

    val extractSystemPrompt = """
        $RULES
        Recebes texto lido por OCR de uma receita ou guia de tratamento do SNS, já sem dados pessoais.
        Devolve só JSON: {"medicamentos":[{"nome":"","dosagem":"","quantidade":"",
        "momento":"MANHA|ALMOCO|JANTAR|DEITAR","hora":"HH:MM","instrucao":""}]}
        Se um campo não estiver no texto, deixa-o vazio. Não acrescentes medicamentos.
    """.trimIndent()

    fun parsePrescription(json : String) : List<PrescriptionItem> {
        val array = JSONObject(json).getJSONArray("medicamentos")
        val items = ArrayList<PrescriptionItem>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            items.add(PrescriptionItem(
                name = item.optString("nome"),
                dose = item.optString("dosagem"),
                amount = item.optString("quantidade"),
                moment = DayMoment.entries.find { it.name == item.optString("momento") },
                time = item.optString("hora"),
                instructions = item.optString("instrucao")
            ))
        }
        return items
    }

    // Plano B sem servidor: cada linha com uma dose (ex.: "850 mg") passa a um item para rever.
    fun parsePrescriptionLocally(text : String) : List<PrescriptionItem> {
        val doseRegex = Regex("""(\d+[.,]?\d*)\s?(mg|g|ml|mcg|µg|UI)""", RegexOption.IGNORE_CASE)
        val lines = text.lines()
        val items = ArrayList<PrescriptionItem>()
        lines.forEachIndexed { index, line ->
            val dose = doseRegex.find(line) ?: return@forEachIndexed
            val name = line.substring(0, dose.range.first).trim().trimEnd(',', '-')
            val next = lines.getOrNull(index + 1) ?: ""
            val instructions = if (doseRegex.containsMatchIn(next)) "" else next.trim()
            val lower = (line + " " + instructions).lowercase()
            val moment = when {
                "jantar" in lower -> DayMoment.JANTAR
                "almoço" in lower || "almoco" in lower -> DayMoment.ALMOCO
                "deitar" in lower -> DayMoment.DEITAR
                "manhã" in lower || "pequeno-almoço" in lower -> DayMoment.MANHA
                else -> null
            }
            items.add(PrescriptionItem(
                name = name,
                dose = dose.value,
                amount = Regex("""\d+\s+comprimidos?""", RegexOption.IGNORE_CASE).find(lower)?.value ?: "",
                moment = moment,
                instructions = instructions
            ))
        }
        return items
    }
}
