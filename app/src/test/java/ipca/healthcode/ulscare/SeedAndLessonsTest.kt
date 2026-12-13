package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import ipca.healthcode.ulscare.repositories.LessonsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedAndLessonsTest {

    @Test
    fun seedDoRicardoTemTresCaixasConsultaDuvidasEChecklists() {
        val meds = Seed.medications(10_000L)
        assertEquals(3, meds.size)
        assertTrue(meds.first { it.id == "m3" }.asNeeded)
        assertEquals(2, Seed.questions(10_000L).size)
        assertEquals(1, Seed.appointments(10_000L).size)
        assertEquals(12, Seed.checklistItems().size)
    }

    @Test
    fun guiasEDicionarioPesquisamOffline() {
        val lessons = LessonsRepository()
        val glossary = GlossaryRepository()
        assertEquals(6, lessons.allGuides().size)
        assertNotNull(lessons.getGuide("metformina"))
        assertNotNull(lessons.getGuide("paracetamol"))
        assertTrue(lessons.search("hipericão").isNotEmpty())
        assertEquals(4, glossary.allTerms().size)
        assertTrue(glossary.search("Princípio ativo").isNotEmpty())
        assertEquals(3, glossary.carePlaces().size)
    }

    @Test
    fun guideIdForCorrespondeMedicamentosConhecidosEDevolveNullParaDesconhecidos() {
        val lessons = LessonsRepository()
        val paracetamol = Medication(id = "p1", name = "Paracetamol · Caixa C", activeIngredient = "Paracetamol", dose = "1 comp.")
        val benuron = Medication(id = "p2", name = "Ben-u-ron 500 mg", activeIngredient = "", dose = "1 comp.")
        val losartan = Medication(id = "l1", name = "Caixa B", activeIngredient = "Losartan de potássio", dose = "1 comp.")
        val desconhecido = Medication(id = "x1", name = "Suplemento X", activeIngredient = "Omega 3", dose = "1 comp.")

        assertEquals("paracetamol", lessons.guideIdFor(paracetamol))
        assertEquals("paracetamol", lessons.guideIdFor(benuron))
        assertEquals("losartan", lessons.guideIdFor(losartan))
        assertNull(lessons.guideIdFor(desconhecido))
    }
}
