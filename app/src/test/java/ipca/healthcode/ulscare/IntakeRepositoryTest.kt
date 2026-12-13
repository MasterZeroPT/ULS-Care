package ipca.healthcode.ulscare

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ipca.healthcode.ulscare.database.MedicationEntity
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class IntakeRepositoryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var scope : CoroutineScope
    private lateinit var medDao : FakeMedicationDao
    private lateinit var intakeDao : FakeIntakeDao
    private lateinit var settingsRepo : SettingsRepository
    private lateinit var clock : FakeClock
    private lateinit var reminderSync : FakeReminderSync
    private lateinit var repository : IntakeRepository

    @Before
    fun setUp() {
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val store = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(tmp.root, "intake_test.preferences_pb") }
        )
        settingsRepo = SettingsRepository(store)
        medDao = FakeMedicationDao()
        intakeDao = FakeIntakeDao()
        clock = FakeClock()
        reminderSync = FakeReminderSync()
        repository = IntakeRepository(medDao, intakeDao, settingsRepo, clock, reminderSync, FakeTransactionRunner())
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun nextDoseEscolhePendenteFuturaOuEmAtraso() {
        val m1 = Medication(
            id = "m1",
            name = "Metformina",
            activeIngredient = "Metformina",
            dose = "1 comp.",
            times = listOf("08:00", "20:00"),
        )
        val date = "2026-11-21"
        val doses = IntakeRepository.buildOccurrences(
            activeMeds = listOf(m1),
            date = date,
            intakesByKey = emptyMap(),
            snoozes = emptyMap(),
            nowMillis = clock.nowMillis(),
        )
        assertEquals("08:00", IntakeRepository.nextDose(doses, 7 * 60)?.time)
        assertEquals("20:00", IntakeRepository.nextDose(doses, 10 * 60)?.time)
        // Se já passou das 20:00 e ambas estão por registar, mostra a pendente
        assertEquals("08:00", IntakeRepository.nextDose(doses, 21 * 60)?.time)
    }

    @Test
    fun registarTomadaDuasVezesNaoDescontaStockADobrarEDesfazerRepoe() = runBlocking {
        val med = Medication(
            id = "m1",
            name = "Metformina",
            activeIngredient = "Metformina",
            dose = "1 comp.",
            times = listOf("20:00"),
            stockQty = 10,
        )
        medDao.upsert(MedicationEntity.fromModel(med))
        val today = clock.todayDate()

        repository.register("m1", today, "20:00", IntakeStatus.TOMADA, registeredBy = "Ricardo")
        repository.register("m1", today, "20:00", IntakeStatus.TOMADA, registeredBy = "Notificação")
        assertEquals(9, medDao.getByIdOnce("m1")?.stockQty)
        assertEquals(IntakeStatus.TOMADA, repository.observeTodayDoses().first().first().intake?.status)
        assertEquals(listOf("m1" to "20:00"), reminderSync.cancelledSnoozes.take(1))

        repository.undo("m1", today, "20:00")
        assertEquals(10, medDao.getByIdOnce("m1")?.stockQty)
        assertNull(repository.observeTodayDoses().first().first().intake)
    }

    @Test
    fun adiarNaoGravaIntakeEAdiamentoExpiradoNaoApareceAtivo() = runBlocking {
        val med = Medication(
            id = "m1",
            name = "Metformina",
            activeIngredient = "Metformina",
            dose = "1 comp.",
            times = listOf("20:00"),
            stockQty = 10,
        )
        val prn = Medication(
            id = "m2",
            name = "Paracetamol",
            activeIngredient = "Paracetamol",
            dose = "Se dor",
            asNeeded = true,
            status = MedicationStatus.ATIVO,
        )
        medDao.upsertAll(listOf(MedicationEntity.fromModel(med), MedicationEntity.fromModel(prn)))
        val today = clock.todayDate()

        repository.snooze20Min("m1", today, "20:00")
        val doses : List<DoseOccurrence> = repository.observeTodayDoses().first()
        // PRN não entra nas tomas agendadas
        assertEquals(1, doses.size)
        assertNull(doses.first().intake)
        assertEquals(clock.nowMillis() + IntakeRepository.SNOOZE_MILLIS, doses.first().snoozedUntilMillis)
        assertEquals(listOf("m1" to "20:00"), reminderSync.snoozed)

        // Quando o relógio passa da hora do adiamento, já não aparece adiada
        clock.now += IntakeRepository.SNOOZE_MILLIS + 1_000L
        val afterExpiry = repository.observeTodayDoses().first()
        assertNull(afterExpiry.first().snoozedUntilMillis)
    }

    @Test
    fun registarComStockZeroEDesfazerOuMudarEstadoNaoCriaStockFantasma() = runBlocking {
        val med = Medication(
            id = "m1",
            name = "Metformina",
            activeIngredient = "Metformina",
            dose = "1 comp.",
            times = listOf("20:00"),
            stockQty = 0,
        )
        medDao.upsert(MedicationEntity.fromModel(med))
        val today = clock.todayDate()

        repository.register("m1", today, "20:00", IntakeStatus.TOMADA)
        assertEquals(0, medDao.getByIdOnce("m1")?.stockQty)

        repository.undo("m1", today, "20:00")
        assertEquals(0, medDao.getByIdOnce("m1")?.stockQty)

        repository.register("m1", today, "20:00", IntakeStatus.TOMADA)
        repository.register("m1", today, "20:00", IntakeStatus.NAO_TOMADA, reason = "Engano")
        assertEquals(0, medDao.getByIdOnce("m1")?.stockQty)
    }

    @Test
    fun observeTodayDosesReageAViradaDaMeiaNoite() = runBlocking {
        val med = Medication(
            id = "m1",
            name = "Metformina",
            activeIngredient = "Metformina",
            dose = "1 comp.",
            times = listOf("08:00"),
            stockQty = 10,
        )
        medDao.upsert(MedicationEntity.fromModel(med))
        val day1 = clock.todayDate()
        val flow = repository.observeTodayDoses()
        assertEquals(day1, flow.first().single().date)

        clock.now += 24L * 60L * 60L * 1000L
        val day2 = clock.todayDate()
        assertEquals(day2, flow.first().single().date)
    }
}
