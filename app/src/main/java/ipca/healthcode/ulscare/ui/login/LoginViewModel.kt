package ipca.healthcode.ulscare.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.AccountType
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.User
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

data class LoginViewState(
    val email : String = "",
    val password : String = "",
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository : LoginRepository,
    private val settingsRepository : SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginViewState())
    val uiState : StateFlow<LoginViewState> = _uiState

    fun updateEmail(email : String) {
        _uiState.value = _uiState.value.copy(email = email, error = null)
    }

    fun updatePassword(password : String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun login(onSuccess : (Profile) -> Unit) {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        val invalid = AuthMessages.validateLogin(email, password)
        if (invalid != null) {
            _uiState.value = _uiState.value.copy(error = invalid)
            return
        }

        loginRepository.login(email, password).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                is ResultWrapper.Success -> {
                    viewModelScope.launch {
                        val profile = applyAccount(settingsRepository, result.data)
                        _uiState.value = _uiState.value.copy(isLoading = false, error = null)
                        onSuccess(profile)
                    }
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message ?: AuthMessages.WRONG_LOGIN
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}

// Depois de entrar ou criar conta: o MVP local continua igual, só se acerta
// o perfil (cuidador) e o nome curto, se ainda não houver um.
suspend fun applyAccount(settingsRepository : SettingsRepository, user : User?) : Profile {
    val current = settingsRepository.settings.first()
    val profile = when {
        user?.accountType == AccountType.CUIDADOR.name -> Profile.CUIDADOR
        current.onboardingDone -> current.profile
        else -> Profile.ADULTO
    }
    val name = current.name.ifBlank { user?.name.orEmpty() }
    settingsRepository.finishOnboarding(profile, name)
    return profile
}
