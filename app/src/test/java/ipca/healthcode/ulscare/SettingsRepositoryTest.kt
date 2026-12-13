package ipca.healthcode.ulscare

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// As preferências ficam só no telemóvel (DataStore). Nos testes JVM usa-se um store em memória
// para testar as transformações sem bloqueios de renomeação NTFS no Windows.
class SettingsRepositoryTest {

    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val mutex = Mutex()
        private val state = MutableStateFlow(emptyPreferences())
        override val data : Flow<Preferences> = state

        override suspend fun updateData(transform : suspend (t : Preferences) -> Preferences) : Preferences {
            return mutex.withLock {
                val updated = transform(state.value)
                state.value = updated
                updated
            }
        }
    }

    private lateinit var repository : SettingsRepository

    @Before
    fun setUp() {
        repository = SettingsRepository(InMemoryPreferencesDataStore())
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

    @Test
    fun cincoPinErradosObrigamAEsperarMesmoDepoisDeFecharAApp() = runBlocking {
        val now = 1_000_000L
        repeat(SettingsRepository.PIN_MAX_FAILURES - 1) {
            assertEquals(0L, repository.recordPinFailure(now))
        }
        val waitUntil = repository.recordPinFailure(now)
        assertEquals(now + SettingsRepository.PIN_WAIT_MS, waitUntil)
        // a espera fica guardada no DataStore, não só na memória do ecrã
        assertEquals(waitUntil, repository.pinWaitUntil())
        repository.clearPinFailures()
        assertEquals(0L, repository.pinWaitUntil())
    }
}
