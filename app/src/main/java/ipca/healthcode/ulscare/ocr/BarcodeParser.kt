package ipca.healthcode.ulscare.ocr

import java.util.Locale

enum class BarcodeKind {
    GS1_DATAMATRIX,
    EAN_13,
    OTHER,
}

data class ParsedBarcode(
    val kind : BarcodeKind,
    val gtin14 : String?,
    val rawCode : String,
    val expiryFormatted : String? = null,
    val batchNumber : String? = null,
    val nationalCode : String? = null,
)

// Descodificador puro (JVM-testável) de códigos farmacêuticos europeus:
// - Plano A1: GS1 DataMatrix (AI 01 GTIN-14, AI 17 validade YYMMDD, AI 10 lote, AI 21 série descartada)
// - Plano A2: EAN-13 / GTIN-13 normalizado para GTIN-14 com validação de dígito de controlo.
object BarcodeParser {

    private const val GS = '\u001D'

    // Prefixos AIM symbology identifier emitidos por alguns leitores / ML Kit (ex.: ]d2, ]C1, ]E0)
    private val SYMBOLOGY_PREFIX = Regex("""^](?:d2|C1|E0|e0|Q3)""")
    private val PAREN_GS1 = Regex("""\((\d{2,4})\)([^()]+)""")
    private val DIGITS_ONLY = Regex("""^\d+$""")

    fun parse(rawValue : String, isDataMatrix : Boolean = false) : ParsedBarcode? {
        val trimmed = rawValue.trim()
        if (trimmed.isBlank()) return null

        val cleaned = SYMBOLOGY_PREFIX.replaceFirst(trimmed, "").trimStart(GS)
        if (cleaned.isBlank()) return null

        // 1. Formato GS1 com parênteses explícitos: (01)...(17)...(10)...
        if (PAREN_GS1.containsMatchIn(cleaned)) {
            val fields = extractParenthesizedGs1(cleaned)
            val gtin = fields["01"]?.takeIf { it.length == 14 && DIGITS_ONLY.matches(it) }
            if (gtin != null) {
                return ParsedBarcode(
                    kind = BarcodeKind.GS1_DATAMATRIX,
                    gtin14 = gtin,
                    rawCode = trimmed,
                    expiryFormatted = formatGs1Expiry(fields["17"]),
                    batchNumber = fields["10"]?.trim()?.takeIf { it.isNotBlank() },
                    nationalCode = fields["713"] ?: fields["710"] ?: fields["711"] ?: fields["712"],
                )
            }
        }

        // 2. Formato GS1 compacto sem parênteses (típico em DataMatrix de caixas europeias)
        if (cleaned.startsWith("01") && cleaned.length >= 16) {
            val parsedGs1 = parseCompactGs1(cleaned, trimmed)
            if (parsedGs1 != null) return parsedGs1
        }

        // 3. EAN-13 puro (13 dígitos) ou GTIN-14 puro (14 dígitos)
        val digitsOnly = cleaned.filter { it.isDigit() }
        if (digitsOnly.length == 13 && cleaned.length <= 15 && isValidGtinChecksum(digitsOnly)) {
            return ParsedBarcode(
                kind = if (isDataMatrix) BarcodeKind.GS1_DATAMATRIX else BarcodeKind.EAN_13,
                gtin14 = "0$digitsOnly",
                rawCode = digitsOnly,
            )
        }
        if (digitsOnly.length == 14 && cleaned.length <= 16 && isValidGtinChecksum(digitsOnly)) {
            return ParsedBarcode(
                kind = if (isDataMatrix) BarcodeKind.GS1_DATAMATRIX else BarcodeKind.EAN_13,
                gtin14 = digitsOnly,
                rawCode = digitsOnly,
            )
        }

        // 4. Outro código de barras numérico (ex.: EAN-8 ou CNP curto)
        if (digitsOnly.length in 7..14 && DIGITS_ONLY.matches(cleaned)) {
            return ParsedBarcode(
                kind = BarcodeKind.OTHER,
                gtin14 = null,
                rawCode = digitsOnly,
            )
        }

        return null
    }

