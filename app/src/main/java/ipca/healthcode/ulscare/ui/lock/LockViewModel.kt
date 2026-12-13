package ipca.healthcode.ulscare.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.repositories.PinHash
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class LockViewState(
    val usePin : Boolean = false,
    val pin : String = "",
    val error : String? = null,
    val waiting : Boolean = false,
    val unlocked : Boolean = false,
)

@HiltViewModel
class LockViewModel @Inject constructor(
    private val settingsRepository : SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LockViewState())
    val uiState : StateFlow<LockViewState> = _uiState

    init {
        // se a app foi fechada durante a espera, a espera continua
        viewModelScope.launch {
            val waitUntil = settingsRepository.pinWaitUntil()
            if (waitUntil > System.currentTimeMillis()) waitUntil(waitUntil)
        }
    }

    fun showPin() {
        _uiState.value = _uiState.value.copy(usePin = true)
    }

    fun showFingerprint() {
        _uiState.value = _uiState.value.copy(usePin = false, pin = "", error = null)
    }

    fun onDigit(digit : Char) {
        val state = _uiState.value
        if (state.waiting || state.pin.length >= PinHash.LENGTH) return
        val pin = state.pin + digit
        _uiState.value = state.copy(pin = pin, error = null)
        if (pin.length == PinHash.LENGTH) check(pin)
    }

    fun onDelete() {
        val state = _uiState.value
        _uiState.value = state.copy(pin = state.pin.dropLast(1), error = null)
    }

    fun unlock() {
        _uiState.value = _uiState.value.copy(unlocked = true)
        viewModelScope.launch { settingsRepository.clearPinFailures() }
    }

    // Este ViewModel vive tanto como a atividade: limpa-se depois de desbloquear,
    // para o próximo bloqueio (ao voltar à app) começar do zero.
    fun reset() {
        _uiState.value = LockViewState()
    }

    private fun check(pin : String) {
        viewModelScope.launch {
            val valid = withContext(Dispatchers.Default) { settingsRepository.checkPin(pin) }
            if (valid) {
                unlock()
                return@launch
            }
            val waitUntil = settingsRepository.recordPinFailure(System.currentTimeMillis())
            if (waitUntil > 0) waitUntil(waitUntil)
            else _uiState.value = _uiState.value.copy(pin = "", error = WRONG_PIN)
        }
    }

    private suspend fun waitUntil(time : Long) {
        _uiState.value = _uiState.value.copy(usePin = true, pin = "", error = TOO_MANY, waiting = true)
        delay(time - System.currentTimeMillis())
        _uiState.value = _uiState.value.copy(error = null, waiting = false)
    }

    companion object {
        const val WRONG_PIN = "PIN errado. Tente outra vez."
        const val TOO_MANY = "Muitas tentativas. Espere 30 segundos."
    }
}
