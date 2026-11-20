package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.ai.Anonymizer
import ipca.healthcode.ulscare.ui.scan.gtinFrom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Receita fictícia: os dados pessoais têm de desaparecer e o excerto clínico tem de ficar.
class AnonymizerTest {

    private val receita = """
        GUIA DE TRATAMENTO
        Utente: Maria da Conceição Silva
        N.º de utente: 123456789
        NIF: 234567890
        Receita n.º 1011000012345678901
        Código de acesso: 123456
        Código de opção: 1234
        Médico: Dr. João Pereira
        Telefone 912 345 678
        Metformina 850 mg, comprimidos revestidos
        Tomar 1 comprimido ao jantar
    """.trimIndent()

    @Test
    fun removeDadosPessoais() {
        val result = Anonymizer.anonymize(receita)
        assertFalse(result.text.contains("Maria"))
        assertFalse(result.text.contains("João"))
        assertFalse(result.text.contains("123456789"))
        assertFalse(result.text.contains("234567890"))
        assertFalse(result.text.contains("1011000012345678901"))
        assertFalse(result.text.contains("123456"))
        assertFalse(result.text.contains("912 345 678"))
    }

    @Test
    fun mantemExcertoClinico() {
        val result = Anonymizer.anonymize(receita)
        assertTrue(result.text.contains("Metformina 850 mg"))
        assertTrue(result.text.contains("Tomar 1 comprimido ao jantar"))
    }

    @Test
    fun gtinDoDataMatrixEDoEan() {
        // DataMatrix GS1: (01) GTIN, (17) validade, (10) lote, separados por GS
        assertEquals("05601234567892", gtinFrom("010560123456789217281231" + "\u001D" + "10LOTE1"))
        assertEquals("05601234567892", gtinFrom("5601234567892"))
    }
}
