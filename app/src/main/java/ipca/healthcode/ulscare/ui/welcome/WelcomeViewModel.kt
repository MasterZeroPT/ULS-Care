package ipca.healthcode.ulscare.ui.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.repositories.DemoDataRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WelcomeViewState(
    val profile : Profile? = null,
    val name : String = "",
    val error : String? = null,
)

// Primeiro arranque: só o perfil e, se quiser, um nome curto. Sem conta.
@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val settingsRepository : SettingsRepository,
    private val demoDataRepository : DemoDataRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeViewState())
    val uiState : StateFlow<WelcomeViewState> = _uiState

    fun selectProfile(profile : Profile) {
        _uiState.value = _uiState.value.copy(profile = profile, error = null)
    }

    fun updateName(name : String) {
        _uiState.value = _uiState.value.copy(name = name.take(SettingsRepository.NAME_MAX))
    }

    fun continueWithoutAccount(onSuccess : (Profile) -> Unit) {
        val profile = _uiState.value.profile
        if (profile == null) {
            _uiState.value = _uiState.value.copy(error = "Escolha quem vai usar a app.")
            return
        }
        viewModelScope.launch {
            settingsRepository.finishOnboarding(profile, _uiState.value.name)
            demoDataRepository.ensureAdultSeedIfNeeded(profile)
            onSuccess(profile)
        }
    }
}
