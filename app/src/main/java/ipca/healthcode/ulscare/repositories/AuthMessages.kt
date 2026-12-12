package ipca.healthcode.ulscare.repositories

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Mensagens em português simples, sem termos técnicos em inglês.
// O login nunca revela se um email existe na base de dados.
object AuthMessages {

    const val WRONG_LOGIN = "Verifique o email e a palavra-passe e tente novamente."
    const val NO_NETWORK = "Sem ligação à Internet. Verifique a rede e tente outra vez."
    const val TOO_MANY = "Muitas tentativas seguidas. Espere uns minutos e tente outra vez."
    const val WEAK_PASSWORD = "A palavra-passe precisa de pelo menos 6 caracteres."
    const val CANNOT_REGISTER = "Não foi possível criar a conta com este email. Se já tem conta, entre ou recupere a palavra-passe."
    const val GENERIC = "Algo correu mal. Tente outra vez daqui a pouco."
    const val RESET_SENT = "Se existir uma conta com este email, enviámos as instruções para criar uma palavra-passe nova."

    const val EMPTY_EMAIL = "Escreva o seu email."
    const val INVALID_EMAIL = "O email não parece estar bem escrito."
    const val EMPTY_PASSWORD = "Escreva a palavra-passe."
    const val EMPTY_NAME = "Escreva como quer ser chamado(a)."
    const val NEED_CONSENT = "Para criar conta, confirme as duas autorizações."

    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun isValidEmail(email : String) : Boolean = emailRegex.matches(email.trim())

    // Validação do formulário de entrar. Devolve a mensagem de erro ou null.
    fun validateLogin(email : String, password : String) : String? {
        if (email.isBlank()) return EMPTY_EMAIL
        if (!isValidEmail(email)) return INVALID_EMAIL
        if (password.isEmpty()) return EMPTY_PASSWORD
        return null
    }

    fun validateRegister(name : String, email : String, password : String, consents : Boolean) : String? {
        if (name.isBlank()) return EMPTY_NAME
        validateLogin(email, password)?.let { return it }
        if (password.length < 6) return WEAK_PASSWORD
        if (!consents) return NEED_CONSENT
        return null
    }

    fun fromException(e : Exception, isRegister : Boolean = false) : String {
        return when (e) {
            is FirebaseNetworkException -> NO_NETWORK
            is FirebaseTooManyRequestsException -> TOO_MANY
            is FirebaseAuthWeakPasswordException -> WEAK_PASSWORD
            is FirebaseAuthUserCollisionException -> CANNOT_REGISTER
            is FirebaseAuthInvalidCredentialsException,
            is FirebaseAuthInvalidUserException -> if (isRegister) INVALID_EMAIL else WRONG_LOGIN
            is FirebaseAuthException -> if (isRegister) CANNOT_REGISTER else WRONG_LOGIN
            else -> GENERIC
        }
    }
}
