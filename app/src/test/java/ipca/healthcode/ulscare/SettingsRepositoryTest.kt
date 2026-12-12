package ipca.healthcode.ulscare

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

// As preferências ficam só no telemóvel (DataStore). Aqui usa-se um ficheiro temporário.
class SettingsRepositoryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var scope : CoroutineScope
    private lateinit var repository : SettingsRepository

    @Before
    fun setUp() {
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val store = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(tmp.root, "test.preferences_pb") }
        )
        repository = SettingsRepository(store)
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun primeiroArranqueSemConta() = runBlocking {
        val settings = repository.settings.first()
        assertFalse(settings.onboardingDone)
        assertEquals("", settings.name)
        assertEquals(ThemeMode.SISTEMA, settings.themeMode)
        assertFalse(settings.reduceTransparency)
    }

    @Test
    fun guardaPerfilENomeCurto() = runBlocking {
        repository.finishOnboarding(Profile.SENIOR, "  D.   Maria  ")
        val settings = repository.settings.first()
        assertTrue(settings.onboardingDone)
        assertEquals(Profile.SENIOR, settings.profile)
        assertEquals("D. Maria", settings.name)
    }

    @Test
    fun nomeNuncaPassaDe20Letras() {
        assertEquals(20, SettingsRepository.cleanName("Maria da Conceição Silva Santos").length)
    }

    @Test
    fun reduzirTransparenciasETema() = runBlocking {
        repository.setReduceTransparency(true)
        repository.setThemeMode(ThemeMode.ESCURO)
        repository.setLargeText(true)
        val settings = repository.settings.first()
        assertTrue(settings.reduceTransparency)
        assertEquals(ThemeMode.ESCURO, settings.themeMode)
        assertTrue(settings.largeText)
    }

    @Test
    fun bloqueioComPinVemDesligadoELigaSoComPin() = runBlocking {
        assertFalse(repository.settings.first().appLock)
        repository.setPin("2580")
        assertTrue(repository.settings.first().appLock)
        assertTrue(repository.checkPin("2580"))
        assertFalse(repository.checkPin("0852"))
        repository.disableLock()
        assertFalse(repository.settings.first().appLock)
        assertFalse(repository.checkPin("2580"))
    }
}
