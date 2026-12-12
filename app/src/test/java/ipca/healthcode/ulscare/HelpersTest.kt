package ipca.healthcode.ulscare

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
