package ipca.healthcode.ulscare.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.repositories.DemoDataRepository
import ipca.healthcode.ulscare.repositories.LoginRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsViewState(
    val settings : UserSettings = UserSettings(),
    val accountEmail : String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository : SettingsRepository,
    private val loginRepository : LoginRepository,
    private val demoDataRepository : DemoDataRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsViewState(accountEmail = loginRepository.currentEmail))
    val uiState : StateFlow<SettingsViewState> = _uiState

    init {
        settingsRepository.settings.onEach { settings ->
            _uiState.value = _uiState.value.copy(settings = settings)
        }.launchIn(viewModelScope)
    }

    fun setProfile(profile : Profile) = viewModelScope.launch {
        settingsRepository.setProfile(profile)
        demoDataRepository.ensureAdultSeedIfNeeded(profile)
    }
    fun setName(name : String) = viewModelScope.launch { settingsRepository.setName(name) }
    fun setThemeMode(mode : ThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setLargeText(value : Boolean) = viewModelScope.launch { settingsRepository.setLargeText(value) }
    fun setReadAloud(value : Boolean) = viewModelScope.launch { settingsRepository.setReadAloud(value) }
    fun setReduceTransparency(value : Boolean) = viewModelScope.launch { settingsRepository.setReduceTransparency(value) }
    fun disableLock() = viewModelScope.launch { settingsRepository.disableLock() }
    fun resetDemoData() = viewModelScope.launch {
        demoDataRepository.resetDemo()
    }

    fun clearAllData() = viewModelScope.launch {
        demoDataRepository.clearAllData()
    }

    // Sair da conta não apaga nada do telemóvel: o MVP local continua a funcionar.
    fun logout() {
        loginRepository.logout()
        _uiState.value = _uiState.value.copy(accountEmail = null)
    }
}
