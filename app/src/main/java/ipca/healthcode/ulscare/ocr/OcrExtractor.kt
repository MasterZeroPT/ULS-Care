package ipca.healthcode.ulscare.ocr

import ipca.healthcode.ulscare.ai.Anonymizer
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.repositories.LeafletCatalogRepository

// Transforma códigos lidos (Plano A) e texto OCR de caixas/receitas (Plano B) em ScanDraft.
// Executa sempre Anonymizer.anonymize() localmente antes de construir o rascunho de OCR.
object OcrExtractor {

    private val STRENGTH_REGEX = Regex(
        """\b(\d+(?:[.,]\d+)?\s*(?:mg|g|mcg|µg|ug|ml|UI|%)(?:\s*/\s*\d*(?:[.,]\d+)?\s*(?:ml|g|mg))?)\b""",
        RegexOption.IGNORE_CASE
    )

    private val DOSE_LINE_REGEX = Regex(
        """(?i)\b(tomar|comprimid|c[aá]psula|saqueta|gotas|colher|posologia|8/8h|12/12h|24/24h|vezes?\s+ao\s+dia|por\s+dia|pequeno-almo[cç]o|almo[cç]o|jantar|deitar|se\s+dor|se\s+febre|em\s+caso\s+de)\b"""
    )

    private val GENERIC_HEADER_REGEX = Regex(
        """(?i)^(sns|servi[cç]o nacional|receita|prescri[cç][aã]o|guia de tratamento|comprimidos?\b|c[aá]psulas?\b|via oral|uso oral|medicamento|gen[eé]rico|mg|blister|laborat[oó]rio|titular|validade|lote|cnp|data\b).*"""
    )

    private val AS_NEEDED_REGEX = Regex(
        """(?i)\b(se\s+necess[aá]rio|se\s+dor|se\s+febre|em\s+caso\s+de\s+dor|em\s+caso\s+de\s+febre|sos)\b"""
    )

    // Plano A: constrói ScanDraft a partir de código DataMatrix ou EAN-13 + catálogo local.
    fun fromBarcode(
        parsed : ParsedBarcode,
        catalog : LeafletCatalogRepository,
    ) : ScanDraft {
        val origin = when (parsed.kind) {
            BarcodeKind.GS1_DATAMATRIX -> ScanOrigin.DATAMATRIX
            BarcodeKind.EAN_13, BarcodeKind.OTHER -> ScanOrigin.EAN13
        }
        val leaflet = catalog.findByGtin(parsed.gtin14 ?: parsed.rawCode)
        val moments = leaflet?.suggestedMoments ?: listOf(DayMoment.MANHA)
        val asNeeded = leaflet?.suggestedAsNeeded ?: false
        val times = if (asNeeded) emptyList() else moments.map { it.defaultTime }

        return if (leaflet != null) {
            ScanDraft(
                origin = origin,
                mode = ScanMode.CODE,
                name = "${leaflet.name} ${leaflet.strength}".trim(),
                activeIngredient = leaflet.activeIngredient,
                strength = leaflet.strength,
                purpose = leaflet.purpose,
                dose = leaflet.howToTake,
                instructions = leaflet.warnings,
                asNeeded = asNeeded,
                moments = moments,
                times = times,
                barcodeGtin = parsed.gtin14 ?: parsed.rawCode,
                expiryDate = parsed.expiryFormatted,
                batchNumber = parsed.batchNumber,
                catalogMatched = true,
                lowConfidence = false,
            )
        } else {
            ScanDraft(
                origin = origin,
                mode = ScanMode.CODE,
                name = "",
                activeIngredient = "",
                strength = "",
                dose = "",
                asNeeded = false,
                moments = listOf(DayMoment.MANHA),
                times = listOf(DayMoment.MANHA.defaultTime),
                barcodeGtin = parsed.gtin14 ?: parsed.rawCode,
                expiryDate = parsed.expiryFormatted,
                batchNumber = parsed.batchNumber,
                catalogMatched = false,
                lowConfidence = true,
            )
        }
    }

