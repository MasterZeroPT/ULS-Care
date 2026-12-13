package ipca.healthcode.ulscare.repositories

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Medication
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

// Entrada do catálogo local de folhetos validados (leaflets-demo.json) para cruzamento offline
// com códigos DataMatrix/EAN-13 (Plano A) e texto OCR (Plano B).
data class LocalLeaflet(
    val id : String,
    val key : String,
    val name : String,
    val activeIngredient : String,
    val strength : String,
    val gtin : String,
    val purpose : String,
    val howToTake : String,
    val missedDose : String,
    val warnings : String,
    val sideEffects : String,
    val source : String,
    val aliases : List<String> = emptyList(),
    val suggestedAsNeeded : Boolean = false,
    val suggestedMoments : List<DayMoment> = listOf(DayMoment.MANHA),
)

@Singleton
class LeafletCatalogRepository private constructor(
    private val items : List<LocalLeaflet>,
) {
    @Inject
    constructor(@ApplicationContext context : Context) : this(loadFromAssets(context))

    fun all() : List<LocalLeaflet> = items

    fun findByGtin(gtin : String?) : LocalLeaflet? {
        if (gtin.isNullOrBlank()) return null
        val digits = gtin.filter { it.isDigit() }
        if (digits.isBlank()) return null
        val gtin14 = digits.padStart(14, '0')
        return items.firstOrNull { entry ->
            val entryDigits = entry.gtin.filter { it.isDigit() }.padStart(14, '0')
            entryDigits == gtin14
        }
    }

    fun findInText(rawText : String) : LocalLeaflet? {
        val normalized = Medication.normalizeIngredient(rawText)
        if (normalized.isBlank()) return null
        return items.firstOrNull { entry ->
            val candidates = buildList {
                add(entry.activeIngredient)
                add(entry.name)
                add(entry.key)
                addAll(entry.aliases)
            }.map { Medication.normalizeIngredient(it) }.filter { it.length >= 4 }
            candidates.any { token -> Regex("""\b${Regex.escape(token)}\b""").containsMatchIn(normalized) }
        }
    }

    companion object {
        // Para testes unitários JVM sem Context Android.
        fun forTests(entries : List<LocalLeaflet> = DEFAULT_LEAFLETS) : LeafletCatalogRepository =
            LeafletCatalogRepository(entries)

        private fun loadFromAssets(context : Context) : List<LocalLeaflet> {
            return runCatching {
                val raw = context.assets.open("leaflets-demo.json").bufferedReader().use { it.readText() }
                val parsed = parseJson(raw)
                if (parsed.isNotEmpty()) parsed else DEFAULT_LEAFLETS
            }.getOrDefault(DEFAULT_LEAFLETS)
        }

        internal fun parseJson(rawJson : String) : List<LocalLeaflet> {
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("leaflets") ?: return emptyList()
            val defaultsByKey = DEFAULT_LEAFLETS.associateBy { it.key.lowercase() }
            val result = mutableListOf<LocalLeaflet>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("key")
                val fallback = defaultsByKey[key.lowercase()]
                result += LocalLeaflet(
                    id = obj.optString("id"),
                    key = key,
                    name = obj.optString("name"),
                    activeIngredient = obj.optString("activeIngredient").replaceFirstChar { it.uppercase() },
                    strength = obj.optString("dose"),
                    gtin = obj.optString("gtin"),
                    purpose = obj.optString("purpose"),
                    howToTake = obj.optString("howToTake"),
                    missedDose = obj.optString("missedDose"),
                    warnings = obj.optString("warnings"),
                    sideEffects = obj.optString("sideEffects"),
                    source = obj.optString("source"),
                    aliases = fallback?.aliases ?: emptyList(),
                    suggestedAsNeeded = fallback?.suggestedAsNeeded ?: (key.equals("paracetamol", ignoreCase = true)),
                    suggestedMoments = fallback?.suggestedMoments ?: listOf(DayMoment.MANHA),
                )
            }
            return result
        }

        // Espelho offline de leaflets-demo.json (também usado nos testes unitários JVM).
        val DEFAULT_LEAFLETS : List<LocalLeaflet> = listOf(
            LocalLeaflet(
                id = "metformina-850",
                key = "metformina",
                name = "Metformina",
                activeIngredient = "Metformina",
                strength = "850 mg",
                gtin = "05600000000011",
                purpose = "Ajuda a controlar o açúcar no sangue nas pessoas com diabetes tipo 2.",
                howToTake = "Tomar com as refeições ou logo a seguir, como indicado pelo médico. Engolir com um copo de água.",
                missedDose = "Não tome duas doses de uma vez. Tome a dose seguinte à hora habitual.",
                warnings = "Vómitos, dor de barriga forte, cansaço fora do normal ou respiração rápida: contacte logo o médico ou o SNS 24.",
                sideEffects = "No início pode dar enjoo, diarreia ou perda de apetite, que costumam passar.",
                source = "Folheto Informativo (Infomed), resumo de demonstração",
                aliases = listOf("glucophage", "risidon", "metformina generis", "metformina mylan"),
                suggestedMoments = listOf(DayMoment.MANHA, DayMoment.JANTAR),
            ),
            LocalLeaflet(
                id = "sinvastatina-20",
                key = "sinvastatina",
                name = "Sinvastatina",
                activeIngredient = "Sinvastatina",
                strength = "20 mg",
                gtin = "05600000000028",
                purpose = "Baixa o colesterol no sangue e ajuda a proteger o coração.",
                howToTake = "Tomar uma vez por dia, à noite, com um copo de água.",
                missedDose = "Não tome uma dose a dobrar. Continue no dia seguinte à hora habitual.",
                warnings = "Dores ou fraqueza nos músculos sem explicação: fale com o médico.",
                sideEffects = "Pode dar dor de cabeça ou prisão de ventre.",
                source = "Folheto Informativo (Infomed), resumo de demonstração",
                aliases = listOf("zocor", "sinvastatina generis"),
                suggestedMoments = listOf(DayMoment.DEITAR),
            ),
            LocalLeaflet(
                id = "losartan-50",
                key = "losartan",
                name = "Losartan",
                activeIngredient = "Losartan",
                strength = "50 mg",
                gtin = "05600000000035",
                purpose = "Baixa a tensão arterial.",
                howToTake = "Tomar uma vez por dia, de preferência à mesma hora, com ou sem comida.",
                missedDose = "Tome assim que se lembrar, a não ser que esteja quase na hora da seguinte. Nunca duas de uma vez.",
                warnings = "Tonturas ao levantar-se: sente-se primeiro e levante-se devagar. Inchaço da cara ou da língua: ligue 112.",
                sideEffects = "Pode dar tonturas e cansaço.",
                source = "Folheto Informativo (Infomed), resumo de demonstração",
                aliases = listOf("cozaar", "losartan de potassio", "losartan potassico"),
                suggestedMoments = listOf(DayMoment.MANHA),
            ),
            LocalLeaflet(
                id = "furosemida-40",
                key = "furosemida",
                name = "Furosemida",
                activeIngredient = "Furosemida",
                strength = "40 mg",
                gtin = "05600000000042",
                purpose = "Ajuda o corpo a eliminar o excesso de água (faz urinar mais).",
                howToTake = "Tomar de manhã, para não ter de se levantar de noite para urinar.",
                missedDose = "Se já for tarde, não tome. Tome a dose seguinte no dia seguinte de manhã.",
                warnings = "Tonturas, fraqueza ou muita sede: risco de queda e de desidratação. Fale com o médico.",
                sideEffects = "Urinar mais vezes, tonturas, cãibras.",
                source = "Folheto Informativo (Infomed), resumo de demonstração",
                aliases = listOf("lasix", "furosemida generis"),
                suggestedMoments = listOf(DayMoment.MANHA),
            ),
            LocalLeaflet(
                id = "bisoprolol-5",
                key = "bisoprolol",
                name = "Bisoprolol",
                activeIngredient = "Bisoprolol",
                strength = "5 mg",
                gtin = "05600000000059",
                purpose = "Protege o coração e baixa a frequência cardíaca e a tensão.",
                howToTake = "Tomar de manhã, com ou sem comida. Não parar de repente.",
                missedDose = "Tome no dia seguinte à hora habitual. Não tome a dobrar.",
                warnings = "Pulso muito lento, desmaios ou falta de ar a piorar: contacte o médico ou o SNS 24.",
                sideEffects = "Cansaço, mãos e pés frios, tonturas.",
                source = "Folheto Informativo (Infomed), resumo de demonstração",
                aliases = listOf("concor", "bisoprolol generis"),
                suggestedMoments = listOf(DayMoment.MANHA),
            ),
            LocalLeaflet(
                id = "paracetamol-1000",
                key = "paracetamol",
                name = "Paracetamol",
                activeIngredient = "Paracetamol",
                strength = "1000 mg",
                gtin = "05600000000066",
                purpose = "Alivia a dor e baixa a febre.",
                howToTake = "Tomar só quando precisa, com pelo menos 6 horas entre tomas, sem passar a dose indicada pelo médico.",
                missedDose = "Não se aplica: toma-se só quando há dor ou febre.",
                warnings = "Não tome outros medicamentos com paracetamol ao mesmo tempo. Em excesso faz mal ao fígado.",
                sideEffects = "Raros nas doses habituais.",
                source = "Folheto Informativo (Infomed), resumo de demonstração",
                aliases = listOf("ben-u-ron", "benuron", "panadol", "paracetamol generis", "dafalgan"),
                suggestedAsNeeded = true,
                suggestedMoments = emptyList(),
            ),
        )
    }
}