    private fun extractParenthesizedGs1(input : String) : Map<String, String> {
        val result = linkedMapOf<String, String>()
        PAREN_GS1.findAll(input).forEach { match ->
            val ai = match.groupValues[1]
            val value = match.groupValues[2].trim().trimEnd(GS)
            if (ai !in result) result[ai] = value
        }
        return result
    }

    private fun parseCompactGs1(input : String, original : String) : ParsedBarcode? {
        var i = 0
        var gtin : String? = null
        var expiry : String? = null
        var batch : String? = null
        var nhrn : String? = null

        while (i < input.length) {
            while (i < input.length && input[i] == GS) i++
            if (i + 2 > input.length) break
            val ai2 = input.substring(i, i + 2)
            val ai3 = if (i + 3 <= input.length) input.substring(i, i + 3) else ""

            when {
                ai2 == "01" && i + 16 <= input.length -> {
                    val candidate = input.substring(i + 2, i + 16)
                    if (!DIGITS_ONLY.matches(candidate)) return null
                    gtin = candidate
                    i += 16
                }
                ai2 == "17" && i + 8 <= input.length -> {
                    expiry = formatGs1Expiry(input.substring(i + 2, i + 8))
                    i += 8
                }
                ai2 == "11" && i + 8 <= input.length -> {
                    // Data de fabrico (YYMMDD) — consumida para avançar o cursor
                    i += 8
                }
                ai2 == "10" -> {
                    val (value, nextIndex) = readVariableField(input, i + 2)
                    batch = value.takeIf { it.isNotBlank() }
                    i = nextIndex
                }
                ai2 == "21" -> {
                    // Número de série — consumido mas não guardado (minimização de dados)
                    val (_, nextIndex) = readVariableField(input, i + 2)
                    i = nextIndex
                }
                ai3 in setOf("710", "711", "712", "713", "714", "715", "716") -> {
                    val (value, nextIndex) = readVariableField(input, i + 3)
                    nhrn = value.takeIf { it.isNotBlank() }
                    i = nextIndex
                }
                else -> break
            }
        }

        val validGtin = gtin ?: return null
        return ParsedBarcode(
            kind = BarcodeKind.GS1_DATAMATRIX,
            gtin14 = validGtin,
            rawCode = original,
            expiryFormatted = expiry,
            batchNumber = batch,
            nationalCode = nhrn,
        )
    }

    private fun readVariableField(input : String, start : Int) : Pair<String, Int> {
        val gsIdx = input.indexOf(GS, start)
        return if (gsIdx >= 0) {
            input.substring(start, gsIdx).trim() to (gsIdx + 1)
        } else {
            input.substring(start).trim() to input.length
        }
    }

    // Formata YYMMDD GS1 (ex.: "271130" ou "271100") em "11/2027".
    fun formatGs1Expiry(yymmdd : String?) : String? {
        if (yymmdd == null || yymmdd.length != 6 || !DIGITS_ONLY.matches(yymmdd)) return null
        val yy = yymmdd.substring(0, 2).toIntOrNull() ?: return null
        val mm = yymmdd.substring(2, 4).toIntOrNull() ?: return null
        val dd = yymmdd.substring(4, 6).toIntOrNull() ?: return null
        if (mm !in 1..12 || dd !in 0..31) return null
        return "%02d/20%02d".format(Locale.ROOT, mm, yy)
    }

    // Validação padrão do dígito de controlo GS1 (EAN-13 / GTIN-14).
    fun isValidGtinChecksum(digits : String) : Boolean {
        if (digits.length !in setOf(8, 12, 13, 14) || !DIGITS_ONLY.matches(digits)) return false
        val body = digits.dropLast(1)
        val expectedCheck = digits.last().digitToInt()
        var sum = 0
        body.reversed().forEachIndexed { idx, ch ->
            val weight = if (idx % 2 == 0) 3 else 1
            sum += ch.digitToInt() * weight
        }
        val computed = (10 - (sum % 10)) % 10
        return computed == expectedCheck
    }
}
