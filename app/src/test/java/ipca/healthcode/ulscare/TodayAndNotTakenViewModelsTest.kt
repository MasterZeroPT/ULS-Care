package ipca.healthcode.ulscare

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import ipca.healthcode.ulscare.ui.today.HistoryViewModel
import ipca.healthcode.ulscare.ui.today.NotTakenViewModel
import ipca.healthcode.ulscare.ui.today.TodayViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class TodayAndNotTakenViewModelsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var storeScope : CoroutineScope
    private lateinit var settingsRepo : SettingsRepository
    private lateinit var medDao : FakeMedicationDao
    private lateinit var intakeDao : FakeIntakeDao
    private lateinit var questionDao : FakeQuestionDao
    private lateinit var appointmentDao : FakeAppointmentDao
    private lateinit var clock : FakeClock
    private lateinit var sync : FakeReminderSync
    private lateinit var medRepo : MedicationRepository
    private lateinit var intakeRepo : IntakeRepository
    private lateinit var questionRepo : QuestionRepository
    private lateinit var appointmentRepo : AppointmentRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val store = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { File(tmp.root, "today_vm_test.preferences_pb") }
        )
        settingsRepo = SettingsRepository(store)
        medDao = FakeMedicationDao()
        intakeDao = FakeIntakeDao()
        questionDao = FakeQuestionDao()
        appointmentDao = FakeAppointmentDao()
        clock = FakeClock(timeMillisOn(2026, Calendar.APRIL, 12, 19, 30))
        sync = FakeReminderSync()
        medRepo = MedicationRepository(medDao, clock, sync)
        intakeRepo = IntakeRepository(medDao, intakeDao, settingsRepo, clock, sync, FakeTransactionRunner())
        questionRepo = QuestionRepository(questionDao, clock)
        appointmentRepo = AppointmentRepository(appointmentDao, clock)
    }

    @After
    fun tearDown() {
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun todayViewModelAvancaProximaTomaComRelogioMarcaDesfazEAdia() = runBlocking {
        medRepo.save(
            Medication(
                id = "m1",
                name = "Metformina 850 mg",
                activeIngredient = "Metformina",
                strength = "850 mg",
                dose = "1 comp.",
                times = listOf("08:00", "20:00"),
                stockQty = 10,
                createdAt = timeMillisOn(2026, Calendar.APRIL, 10, 8, 0),
            )
        )
        // A toma das 08:00 já foi tomada.
        intakeRepo.register("m1", date = clock.todayDate(), time = "08:00", status = IntakeStatus.TOMADA)

        val vm = TodayViewModel(medRepo, intakeRepo, appointmentRepo, settingsRepo, GlossaryRepository(), clock)
        val initial = withTimeout(3_000) {
            vm.uiState.first { it.todayTotal == 2 && it.nextDose?.time == "20:00" }
        }
        assertEquals("20:00", initial.nextDose?.time)
        assertEquals(1, initial.todayDone)
        assertEquals(2, initial.todayTotal)

        // Adiar 20 min ativa snooze e, quando o relógio avança 21 min, expira automaticamente.
        vm.snooze20Min(initial.nextDose!!)
        val snoozed = withTimeout(3_000) {
            vm.uiState.first { it.nextDose?.snoozedUntilMillis != null }
        }
        assertNotNull(snoozed.nextDose?.snoozedUntilMillis)

        clock.now = timeMillisOn(2026, Calendar.APRIL, 12, 19, 51)
        val expired = withTimeout(3_000) {
            vm.uiState.first { it.nextDose?.snoozedUntilMillis == null }
        }
        assertNull(expired.nextDose?.snoozedUntilMillis)

        // Marcar tomada e desfazer devolve stock e limpa estado.
        vm.markTaken(expired.nextDose!!)
        val afterTaken = withTimeout(3_000) {
            vm.uiState.first { it.todayDone == 2 && it.stockTiles.singleOrNull()?.stockQty == 8 }
        }
        assertEquals(2, afterTaken.todayDone)
        assertEquals(8, medRepo.getByIdOnce("m1")?.stockQty)

        val takenDose = afterTaken.todayDoses.first { it.time == "20:00" }
        vm.undoDose(takenDose)
        val afterUndo = withTimeout(3_000) {
            vm.uiState.first { it.todayDone == 1 && it.stockTiles.singleOrNull()?.stockQty == 9 }
        }
        assertEquals(1, afterUndo.todayDone)
        assertEquals(9, medRepo.getByIdOnce("m1")?.stockQty)
    }

    @Test
    fun notTakenViewModelGravaMotivoENotaDeDuvidaLigadaAToma() = runBlocking {
        medRepo.save(
            Medication(
                id = "m1",
                name = "Losartan 50 mg",
                activeIngredient = "Losartan",
                strength = "50 mg",
                dose = "1 comp.",
                times = listOf("08:00"),
                stockQty = 14,
            )
        )
        val date = clock.todayDate()
        val vm = NotTakenViewModel(medRepo, intakeRepo, questionRepo)
        vm.load("m1", "08:00")

        val missedDone = CompletableDeferred<Unit>()
        vm.recordMissed("m1", date, "08:00", "Esqueci-me") { missedDone.complete(Unit) }
        withTimeout(3_000) { missedDone.await() }
        assertEquals(IntakeStatus.NAO_TOMADA, intakeDao.getByKeyOnce("m1", date, "08:00")?.status)
        assertEquals("Esqueci-me", intakeDao.getByKeyOnce("m1", date, "08:00")?.reason)

        vm.updateQuestionText("Posso tomar à tarde?")
        val doubtDone = CompletableDeferred<Unit>()
        vm.saveDoubtAndOpenQuestions("m1", date, "08:00") { doubtDone.complete(Unit) }
        withTimeout(3_000) { doubtDone.await() }
        assertEquals(IntakeStatus.DUVIDA, intakeDao.getByKeyOnce("m1", date, "08:00")?.status)

        val questions = questionRepo.observeAll().first()
        assertEquals(1, questions.size)
        assertEquals(Intake.key("m1", date, "08:00"), questions.single().intakeId)
        assertEquals("Posso tomar à tarde?", questions.single().text)
    }

    @Test
    fun historyViewModelSelecionaDiaAnteriorEFiltraCaixasPorCriacao() = runBlocking {
        val today = clock.todayDate()
        val yesterdayMillis = clock.now - 86_400_000L
        val yesterday = clock.dateKey(yesterdayMillis)
        val futureDay = clock.dateKey(clock.now + 86_400_000L)

        medRepo.save(
            Medication(
                id = "m_old",
                name = "Metformina",
                activeIngredient = "Metformina",
                strength = "850 mg",
                dose = "1 comp.",
                times = listOf("08:00"),
                stockQty = 10,
                createdAt = clock.now - 5L * 86_400_000L,
            )
        )
        medRepo.save(
            Medication(
                id = "m_today",
                name = "Nova Caixa",
                activeIngredient = "Vitamina D",
                strength = "1000 UI",
                dose = "1 comp.",
                times = listOf("12:00"),
                stockQty = 10,
                createdAt = clock.now,
            )
        )
        intakeRepo.register(medicationId = "m_old", date = yesterday, time = "08:00", status = IntakeStatus.TOMADA)

        val vm = HistoryViewModel(medRepo, intakeRepo, clock)
        val initial = withTimeout(3_000) { vm.uiState.first { it.selectedDateKey == today && it.selectedDoses.size == 2 } }
        assertEquals("Tomas de hoje", initial.selectedDateTitle)

        // Tentar selecionar dia futuro não altera seleção
        vm.selectDate(futureDay)
        assertEquals(today, vm.uiState.value.selectedDateKey)

        // Selecionar ontem filtra a caixa criada só hoje e mostra toma de ontem como tomada
        vm.selectDate(yesterday)
        val onYesterday = withTimeout(3_000) {
            vm.uiState.first { it.selectedDateKey == yesterday && !it.isSelectedToday }
        }
        assertEquals(1, onYesterday.selectedDoses.size)
        assertEquals("m_old", onYesterday.selectedDoses.single().medication.id)
        assertEquals(IntakeStatus.TOMADA, onYesterday.selectedDoses.single().intake?.status)
    }

    private fun timeMillisOn(year : Int, month : Int, day : Int, hour : Int, minute : Int) : Long =
        Calendar.getInstance().apply {
            set(year, month, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
