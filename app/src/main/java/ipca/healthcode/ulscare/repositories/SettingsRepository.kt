package ipca.healthcode.ulscare.repositories

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.models.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

// Preferências do MVP local, guardadas só no telemóvel com o DataStore
// (developer.android.com/topic/libraries/architecture/datastore).
@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore : DataStore<Preferences>
) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PROFILE = stringPreferencesKey("profile")
        val NAME = stringPreferencesKey("name")
        val THEME = stringPreferencesKey("theme")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val READ_ALOUD = booleanPreferencesKey("read_aloud")
        val REDUCE_TRANSPARENCY = booleanPreferencesKey("reduce_transparency")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_FAILURES = intPreferencesKey("pin_failures")
        val PIN_WAIT_UNTIL = longPreferencesKey("pin_wait_until")
        val DEMO_SEEDED = booleanPreferencesKey("demo_seeded")
        val SNOOZED_DOSES = stringPreferencesKey("snoozed_doses")
        val STOCK_NOT_DEDUCTED_DOSES = stringPreferencesKey("stock_not_deducted_doses")
        val CLINICAL_ALLERGIES = stringPreferencesKey("clinical_allergies")
        val CLINICAL_SUPPLEMENTS = stringPreferencesKey("clinical_supplements")
    }

    val settings : Flow<UserSettings> = dataStore.data.map { prefs ->
        val default = UserSettings()
        UserSettings(
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: default.onboardingDone,
            profile = Profile.fromName(prefs[Keys.PROFILE]) ?: default.profile,
            name = prefs[Keys.NAME] ?: default.name,
            themeMode = ThemeMode.entries.find { it.name == prefs[Keys.THEME] } ?: default.themeMode,
            largeText = prefs[Keys.LARGE_TEXT] ?: default.largeText,
            readAloud = prefs[Keys.READ_ALOUD] ?: default.readAloud,
            reduceTransparency = prefs[Keys.REDUCE_TRANSPARENCY] ?: default.reduceTransparency,
            appLock = (prefs[Keys.APP_LOCK] ?: default.appLock) && prefs[Keys.PIN_HASH] != null,
        )
    }

    suspend fun finishOnboarding(profile : Profile, name : String) {
        dataStore.edit { prefs ->
            prefs[Keys.PROFILE] = profile.name
            prefs[Keys.NAME] = cleanName(name)
            prefs[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setProfile(profile : Profile) {
        dataStore.edit { it[Keys.PROFILE] = profile.name }
    }

    suspend fun setName(name : String) {
        dataStore.edit { it[Keys.NAME] = cleanName(name) }
    }

    suspend fun setThemeMode(mode : ThemeMode) {
        dataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setLargeText(value : Boolean) {
        dataStore.edit { it[Keys.LARGE_TEXT] = value }
    }

    suspend fun setReadAloud(value : Boolean) {
        dataStore.edit { it[Keys.READ_ALOUD] = value }
    }

    suspend fun setReduceTransparency(value : Boolean) {
        dataStore.edit { it[Keys.REDUCE_TRANSPARENCY] = value }
    }

    // Liga o bloqueio com um PIN novo (ou muda o PIN). Guarda só o hash.
    suspend fun setPin(pin : String) {
        require(PinHash.isValid(pin))
        val hash = withContext(Dispatchers.Default) { PinHash.create(pin) }
        dataStore.edit { prefs ->
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.APP_LOCK] = true
        }
    }

    suspend fun checkPin(pin : String) : Boolean {
        val stored = dataStore.data.first()[Keys.PIN_HASH]
        return withContext(Dispatchers.Default) { PinHash.matches(pin, stored) }
    }

    // Enganos no PIN ficam guardados: fechar a app não dá mais tentativas.
    // Devolve até quando é preciso esperar (0 se ainda pode tentar).
    suspend fun recordPinFailure(now : Long) : Long {
        var waitUntil = 0L
        dataStore.edit { prefs ->
            val failures = (prefs[Keys.PIN_FAILURES] ?: 0) + 1
            if (failures >= PIN_MAX_FAILURES) {
                waitUntil = now + PIN_WAIT_MS
                prefs[Keys.PIN_WAIT_UNTIL] = waitUntil
                prefs[Keys.PIN_FAILURES] = 0
            } else {
                prefs[Keys.PIN_FAILURES] = failures
            }
        }
        return waitUntil
    }

    suspend fun pinWaitUntil() : Long {
        return dataStore.data.first()[Keys.PIN_WAIT_UNTIL] ?: 0L
    }

    suspend fun clearPinFailures() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.PIN_FAILURES)
            prefs.remove(Keys.PIN_WAIT_UNTIL)
        }
    }

    // Desligar o bloqueio apaga também o PIN.
    suspend fun disableLock() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.PIN_HASH)
            prefs.remove(Keys.PIN_FAILURES)
            prefs.remove(Keys.PIN_WAIT_UNTIL)
            prefs[Keys.APP_LOCK] = false
        }
    }

    val snoozedDoses : Flow<Map<String, Long>> = dataStore.data.map { prefs ->
        decodeSnoozes(prefs[Keys.SNOOZED_DOSES])
    }

    val allergiesNote : Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.CLINICAL_ALLERGIES] ?: ""
    }

    val supplementsNote : Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.CLINICAL_SUPPLEMENTS] ?: ""
    }

    suspend fun setAllergiesNote(text : String) {
        dataStore.edit { it[Keys.CLINICAL_ALLERGIES] = text.trim() }
    }

    suspend fun setSupplementsNote(text : String) {
        dataStore.edit { it[Keys.CLINICAL_SUPPLEMENTS] = text.trim() }
    }

    suspend fun isDemoSeeded() : Boolean =
        dataStore.data.first()[Keys.DEMO_SEEDED] ?: false

    suspend fun setDemoSeeded(seeded : Boolean) {
        dataStore.edit { it[Keys.DEMO_SEEDED] = seeded }
    }

    suspend fun setSnoozed(doseKey : String, untilMillis : Long?) {
        dataStore.edit { prefs ->
            val current = decodeSnoozes(prefs[Keys.SNOOZED_DOSES]).toMutableMap()
            if (untilMillis == null) current.remove(doseKey) else current[doseKey] = untilMillis
            prefs[Keys.SNOOZED_DOSES] = encodeSnoozes(current)
        }
    }

    suspend fun clearSnoozes() {
        dataStore.edit { it.remove(Keys.SNOOZED_DOSES) }
    }

    // Regista tomas marcadas quando o stock já estava a 0, evitando criar unidades fantasma ao desfazer.
    suspend fun isStockNotDeducted(doseKey : String) : Boolean =
        doseKey in decodeKeySet(dataStore.data.first()[Keys.STOCK_NOT_DEDUCTED_DOSES])

    suspend fun setStockNotDeducted(doseKey : String, notDeducted : Boolean) {
        dataStore.edit { prefs ->
            val current = decodeKeySet(prefs[Keys.STOCK_NOT_DEDUCTED_DOSES]).toMutableSet()
            val changed = if (notDeducted) current.add(doseKey) else current.remove(doseKey)
            if (changed) {
                if (current.isEmpty()) prefs.remove(Keys.STOCK_NOT_DEDUCTED_DOSES)
                else prefs[Keys.STOCK_NOT_DEDUCTED_DOSES] = current.joinToString(";")
            }
        }
    }

    suspend fun clearStockNotDeducted() {
        dataStore.edit { it.remove(Keys.STOCK_NOT_DEDUCTED_DOSES) }
    }

    private fun decodeKeySet(raw : String?) : Set<String> =
        if (raw.isNullOrBlank()) emptySet() else raw.split(";").filter { it.isNotBlank() }.toSet()

    private fun decodeSnoozes(raw : String?) : Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val sep = entry.lastIndexOf('=')
            if (sep <= 0) null
            else {
                val until = entry.substring(sep + 1).toLongOrNull() ?: return@mapNotNull null
                entry.substring(0, sep) to until
            }
        }.toMap()
    }

    private fun encodeSnoozes(map : Map<String, Long>) : String =
        map.entries.joinToString(";") { "${it.key}=${it.value}" }

    companion object {
        const val NAME_MAX = 20
        // 5 PIN errados obrigam a esperar 30 segundos
        const val PIN_MAX_FAILURES = 5
        const val PIN_WAIT_MS = 30_000L

        // Só um nome curto ou alcunha: sem espaços a mais e no máximo 20 letras.
        fun cleanName(name : String) : String {
            return name.trim().replace(Regex("\\s+"), " ").take(NAME_MAX)
        }
    }
}