    // Plano B: anonimiza texto OCR localmente e extrai nome, substância ativa, dosagem e posologia.
    fun fromOcrText(
        rawText : String,
        mode : ScanMode,
        catalog : LeafletCatalogRepository,
    ) : ScanDraft {
        val origin = if (mode == ScanMode.PRESCRIPTION) {
            ScanOrigin.OCR_PRESCRIPTION
        } else {
            ScanOrigin.OCR_BOX
        }

        val anonymized = Anonymizer.anonymize(rawText)
        val cleanText = anonymized.text
        val lines = cleanText.lines().map { it.trim() }.filter { it.isNotBlank() }

        val leaflet = catalog.findInText(cleanText)
        val detectedStrength = STRENGTH_REGEX.find(cleanText)?.groupValues?.get(1)
            ?.replace(Regex("""\s+"""), " ")
            ?.trim()
            .orEmpty()

        val titleLine = lines.firstOrNull { line ->
            line.length >= 3 &&
                !GENERIC_HEADER_REGEX.matches(line) &&
                !DOSE_LINE_REGEX.containsMatchIn(line) &&
                line.any { it.isLetter() }
        }.orEmpty()

        val doseLine = lines.firstOrNull { line ->
            DOSE_LINE_REGEX.containsMatchIn(line)
        }.orEmpty()

        val strength = detectedStrength.ifBlank { leaflet?.strength.orEmpty() }
        val activeIngredient = leaflet?.activeIngredient
            ?: cleanTitleToIngredient(titleLine, strength)

        val name = when {
            titleLine.isNotBlank() && titleLine.length <= 48 -> titleLine
            leaflet != null -> "${leaflet.name} $strength".trim()
            activeIngredient.isNotBlank() -> "$activeIngredient $strength".trim()
            else -> ""
        }

        val asNeeded = AS_NEEDED_REGEX.containsMatchIn(cleanText) || (leaflet?.suggestedAsNeeded == true && doseLine.isBlank())
        val moments = inferMoments(cleanText, leaflet?.suggestedMoments, asNeeded)
        val times = if (asNeeded) emptyList() else moments.map { it.defaultTime }
        val dose = doseLine.ifBlank { leaflet?.howToTake.orEmpty() }
        val lowConfidence = cleanText.length < 4 || (name.isBlank() && activeIngredient.isBlank())

        return ScanDraft(
            origin = origin,
            mode = mode,
            name = name,
            activeIngredient = activeIngredient,
            strength = strength,
            purpose = leaflet?.purpose.orEmpty(),
            dose = dose,
            instructions = leaflet?.warnings.orEmpty(),
            asNeeded = asNeeded,
            moments = moments,
            times = times,
            rawAnonymizedText = cleanText,
            removedPersonalData = anonymized.removed,
            catalogMatched = leaflet != null,
            lowConfidence = lowConfidence,
        )
    }

    private fun cleanTitleToIngredient(titleLine : String, strength : String) : String {
        if (titleLine.isBlank()) return ""
        var cleaned = titleLine
        if (strength.isNotBlank()) {
            cleaned = cleaned.replace(strength, "", ignoreCase = true)
        }
        cleaned = cleaned
            .replace(Regex("""(?i)\b(comprimidos?|revestidos?|c[aá]psulas?|xarope|solu[cç][aã]o|oral|gen[eé]rico|generis|mylan|teva|krka|alter|bluepharma)\b"""), "")
            .replace(Regex("""[·•\-–]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return cleaned.take(40)
    }

    private fun inferMoments(
        text : String,
        fallback : List<DayMoment>?,
        asNeeded : Boolean,
    ) : List<DayMoment> {
        if (asNeeded) return emptyList()
        val lower = text.lowercase()
        val detected = mutableListOf<DayMoment>()
        val hasBreakfast = Regex("""pequeno[-\s]+almo[cç]o""").containsMatchIn(lower)
        if (hasBreakfast || lower.contains("manhã") || lower.contains("manha")) {
            detected += DayMoment.MANHA
        }
        val withoutBreakfast = Regex("""pequeno[-\s]+almo[cç]o""").replace(lower, " ")
        if (withoutBreakfast.contains("almoço") || withoutBreakfast.contains("almoco")) {
            detected += DayMoment.ALMOCO
        }
        if (lower.contains("jantar")) {
            detected += DayMoment.JANTAR
        }
        if (lower.contains("deitar") || lower.contains("noite")) {
            detected += DayMoment.DEITAR
        }
        if (detected.isNotEmpty()) return detected.distinct()

        return when {
            lower.contains("8/8") || lower.contains("3x") || lower.contains("3 vezes") ->
                listOf(DayMoment.MANHA, DayMoment.ALMOCO, DayMoment.JANTAR)
            lower.contains("12/12") || lower.contains("2x") || lower.contains("2 vezes") ->
                listOf(DayMoment.MANHA, DayMoment.JANTAR)
            else -> fallback?.takeIf { it.isNotEmpty() } ?: listOf(DayMoment.MANHA)
        }
    }
}
