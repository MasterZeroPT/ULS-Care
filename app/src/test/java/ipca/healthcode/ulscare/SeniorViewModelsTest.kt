package ipca.healthcode.ulscare

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.IntakeRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import ipca.healthcode.ulscare.ui.senior.CallReminderViewModel
import ipca.healthcode.ulscare.ui.senior.SeniorBoxesViewModel
import ipca.healthcode.ulscare.ui.senior.SeniorHelpViewModel
import ipca.healthcode.ulscare.ui.senior.SeniorHelpViewState
import ipca.healthcode.ulscare.ui.senior.SeniorHomeViewModel
import ipca.healthcode.ulscare.ui.theme.boxColorLabelPt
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class SeniorViewModelsTest {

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
            produceFile = { File(tmp.root, "senior_vm_test.preferences_pb") }
        )
        settingsRepo = SettingsRepository(store)
        medDao = FakeMedicationDao()
        intakeDao = FakeIntakeDao()
        questionDao = FakeQuestionDao()
        appointmentDao = FakeAppointmentDao()
        clock = FakeClock(timeMillisOn(2026, Calendar.NOVEMBER, 21, 19, 30))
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
    fun seniorHomeViewModelMostraUmaTomaMarcaDesfazEAdia() = runBlocking {
        medRepo.save(
            Medication(
                id = "m1",
                name = "Metformina 850 mg",
                activeIngredient = "Metformina",
                strength = "850 mg",
                dose = "1 comprimido ao jantar",
                purpose = "Açúcar no sangue",
                colorHex = 0xFF1A5F54L,
                times = listOf("08:00", "20:00"),
                stockQty = 10,
                createdAt = timeMillisOn(2026, Calendar.NOVEMBER, 10, 8, 0),
            )
        )
        intakeRepo.register("m1", date = clock.todayDate(), time = "08:00", status = IntakeStatus.TOMADA)

        val vm = SeniorHomeViewModel(medRepo, intakeRepo, settingsRepo, clock)
        val initial = withTimeout(3_000) {
            vm.uiState.first { !it.isLoading && it.currentDose?.time == "20:00" }
        }
        assertEquals(1, initial.takenCount)
        assertEquals(2, initial.totalCount)
        assertFalse(initial.allDoneToday)
        assertTrue(initial.speechSummary.contains("Metformina"))
        assertTrue(initial.speechSummary.contains("caixa verde"))

        // Adiar 20 min
        val dose = requireNotNull(initial.currentDose)
        vm.snooze20Min(dose)
        val snoozed = withTimeout(3_000) {
            vm.uiState.first { it.currentDose?.snoozedUntilMillis != null }
        }
        assertNotNull(snoozed.currentDose?.snoozedUntilMillis)

        // Marcar tomada -> todas concluídas hoje + stock decrementado
        vm.markTaken(requireNotNull(snoozed.currentDose))
        val afterTaken = withTimeout(3_000) {
            vm.uiState.first { it.allDoneToday && it.takenCount == 2 }
        }
        assertTrue(afterTaken.allDoneToday)
        assertEquals(8, medRepo.getByIdOnce("m1")?.stockQty)

        // Desfazer devolve stock e volta a pendente
        vm.undoDose(requireNotNull(afterTaken.currentDose))
        val afterUndo = withTimeout(3_000) {
            vm.uiState.first { !it.allDoneToday && it.takenCount == 1 }
        }
        assertFalse(afterUndo.allDoneToday)
        assertEquals(9, medRepo.getByIdOnce("m1")?.stockQty)

        // Registar segunda toma como NAO_TOMADA não marca allDoneToday = true
        intakeRepo.register("m1", date = clock.todayDate(), time = "20:00", status = IntakeStatus.NAO_TOMADA)
        val afterMissed = withTimeout(3_000) {
            vm.uiState.first { it.currentDose?.intake?.status == IntakeStatus.NAO_TOMADA }
        }
        assertFalse(afterMissed.allDoneToday)
    }

    @Test
    fun seniorHomeMomentHeadingECoresEmPortugues() {
        assertEquals("Toma da manhã", SeniorHomeViewModel.momentHeadingForTime("08:00"))
        assertEquals("Toma do almoço", SeniorHomeViewModel.momentHeadingForTime("13:00"))
        assertEquals("Toma da noite", SeniorHomeViewModel.momentHeadingForTime("20:00"))
        assertEquals("Toma ao deitar", SeniorHomeViewModel.momentHeadingForTime("22:30"))
        assertEquals("caixa verde", boxColorLabelPt(0xFF1A5F54L))
        assertEquals("caixa castanha", boxColorLabelPt(0xFF9E6D38L))
        assertEquals("caixa azul", boxColorLabelPt(0xFF2B6699L))
    }

    @Test
    fun seniorBoxesViewModelSeparaAtivasESuspensasEGeraResumoFalado() = runBlocking {
        val activeMed = Medication(
            id = "m1",
            name = "Losartan 50 mg",
            activeIngredient = "Losartan",
            strength = "50 mg",
            dose = "1 comprimido de manhã",
            purpose = "Tensão arterial",
            colorHex = 0xFF9E6D38L,
            times = listOf("08:00"),
            stockQty = 1,
            status = MedicationStatus.ATIVO,
        )
        val pausedMed = Medication(
            id = "m2",
            name = "Ibuprofeno",
            activeIngredient = "Ibuprofeno",
            strength = "400 mg",
            dose = "1 comprimido",
            times = listOf("12:00"),
            stockQty = 10,
            status = MedicationStatus.SUSPENSO,
        )
        medRepo.save(activeMed)
        medRepo.save(pausedMed)

        val vm = SeniorBoxesViewModel(medRepo)
        val state = withTimeout(3_000) {
            vm.uiState.first { !it.isLoading && it.active.size == 1 && it.paused.size == 1 }
        }
        assertEquals("m1", state.active.single().id)
        assertEquals("m2", state.paused.single().id)
        assertTrue(state.speechSummary.contains("Losartan"))

        val medSpeech = SeniorBoxesViewModel.medicationSpeech(activeMed)
        assertTrue(medSpeech.contains("caixa castanha"))
        assertTrue(medSpeech.contains("Tensão arterial"))
        assertTrue(medSpeech.contains("só dá para 1 dia"))

        val emptyMedSpeech = SeniorBoxesViewModel.medicationSpeech(activeMed.copy(stockQty = 0))
        assertTrue(emptyMedSpeech.contains("acabou em casa"))
    }

    @Test
    fun seniorHelpViewModelGravaDuvidaPorVozECarregaContactoDaEquipa() = runBlocking {
        val vm = SeniorHelpViewModel(questionRepo, appointmentRepo)
        val initial = withTimeout(3_000) { vm.uiState.first() }
        assertEquals(SeniorHelpViewState.DEFAULT_CARE_TEAM_PHONE, initial.careTeamPhone)
        assertEquals(0, initial.pendingQuestionsCount)

        // Consulta com contacto atualiza o número da equipa no cartão de Ajuda
        appointmentRepo.save(
            Appointment(
                id = "a1",
                title = "Consulta de Medicina Geral",
                dateText = "2026-11-28",
                timeText = "10:00",
                place = "USF Barcelos · Piso 1",
                contact = "253 809 200",
            )
        )
        val withApt = withTimeout(3_000) {
            vm.uiState.first { it.careTeamPhone == "253809200" }
        }
        assertEquals("USF Barcelos", withApt.careTeamLabel)

        // Texto em branco mostra aviso e não guarda
        vm.saveVoiceQuestion("   ", byVoice = true)
        assertNotNull(vm.uiState.value.error)
        assertEquals(0, questionRepo.observeAll().first().size)

        // Gravar dúvida por voz guarda com byVoice = true
        val savedDeferred = CompletableDeferred<String>()
        vm.saveVoiceQuestion("Posso tomar o comprimido antes do pequeno-almoço?", byVoice = true) {
            savedDeferred.complete(it)
        }
        assertEquals("Posso tomar o comprimido antes do pequeno-almoço?", withTimeout(3_000) { savedDeferred.await() })

        val afterSave = withTimeout(3_000) {
            vm.uiState.first { it.pendingQuestionsCount == 1 }
        }
        assertNull(afterSave.error)
        val savedQ = questionRepo.observeAll().first().single()
        assertTrue(savedQ.byVoice)
        assertEquals("Posso tomar o comprimido antes do pequeno-almoço?", savedQ.text)
    }

    @Test
    fun callReminderViewModelCarregaTomaAdiaSemMarcarTomada() = runBlocking {
        medRepo.save(
            Medication(
                id = "m1",
                name = "Metformina 850 mg",
                activeIngredient = "Metformina",
                strength = "850 mg",
                dose = "1 comprimido ao jantar",
                colorHex = 0xFF1A5F54L,
                times = listOf("20:00"),
                stockQty = 12,
                createdAt = timeMillisOn(2026, Calendar.NOVEMBER, 10, 8, 0),
            )
        )

        val vm = CallReminderViewModel(medRepo, intakeRepo, clock)
        vm.load(medicationId = null, date = null, time = null)
        val loaded = withTimeout(3_000) { vm.uiState.first { it.isReady } }
        assertEquals("20:00", loaded.timeLabel)
        assertEquals("Metformina 850 mg", loaded.medicationTitle)
        assertTrue(loaded.doseLine.contains("Caixa verde"))
        assertTrue(loaded.speechText.contains("Não é uma chamada telefónica"))

        // Adiar 20 min agenda snooze sem criar registo de TOMADA
        val done = CompletableDeferred<Unit>()
        vm.snooze20Min { done.complete(Unit) }
        withTimeout(3_000) { done.await() }

        assertNull(intakeDao.getByKeyOnce("m1", clock.todayDate(), "20:00"))
        assertNotNull(settingsRepo.snoozedDoses.first()["m1|${clock.todayDate()}|20:00"])
    }

    private fun timeMillisOn(year : Int, month : Int, day : Int, hour : Int, minute : Int) : Long =
        Calendar.getInstance().apply {
            set(year, month, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
