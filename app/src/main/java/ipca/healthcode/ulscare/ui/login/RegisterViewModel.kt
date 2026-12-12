package ipca.healthcode.ulscare.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.AccountType
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.repositories.AuthMessages
import ipca.healthcode.ulscare.repositories.LoginRepository
import ipca.healthcode.ulscare.repositories.ResultWrapper
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

// Registo com o mínimo de dados (RGPD): nome curto, email, palavra-passe,
// tipo de perfil inicial e as duas autorizações.
data class RegisterViewState(
    val name : String = "",
    val email : String = "",
    val password : String = "",
    val accountType : AccountType = AccountType.UTENTE,
    val acceptPrivacy : Boolean = false,
    val acceptSharing : Boolean = false,
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val loginRepository : LoginRepository,
    private val settingsRepository : SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterViewState())
    val uiState : StateFlow<RegisterViewState> = _uiState

    init {
        // começa com o nome curto que a pessoa já escolheu no telemóvel
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            if (_uiState.value.name.isEmpty()) {
                _uiState.value = _uiState.value.copy(
                    name = settings.name,
                    accountType = if (settings.profile == Profile.CUIDADOR) AccountType.CUIDADOR else AccountType.UTENTE
                )
            }
        }
    }

    fun updateName(name : String) {
        _uiState.value = _uiState.value.copy(name = name.take(SettingsRepository.NAME_MAX), error = null)
    }

    fun updateEmail(email : String) {
        _uiState.value = _uiState.value.copy(email = email, error = null)
    }

    fun updatePassword(password : String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun updateAccountType(type : AccountType) {
        _uiState.value = _uiState.value.copy(accountType = type)
    }

    fun togglePrivacy() {
        _uiState.value = _uiState.value.copy(acceptPrivacy = !_uiState.value.acceptPrivacy, error = null)
    }

    fun toggleSharing() {
        _uiState.value = _uiState.value.copy(acceptSharing = !_uiState.value.acceptSharing, error = null)
    }

    fun register(onSuccess : (Profile) -> Unit) {
        val state = _uiState.value
        val name = SettingsRepository.cleanName(state.name)
        val email = state.email.trim()
        val invalid = AuthMessages.validateRegister(
            name, email, state.password, state.acceptPrivacy && state.acceptSharing
        )
        if (invalid != null) {
            _uiState.value = state.copy(error = invalid)
            return
        }

        loginRepository.register(name, email, state.password, state.accountType).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    viewModelScope.launch {
                        val profile = applyAccount(settingsRepository, result.data)
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        onSuccess(profile)
                    }
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message ?: AuthMessages.CANNOT_REGISTER
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
