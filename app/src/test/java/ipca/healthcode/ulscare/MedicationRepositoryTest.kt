package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.ResultWrapper
import ipca.healthcode.ulscare.repositories.SaveMedicationOutcome
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MedicationRepositoryTest {

    private lateinit var dao : FakeMedicationDao
    private lateinit var clock : FakeClock
    private lateinit var reminderSync : FakeReminderSync
    private lateinit var repository : MedicationRepository

    @Before
    fun setUp() {
        dao = FakeMedicationDao()
        clock = FakeClock(1_000_000L)
        reminderSync = FakeReminderSync()
        repository = MedicationRepository(dao, clock, reminderSync)
    }

    @Test
    fun detetaPrincipioAtivoDuplicadoAoGuardar() = runBlocking {
        val benuron = Medication(
            id = "m1",
            name = "Ben-u-ron 500 mg",
            activeIngredient = "Paracetamol",
            dose = "1 comp. se dor",
            asNeeded = true,
            stockQty = 10,
        )
        assertTrue(repository.save(benuron).data is SaveMedicationOutcome.Saved)

        val generico = Medication(
            id = "m2",
            name = "Paracetamol Genérico",
            activeIngredient = "  paracetámol ",
            dose = "1 comp. se febre",
            asNeeded = true,
            stockQty = 20,
        )
        val result = repository.save(generico)
        assertTrue(result is ResultWrapper.Success)
        val outcome = result.data as SaveMedicationOutcome.DuplicateFound
        assertEquals(1, outcome.existing.size)
        assertEquals("m1", outcome.existing.first().id)

        // Com confirmação explícita guarda na mesma
        val confirmed = repository.save(generico, allowDuplicate = true)
        assertTrue(confirmed.data is SaveMedicationOutcome.Saved)
        assertEquals(2, repository.observeAll().first().size)
    }

    @Test
    fun suspenderRetomarTerminarEAjustarStock() = runBlocking {
        val med = Medication(
            id = "m1",
            name = "Metformina",
            activeIngredient = "Metformina",
            dose = "1 comp.",
            times = listOf("08:00", "20:00"),
            stockQty = 2,
        )
        repository.save(med)
        assertEquals(1, reminderSync.scheduled.size)

        repository.suspendMedication("m1")
        assertEquals(MedicationStatus.SUSPENSO, repository.getByIdOnce("m1")?.status)
        assertEquals(1, reminderSync.cancelled.size)

        repository.resumeMedication("m1")
        assertEquals(MedicationStatus.ATIVO, repository.getByIdOnce("m1")?.status)
        assertEquals(2, reminderSync.scheduled.size)

        repository.adjustStock("m1", -5)
        assertEquals(0, repository.getByIdOnce("m1")?.stockQty)

        repository.adjustStock("m1", 20)
        assertEquals(20, repository.getByIdOnce("m1")?.stockQty)

        repository.finishMedication("m1")
        assertEquals(MedicationStatus.TERMINADO, repository.getByIdOnce("m1")?.status)
        assertEquals(2, reminderSync.cancelled.size)

        // Nova caixa com o mesmo princípio ativo não avisa quando a anterior já terminou
        val nova = med.copy(id = "m2", name = "Metformina Nova")
        assertTrue(repository.save(nova).data is SaveMedicationOutcome.Saved)
    }

    @Test
    fun editarHorasCancelaHorariosAntigosAntesDeAgendarNovos() = runBlocking {
        val original = Medication(
            id = "m1",
            name = "Losartan",
            activeIngredient = "Losartan",
            dose = "1 comp.",
            times = listOf("08:00"),
            stockQty = 10,
        )
        repository.save(original)

        val edited = original.copy(times = listOf("09:00"))
        repository.save(edited)

        assertEquals(listOf("08:00"), reminderSync.cancelled.last().times)
        assertEquals(listOf("09:00"), reminderSync.scheduled.last().times)
    }
}
