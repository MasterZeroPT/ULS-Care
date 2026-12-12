package ipca.healthcode.ulscare.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.repositories.AuthMessages
import ipca.healthcode.ulscare.repositories.LoginRepository
import ipca.healthcode.ulscare.repositories.ResultWrapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class RecoverViewState(
    val email : String = "",
    val isLoading : Boolean = false,
    val sent : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class RecoverViewModel @Inject constructor(
    private val loginRepository : LoginRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecoverViewState())
    val uiState : StateFlow<RecoverViewState> = _uiState

    fun updateEmail(email : String) {
        _uiState.value = _uiState.value.copy(email = email, error = null, sent = false)
    }

    fun send() {
        val email = _uiState.value.email.trim()
        val invalid = when {
            email.isBlank() -> AuthMessages.EMPTY_EMAIL
            !AuthMessages.isValidEmail(email) -> AuthMessages.INVALID_EMAIL
            else -> null
        }
        if (invalid != null) {
            _uiState.value = _uiState.value.copy(error = invalid)
            return
        }
        loginRepository.sendPasswordReset(email).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                is ResultWrapper.Success -> _uiState.value = _uiState.value.copy(isLoading = false, sent = true)
                is ResultWrapper.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
            }
        }.launchIn(viewModelScope)
    }
}
