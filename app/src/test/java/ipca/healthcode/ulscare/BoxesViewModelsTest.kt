package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.PendingMedicationDraftStore
import ipca.healthcode.ulscare.repositories.QuestionRepository
import ipca.healthcode.ulscare.repositories.SaveMedicationOutcome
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
import org.junit.Assert.assertFalse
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
        assertTrue(dupVm.uiState.value.hasPendingCandidate)
        var wentQuestions = false
        dupVm.saveQuestionForNurseOrDoctor { wentQuestions = true }
        assertTrue(wentQuestions)
        assertEquals(1, questionRepo.observeAll().first().size)
    }

    @Test
    fun modoCompararSemConflitoPendenteNaoGravaNaBaseDeDados() = runTest {
        val medDao = FakeMedicationDao()
        val questionDao = FakeQuestionDao()
        val clock = FakeClock()
        val sync = FakeReminderSync()
        val medRepo = MedicationRepository(medDao, clock, sync)
        val questionRepo = QuestionRepository(questionDao, clock)
        val draftStore = PendingMedicationDraftStore()

        val dupVm = DuplicateWarningViewModel(draftStore, medRepo, questionRepo)
        assertFalse(dupVm.uiState.value.hasPendingCandidate)
        assertNotNull(dupVm.uiState.value.conflict)

        var savedCalled = false
        var questionCalled = false
        dupVm.saveAnyway { savedCalled = true }
        dupVm.saveQuestionForNurseOrDoctor { questionCalled = true }

        assertFalse(savedCalled)
        assertFalse(questionCalled)
        assertEquals(0, medDao.getAllOnce().size)
        assertEquals(0, questionDao.getAllOnce().size)
    }

    @Test
    fun addEditValidaCamposEEditarPropriaCaixaNaoDisparaDuplicacao() = runTest {
        val medDao = FakeMedicationDao()
        val clock = FakeClock()
        val sync = FakeReminderSync()
        val medRepo = MedicationRepository(medDao, clock, sync)
        val draftStore = PendingMedicationDraftStore()

        val vm = AddEditMedicationViewModel(medRepo, draftStore)
        var saved = false
        var duplicated = false
        vm.save(onSaved = { saved = true }, onDuplicate = { duplicated = true })
        assertFalse(saved)
        assertFalse(duplicated)
        assertNotNull(vm.uiState.value.error)

        vm.updateName("Metformina 850 mg")
        vm.updateActiveIngredient("Metformina")
        vm.updateDose("1 comprimido ao pequeno-almoço")
        vm.save(onSaved = { saved = true }, onDuplicate = { duplicated = true })
        assertTrue(saved)
        assertFalse(duplicated)

        val stored = medDao.getAllOnce().single()
        val editVm = AddEditMedicationViewModel(medRepo, draftStore)
        editVm.loadIfEditing(stored.id)
        editVm.updateDose("1 comprimido após o jantar")
        var editedSaved = false
        var editedDuplicated = false
        editVm.save(onSaved = { editedSaved = true }, onDuplicate = { editedDuplicated = true })
        assertTrue(editedSaved)
        assertFalse(editedDuplicated)
        assertEquals(1, medDao.getAllOnce().size)
        assertEquals("1 comprimido após o jantar", medDao.getAllOnce().single().dose)
    }

    @Test
    fun questionRepositoryNaoDuplicaDuvidaPendenteComMesmoTextoEContexto() = runTest {
        val questionDao = FakeQuestionDao()
        val clock = FakeClock()
        val repo = QuestionRepository(questionDao, clock)

        val first = repo.add("  Para que serve este medicamento? ", context = "Metformina 850 mg · Comprimidos")
        val dup = repo.add("para que serve este medicamento?", context = "Metformina 850 mg · Comprimidos")
        val otherMed = repo.add("Para que serve este medicamento?", context = "Losartan de potássio 50 mg")

        assertTrue(first is ipca.healthcode.ulscare.repositories.ResultWrapper.Success)
        assertTrue(dup is ipca.healthcode.ulscare.repositories.ResultWrapper.Success)
        assertTrue(otherMed is ipca.healthcode.ulscare.repositories.ResultWrapper.Success)
        assertEquals(2, questionDao.getAllOnce().size)
    }
}
