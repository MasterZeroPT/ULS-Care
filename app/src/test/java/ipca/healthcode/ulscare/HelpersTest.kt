package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.ui.components.AskContext
import ipca.healthcode.ulscare.ui.components.askHintsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpersTest {

    @Test
    fun saudacaoSegueORelogio() {
        assertEquals("Boa noite", greeting(3))
        assertEquals("Bom dia", greeting(8))
        assertEquals("Boa tarde", greeting(14))
        assertEquals("Boa noite", greeting(20))
    }

    @Test
    fun horaEmMinutos() {
        assertEquals(510, "08:30".toMinutesOfDay())
        assertEquals(1200, " 20:00 ".toMinutesOfDay())
        assertNull("25:00".toMinutesOfDay())
        assertNull("oito".toMinutesOfDay())
    }

    @Test
    fun frasesContextuaisBarraIaSeguemEcra() {
        assertEquals("Pergunte sobre os seus medicamentos", askHintsFor(AskContext.TODAY).first())
        assertTrue(askHintsFor(AskContext.TODAY).size == 3)
        assertEquals("Pergunte sobre esta caixa", askHintsFor(AskContext.BOXES).first())
        assertEquals("Pergunte sobre Metformina", askHintsFor(AskContext.BOX_DETAIL, "Metformina").first())
        assertEquals("Quando devo comprar mais?", askHintsFor(AskContext.STOCK).first())
        assertEquals(listOf("Fale comigo, eu ouço"), askHintsFor(AskContext.SENIOR))
    }
}
