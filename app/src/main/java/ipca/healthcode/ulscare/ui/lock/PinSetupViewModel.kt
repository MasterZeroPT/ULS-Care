package ipca.healthcode.ulscare.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.repositories.PinHash
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class PinSetupViewState(
    val first : String? = null,
    val pin : String = "",
    val error : String? = null,
    val done : Boolean = false,
) {
    val confirming : Boolean get() = first != null
}

// Criar (ou mudar) o PIN: escreve-se duas vezes para confirmar.
@HiltViewModel
class PinSetupViewModel @Inject constructor(
    private val settingsRepository : SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PinSetupViewState())
    val uiState : StateFlow<PinSetupViewState> = _uiState

    fun onDigit(digit : Char) {
        val state = _uiState.value
        if (state.pin.length >= PinHash.LENGTH) return
        val pin = state.pin + digit
        _uiState.value = state.copy(pin = pin, error = null)
        if (pin.length == PinHash.LENGTH) onComplete(pin)
    }

    fun onDelete() {
        val state = _uiState.value
        _uiState.value = state.copy(pin = state.pin.dropLast(1), error = null)
    }

    private fun onComplete(pin : String) {
        val state = _uiState.value
        when {
            !state.confirming && PinHash.isWeak(pin) ->
                _uiState.value = state.copy(pin = "", error = WEAK)
            !state.confirming ->
                _uiState.value = state.copy(first = pin, pin = "")
            pin != state.first ->
                _uiState.value = PinSetupViewState(error = MISMATCH)
            else -> viewModelScope.launch {
                withContext(Dispatchers.Default) { settingsRepository.setPin(pin) }
                _uiState.value = _uiState.value.copy(done = true)
            }
        }
    }

    companion object {
        const val WEAK = "Esse PIN é fácil de adivinhar. Escolha outro."
        const val MISMATCH = "Os dois PIN não são iguais. Comece outra vez."
    }
}
