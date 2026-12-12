package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.PendingMedicationDraftStore
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.ui.boxes.AddEditMedicationViewModel
import ipca.healthcode.ulscare.ui.boxes.DuplicateWarningViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BoxesViewModelsTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun adicionarCaixaDuplicadaAbreAvisoEGuardaDuvidaOuGuardaNaMesma() = runTest {
        val medDao = FakeMedicationDao()
        val questionDao = FakeQuestionDao()
        val clock = FakeClock()
        val sync = FakeReminderSync()
        val medRepo = MedicationRepository(medDao, clock, sync)
        val questionRepo = QuestionRepository(questionDao, clock)
        val draftStore = PendingMedicationDraftStore()

        medRepo.save(
            Medication(
                id = "m1",
                name = "Ben-u-ron 500 mg",
                activeIngredient = "Paracetamol",
                strength = "500 mg",
                dose = "1 comp.",
                asNeeded = true,
            )
        )

        val addVm = AddEditMedicationViewModel(medRepo, draftStore)
        addVm.updateName("Paracetamol Genérico")
        addVm.updateActiveIngredient("paracetamol")
        addVm.updateStrength("500 mg")
        addVm.updateDose("1 comprimido se dor")
        addVm.setAsNeeded(true)

        var duplicated = false
        var savedDirectly = false
        addVm.save(onSaved = { savedDirectly = true }, onDuplicate = { duplicated = true })
        assertTrue(duplicated)
        assertTrue(!savedDirectly)
        assertNotNull(draftStore.conflict.value)

        val dupVm = DuplicateWarningViewModel(draftStore, medRepo, questionRepo)
        var wentQuestions = false
        dupVm.saveQuestionForNurseOrDoctor { wentQuestions = true }
        assertTrue(wentQuestions)
        assertEquals(1, questionRepo.observeAll().first().size)
    }
}
