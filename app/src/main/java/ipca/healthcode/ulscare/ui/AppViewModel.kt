package ipca.healthcode.ulscare.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.reminders.ReminderSync
import ipca.healthcode.ulscare.repositories.DemoDataRepository
import ipca.healthcode.ulscare.repositories.MedicationRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Estado de toda a app: perfil, tema e letra. É null até o DataStore ser lido,
// para a app não abrir no ecrã errado.
@HiltViewModel
class AppViewModel @Inject constructor(
    private val settingsRepository : SettingsRepository,
    private val demoDataRepository : DemoDataRepository,
    private val medicationRepository : MedicationRepository,
    private val reminderSync : ReminderSync,
) : ViewModel() {

    val settings : StateFlow<UserSettings?> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Bloqueio: ao abrir a app e ao voltar depois de 5 minutos fora dela.
    // Entre esses momentos a sessão fica aberta (não pede o PIN a cada toque).
    private val _locked = MutableStateFlow<Boolean?>(null)
    val locked : StateFlow<Boolean?> = _locked
    private var leftAt : Long? = null

    init {
        viewModelScope.launch {
            _locked.value = settingsRepository.settings.first().appLock
            reminderSync.scheduleAll(medicationRepository.getActiveOnce())
        }
        settingsRepository.settings.onEach { current ->
            if (current.onboardingDone) {
                demoDataRepository.ensureAdultSeedIfNeeded(current.profile)
            }
        }.launchIn(viewModelScope)
    }

    // «A+ Letra maior» do início do Sénior
    fun setLargeText(value : Boolean) {
        viewModelScope.launch { settingsRepository.setLargeText(value) }
    }

    fun unlock() {
        _locked.value = false
    }

    fun onLeaveApp() {
        leftAt = SystemClock.elapsedRealtime()
    }

    fun onReturnToApp() {
        val left = leftAt ?: return
        leftAt = null
        if (settings.value?.appLock == true && SystemClock.elapsedRealtime() - left > RELOCK_AFTER_MS) {
            _locked.value = true
        }
    }

    companion object {
        const val RELOCK_AFTER_MS = 5 * 60 * 1000L
    }
}
