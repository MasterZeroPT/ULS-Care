package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import ipca.healthcode.ulscare.repositories.LessonsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
        assertEquals(5, lessons.allGuides().size)
        assertNotNull(lessons.getGuide("metformina"))
        assertTrue(lessons.search("hipericão").isNotEmpty())
        assertEquals(4, glossary.allTerms().size)
        assertTrue(glossary.search("Princípio ativo").isNotEmpty())
        assertEquals(3, glossary.carePlaces().size)
    }
}
