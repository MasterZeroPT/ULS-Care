package ipca.healthcode.ulscare.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.TAG
import ipca.healthcode.ulscare.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LoginViewState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isRegister : Boolean = false,
    val isLoading : Boolean = false,
    val error : String? = null
)

class LoginViewModel : ViewModel(){

    private val _uiState = MutableStateFlow(LoginViewState())
    val uiState : StateFlow<LoginViewState> = _uiState

    fun updateName(name : String){
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun updateEmail(email : String){
        _uiState.value = _uiState.value.copy(email = email)
    }

    fun updatePassword(password : String){
        _uiState.value = _uiState.value.copy(password = password)
    }

    fun toggleRegister(){
        _uiState.value = _uiState.value.copy(
            isRegister = !_uiState.value.isRegister,
            error = null
        )
    }

    private fun isValid() : Boolean {
        val state = _uiState.value
        val error = when {
            state.isRegister && state.name.isBlank() -> "Escreva o seu nome"
            state.email.isBlank() -> "Escreva o seu email"
            state.password.length < 6 -> "A palavra-passe precisa de 6 ou mais caracteres"
            else -> null
        }
        _uiState.value = state.copy(error = error)
        return error == null
    }

    fun submit(onSuccess : () -> Unit){
        if (!isValid()) return
        _uiState.value = _uiState.value.copy(isLoading = true)
        if (_uiState.value.isRegister) register(onSuccess) else login(onSuccess)
    }

    private fun login(onSuccess : () -> Unit){
        Firebase.auth.signInWithEmailAndPassword(
            uiState.value.email.trim(),
            uiState.value.password.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "signInWithEmail:success")
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                } else {
                    Log.w(TAG, "signInWithEmail:failure", task.exception)
                    _uiState.value = _uiState.value.copy(
                        error = "Email ou palavra-passe errados.",
                        isLoading = false
                    )
                }
            }
    }

    private fun register(onSuccess : () -> Unit){
        val auth = Firebase.auth
        auth.createUserWithEmailAndPassword(
            uiState.value.email.trim(),
            uiState.value.password.trim())
            .addOnCompleteListener { task ->
                val user = auth.currentUser
                if (!task.isSuccessful || user == null) {
                    Log.w(TAG, "createUser:failure", task.exception)
                    _uiState.value = _uiState.value.copy(
                        error = task.exception?.localizedMessage ?: "Não foi possível criar a conta.",
                        isLoading = false
                    )
                    return@addOnCompleteListener
                }
                val name = uiState.value.name.trim()
                val userDoc = User(
                    name = name,
                    email = user.email
                )
                Firebase.firestore.collection("users")
                    .document(user.uid)
                    .set(userDoc)
                    .addOnSuccessListener { Log.d(TAG, "Utilizador gravado") }
                    .addOnFailureListener { e -> Log.w(TAG, "Erro a gravar o utilizador", e) }

                // só avança quando o nome já ficou gravado no perfil
                user.updateProfile(userProfileChangeRequest { displayName = name })
                    .addOnCompleteListener {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        onSuccess()
                    }
            }
    }
}
