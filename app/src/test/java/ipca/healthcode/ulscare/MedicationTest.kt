package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicationTest {

    private fun med(
        id : String = "m1",
        ingredient : String = "Paracetamol",
        status : MedicationStatus = MedicationStatus.ATIVO,
        asNeeded : Boolean = false,
        times : List<String> = listOf("08:00", "20:00"),
        stock : Int = 12,
    ) = Medication(
        id = id,
        name = "Caixa",
        activeIngredient = ingredient,
        dose = "1 comp.",
        times = times,
        asNeeded = asNeeded,
        status = status,
        stockQty = stock,
    )

    @Test
    fun mesmoPrincipioAtivoIgnoraAcentosMaiusculasEEspacos() {
        val a = med(id = "a", ingredient = "Paracetamol")
        val b = med(id = "b", ingredient = "  paracetámol  ")
        assertTrue(a.sameActiveIngredient(b))
    }

    @Test
    fun mesmoPrincipioAtivoIgnoraCaixasTerminadas() {
        val nova = med(id = "nova", ingredient = "Paracetamol", status = MedicationStatus.ATIVO)
        val terminada = med(id = "antiga", ingredient = "Paracetamol", status = MedicationStatus.TERMINADO)
        assertFalse(nova.sameActiveIngredient(terminada))
    }

    @Test
    fun mesmoPrincipioAtivoIgnoraVazioOuDiferente() {
        val a = med(id = "a", ingredient = "Metformina")
        val b = med(id = "b", ingredient = "Losartan")
        val vazio = med(id = "c", ingredient = "   ")
        assertFalse(a.sameActiveIngredient(b))
        assertFalse(a.sameActiveIngredient(vazio))
    }

    @Test
    fun diasEmCasaCalculadosParaRegularesEAtivos() {
        assertEquals(6, med(stock = 12, times = listOf("08:00", "20:00")).daysRemaining())
        assertNull(med(stock = 12, asNeeded = true, times = emptyList()).daysRemaining())
        assertNull(med(stock = 12, status = MedicationStatus.SUSPENSO).daysRemaining())
    }
}
