package ipca.healthcode.ulscare.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.repositories.PinHash
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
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
    private var failures = 0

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
    }

    // Este ViewModel vive tanto como a atividade: limpa-se depois de desbloquear,
    // para o próximo bloqueio (ao voltar à app) começar do zero.
    fun reset() {
        _uiState.value = LockViewState()
    }

    private fun check(pin : String) {
        viewModelScope.launch {
            if (settingsRepository.checkPin(pin)) {
                failures = 0
                unlock()
                return@launch
            }
            failures++
            if (failures < MAX_FAILURES) {
                _uiState.value = _uiState.value.copy(pin = "", error = WRONG_PIN)
                return@launch
            }
            // depois de 5 enganos, espera 30 segundos antes de deixar tentar outra vez
            _uiState.value = _uiState.value.copy(pin = "", error = TOO_MANY, waiting = true)
            delay(WAIT_MS)
            failures = 0
            _uiState.value = _uiState.value.copy(error = null, waiting = false)
        }
    }

    companion object {
        const val MAX_FAILURES = 5
        const val WAIT_MS = 30_000L
        const val WRONG_PIN = "PIN errado. Tente outra vez."
        const val TOO_MANY = "Muitas tentativas. Espere 30 segundos."
    }
}
