package ipca.healthcode.ulscare.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

// Estado de toda a app: perfil, tema e letra. É null até o DataStore ser lido,
// para a app não abrir no ecrã errado.
@HiltViewModel
class AppViewModel @Inject constructor(
    settingsRepository : SettingsRepository
) : ViewModel() {

    val settings : StateFlow<UserSettings?> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
