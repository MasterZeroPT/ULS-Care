package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.repositories.PinHash
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHashTest {

    @Test
    fun soAceitaQuatroAlgarismos() {
        assertTrue(PinHash.isValid("2580"))
        assertFalse(PinHash.isValid("258"))
        assertFalse(PinHash.isValid("25801"))
        assertFalse(PinHash.isValid("25a0"))
    }

    @Test
    fun recusaPinsFaceisDeAdivinhar() {
        assertTrue(PinHash.isWeak("1111"))
        assertTrue(PinHash.isWeak("1234"))
        assertTrue(PinHash.isWeak("9876"))
        assertFalse(PinHash.isWeak("2580"))
        assertFalse(PinHash.isWeak("1990"))
    }

    @Test
    fun guardaSoOHashENaoOPin() {
        val stored = PinHash.create("2580")
        assertFalse(stored.contains("2580"))
        assertTrue(PinHash.matches("2580", stored))
        assertFalse(PinHash.matches("2581", stored))
    }

    @Test
    fun cadaPinTemUmSalDiferente() {
        assertNotEquals(PinHash.create("2580"), PinHash.create("2580"))
    }

    @Test
    fun semPinGuardadoNuncaDesbloqueia() {
        assertFalse(PinHash.matches("2580", null))
        assertFalse(PinHash.matches("2580", "lixo"))
    }
}
