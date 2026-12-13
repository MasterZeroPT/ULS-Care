package ipca.healthcode.ulscare

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import ipca.healthcode.ulscare.ui.appointments.SummaryViewModel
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class SummaryViewModelTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var storeScope : CoroutineScope
    private lateinit var settingsRepo : SettingsRepository
    private lateinit var medDao : FakeMedicationDao
    private lateinit var questionDao : FakeQuestionDao
    private lateinit var appointmentDao : FakeAppointmentDao
    private lateinit var clock : FakeClock
    private lateinit var sync : FakeReminderSync

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val store = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { File(tmp.root, "summary_vm_test.preferences_pb") }
        )
        settingsRepo = SettingsRepository(store)
        medDao = FakeMedicationDao()
        questionDao = FakeQuestionDao()
        appointmentDao = FakeAppointmentDao()
        clock = FakeClock()
        sync = FakeReminderSync()
    }

    @After
    fun tearDown() {
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun estadoVazioNaoMostraAlergiasNemSuplementosDemoEMostraQuandoPreenchidos() = runBlocking {
        val medRepo = MedicationRepository(medDao, clock, sync)
        val questionRepo = QuestionRepository(questionDao, clock)
        val aptRepo = AppointmentRepository(appointmentDao, clock)

        val vm = SummaryViewModel(medRepo, questionRepo, aptRepo, settingsRepo)
        val empty = vm.uiState.first()
        assertTrue(empty.activeMedications.isEmpty())
        assertTrue(empty.pendingQuestions.isEmpty())
        assertNull(empty.nextAppointment)
        assertEquals("Não indicado", empty.allergiesDisplay)
        assertTrue(empty.supplementsDisplay.isEmpty())

        // Simula reposição/preenchimento com dados clínicos reais ou demo.
        medRepo.save(Medication(id = "m1", name = "Metformina", activeIngredient = "Metformina", dose = "1 comp.", asNeeded = true))
        vm.saveClinicalNotes(Seed.DEMO_ALLERGIES, Seed.demoSupplements.joinToString(", "))

        val populated = withTimeout(3_000) {
            vm.uiState.first {
                it.activeMedications.size == 1 &&
                    it.allergiesDisplay == Seed.DEMO_ALLERGIES &&
                    it.supplementsDisplay.size == 2
            }
        }
        assertEquals("Metformina", populated.activeMedications.single().name)
        assertEquals(Seed.demoSupplements, populated.supplementsDisplay)

        // Limpar notas regressa a «Não indicado» e lista vazia.
        vm.saveClinicalNotes("", "")
        val cleared = withTimeout(3_000) {
            vm.uiState.first { it.allergiesDisplay == "Não indicado" && it.supplementsDisplay.isEmpty() }
        }
        assertTrue(cleared.supplementsDisplay.isEmpty())
    }
}
