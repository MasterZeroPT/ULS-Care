package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.ocr.BarcodeKind
import ipca.healthcode.ulscare.ocr.BarcodeParser
import ipca.healthcode.ulscare.ocr.OcrExtractor
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.ocr.ScanOrigin
import ipca.healthcode.ulscare.repositories.LeafletCatalogRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.PendingMedicationDraftStore
import ipca.healthcode.ulscare.repositories.PendingScanDraftStore
import ipca.healthcode.ulscare.ui.scan.ScanCameraViewModel
import ipca.healthcode.ulscare.ui.scan.ScanReviewViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScanAndOcrTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val catalog = LeafletCatalogRepository.forTests()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun barcodeParserDescodificaGs1DataMatrixCompactoEComParenteses() {
        // Formato compacto com prefixo AIM ]d2, FNC1 (\u001D), validade dia 00 e número de série (AI 21)
        val compact = "]d201056000000000111727110010LOTE99\u001D21SERIE123456"
        val parsedCompact = BarcodeParser.parse(compact, isDataMatrix = true)
        assertNotNull(parsedCompact)
        assertEquals(BarcodeKind.GS1_DATAMATRIX, parsedCompact?.kind)
        assertEquals("05600000000011", parsedCompact?.gtin14)
        assertEquals("11/2027", parsedCompact?.expiryFormatted)
        assertEquals("LOTE99", parsedCompact?.batchNumber)

        // Formato com parênteses explícitos
        val paren = "(01)05600000000035(17)280531(10)AB42C"
        val parsedParen = BarcodeParser.parse(paren, isDataMatrix = true)
        assertNotNull(parsedParen)
        assertEquals("05600000000035", parsedParen?.gtin14)
        assertEquals("05/2028", parsedParen?.expiryFormatted)
        assertEquals("AB42C", parsedParen?.batchNumber)
    }

    @Test
    fun barcodeParserValidaEan13ENormalizaParaGtin14() {
        // 5600000000014 tem dígito de controlo EAN-13 válido (soma = 5*1 + 6*3 + 1*3 = 26 -> dígito 4).
        val valid = BarcodeParser.parse("5600000000014", isDataMatrix = false)
        assertNotNull(valid)
        assertEquals(BarcodeKind.EAN_13, valid?.kind)
        assertEquals("05600000000014", valid?.gtin14)

        val customCatalog = LeafletCatalogRepository.forTests(
            LeafletCatalogRepository.DEFAULT_LEAFLETS.map {
                if (it.key == "metformina") it.copy(gtin = "05600000000014") else it
            }
        )
        val draft = OcrExtractor.fromBarcode(valid!!, customCatalog)
        assertEquals(ScanOrigin.EAN13, draft.origin)
        assertTrue(draft.catalogMatched)
        assertFalse(draft.lowConfidence)
        assertEquals("Metformina", draft.activeIngredient)
        assertEquals("850 mg", draft.strength)

        // Dígito de controlo errado não é aceite como EAN-13 válido com gtin14
        val badChecksum = BarcodeParser.parse("5600000000019", isDataMatrix = false)
        assertNull(badChecksum?.gtin14)
    }

    @Test
    fun ocrReceitaAnonimizaDadosPessoaisEExtraiMedicamento() {
        val rawPrescription = """
            SNS - Receita Médica
            Utente: Maria da Conceição Silva
            N.º Utente: 123456789
            NIF: 234567890
            Morada: Rua das Flores, 42
            4750-123 Barcelos
            Médico: Dr. António Pereira
            Receita n.º: 1234567890123456789
            Losartan Generis 50 mg
            Tomar 1 comprimido ao pequeno-almoço
        """.trimIndent()

        val draft = OcrExtractor.fromOcrText(rawPrescription, ScanMode.PRESCRIPTION, catalog)
        assertEquals(ScanOrigin.OCR_PRESCRIPTION, draft.origin)
        assertTrue(draft.catalogMatched)
        assertFalse(draft.lowConfidence)
        assertEquals("Losartan", draft.activeIngredient)
        assertEquals("50 mg", draft.strength)
        assertEquals(listOf(DayMoment.MANHA), draft.moments)

        // Garante que nenhum dado pessoal sobreviveu no texto anonimizado
        assertFalse(draft.rawAnonymizedText.contains("Maria"))
        assertFalse(draft.rawAnonymizedText.contains("123456789"))
        assertFalse(draft.rawAnonymizedText.contains("234567890"))
        assertFalse(draft.rawAnonymizedText.contains("4750-123"))
        assertFalse(draft.rawAnonymizedText.contains("Rua das Flores"))
        assertTrue(draft.removedPersonalData.isNotEmpty())
    }

    @Test
    fun ocrCaixaForaDoCatalogoExtraiNomeDoseEHorarios() {
        val rawBox = """
            Brufen 400 mg
            Comprimidos revestidos
            Tomar 1 comprimido de 8/8h se dor ou febre
        """.trimIndent()

        val draft = OcrExtractor.fromOcrText(rawBox, ScanMode.BOX, catalog)
        assertEquals(ScanOrigin.OCR_BOX, draft.origin)
        assertFalse(draft.catalogMatched)
        assertFalse(draft.lowConfidence)
        assertEquals("Brufen 400 mg", draft.name)
        assertEquals("Brufen", draft.activeIngredient)
        assertEquals("400 mg", draft.strength)
        assertTrue(draft.asNeeded)
        assertTrue(draft.times.isEmpty())
    }

    @Test
    fun fluxoCamaraRevisaoExigeConfirmacaoHumanaEDetetaDuplicacaoEAgendaAlarmes() = runTest {
        val medDao = FakeMedicationDao()
        val clock = FakeClock()
        val sync = FakeReminderSync()
        val medRepo = MedicationRepository(medDao, clock, sync)
        val scanStore = PendingScanDraftStore()
        val dupStore = PendingMedicationDraftStore()

        val cameraVm = ScanCameraViewModel(catalog, scanStore)
        cameraVm.initMode(ScanMode.CODE)
        val parsedMetformina = BarcodeParser.parse("(01)05600000000011(17)271231(10)B01", isDataMatrix = true)!!
        var openedReview = false
        cameraVm.onBarcodeDetected(parsedMetformina) { openedReview = true }
        assertTrue(openedReview)
        assertNotNull(scanStore.draft.value)

        val reviewVm = ScanReviewViewModel(scanStore, medRepo, dupStore)
        assertTrue(reviewVm.uiState.value.hasDraft)
        assertFalse(reviewVm.uiState.value.confirmedByHuman)

        // Sem confirmar revisão humana não pode gravar
        var saved = false
        var duplicated = false
        reviewVm.confirmAndCompare(onSaved = { saved = true }, onDuplicate = { duplicated = true })
        assertFalse(saved)
        assertFalse(duplicated)
        assertNotNull(reviewVm.uiState.value.error)

        // Após confirmação humana guarda e agenda alarmes
        reviewVm.toggleHumanConfirmation()
        reviewVm.confirmAndCompare(onSaved = { saved = true }, onDuplicate = { duplicated = true })
        assertTrue(saved)
        assertFalse(duplicated)
        assertEquals(1, medDao.getAllOnce().size)
        assertEquals("05600000000011", medDao.getAllOnce().single().barcodeGtin)
        assertTrue(medDao.getAllOnce().single().source.contains("Lido por DataMatrix"))
        assertEquals(1, sync.scheduled.size)

        // Nova leitura do mesmo princípio ativo (Paracetamol) com caixa já existente dispara duplicação
        medRepo.save(
            Medication(
                id = "m-para",
                name = "Ben-u-ron 500 mg",
                activeIngredient = "Paracetamol",
                strength = "500 mg",
                dose = "Se dor",
                asNeeded = true,
            )
        )
        val cameraVm2 = ScanCameraViewModel(catalog, scanStore)
        cameraVm2.initMode(ScanMode.BOX)
        var openedReview2 = false
        cameraVm2.onOcrTextRecognized("Paracetamol Generis 500 mg\n1 comprimido se dor") { openedReview2 = true }
        assertTrue(openedReview2)

        val reviewVm2 = ScanReviewViewModel(scanStore, medRepo, dupStore)
        reviewVm2.toggleHumanConfirmation()
        var saved2 = false
        var duplicated2 = false
        reviewVm2.confirmAndCompare(onSaved = { saved2 = true }, onDuplicate = { duplicated2 = true })
        assertFalse(saved2)
        assertTrue(duplicated2)
        assertNotNull(dupStore.conflict.value)
        assertEquals("Paracetamol", dupStore.conflict.value?.existing?.activeIngredient)
    }

    @Test
    fun resetCaptureDesbloqueiaCamaraAoVoltarDaRevisaoParaCodigoEOcr() = runTest {
        val scanStore = PendingScanDraftStore()
        val cameraVm = ScanCameraViewModel(catalog, scanStore)
        cameraVm.initMode(ScanMode.CODE)

        val parsed = BarcodeParser.parse("(01)05600000000011(17)271231(10)B01", isDataMatrix = true)!!
        var reviewCalls = 0
        cameraVm.onBarcodeDetected(parsed) { reviewCalls += 1 }
        assertEquals(1, reviewCalls)

        // Sem resetCapture, uma segunda leitura imediata é ignorada para evitar abrir duas revisões.
        cameraVm.onBarcodeDetected(parsed) { reviewCalls += 1 }
        assertEquals(1, reviewCalls)

        // Ao voltar da revisão («Tentar novamente» ou Voltar), ON_RESUME chama resetCapture().
        cameraVm.resetCapture()
        cameraVm.onBarcodeDetected(parsed) { reviewCalls += 1 }
        assertEquals(2, reviewCalls)
        assertFalse(cameraVm.uiState.value.isProcessing)

        // Também nos modos Caixa/Receita: resetCapture limpa isProcessing e permite nova captura OCR.
        cameraVm.setMode(ScanMode.BOX)
        cameraVm.setProcessing(true)
        cameraVm.onOcrTextRecognized("Losartan 50 mg\n1 comprimido de manhã") { reviewCalls += 1 }
        assertEquals(3, reviewCalls)
        assertFalse(cameraVm.uiState.value.isProcessing)

        cameraVm.resetCapture()
        cameraVm.setProcessing(true)
        cameraVm.onOcrTextRecognized("Metformina 850 mg\n1 comprimido com o jantar") { reviewCalls += 1 }
        assertEquals(4, reviewCalls)
        assertFalse(cameraVm.uiState.value.isProcessing)
        assertEquals("Metformina", scanStore.draft.value?.activeIngredient)
    }
}
