package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.repositories.AuthMessages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Mensagens do login: português simples e sem revelar se o email existe.
class AuthMessagesTest {

    @Test
    fun emailValido() {
        assertTrue(AuthMessages.isValidEmail("ana@exemplo.pt"))
        assertTrue(AuthMessages.isValidEmail("  ana.silva+uls@exemplo.com  "))
        assertFalse(AuthMessages.isValidEmail("ana@exemplo"))
        assertFalse(AuthMessages.isValidEmail("ana exemplo.pt"))
        assertFalse(AuthMessages.isValidEmail(""))
    }

    @Test
    fun entrarPedeEmailEPalavraPasse() {
        assertEquals(AuthMessages.EMPTY_EMAIL, AuthMessages.validateLogin("", "123456"))
        assertEquals(AuthMessages.INVALID_EMAIL, AuthMessages.validateLogin("ana@", "123456"))
        assertEquals(AuthMessages.EMPTY_PASSWORD, AuthMessages.validateLogin("ana@exemplo.pt", ""))
        assertNull(AuthMessages.validateLogin("ana@exemplo.pt", "x"))
    }

    @Test
    fun criarContaPedeNomePalavraPasseEAutorizacoes() {
        assertEquals(AuthMessages.EMPTY_NAME, AuthMessages.validateRegister(" ", "ana@exemplo.pt", "123456", true))
        assertEquals(AuthMessages.WEAK_PASSWORD, AuthMessages.validateRegister("Ana", "ana@exemplo.pt", "123", true))
        assertEquals(AuthMessages.NEED_CONSENT, AuthMessages.validateRegister("Ana", "ana@exemplo.pt", "123456", false))
        assertNull(AuthMessages.validateRegister("Ana", "ana@exemplo.pt", "123456", true))
    }

    @Test
    fun erroDeEntrarNaoDizSeOEmailExiste() {
        // conta inexistente e palavra-passe errada dão exatamente a mesma mensagem
        assertEquals(AuthMessages.WRONG_LOGIN, AuthMessages.fromException(
            com.google.firebase.auth.FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "no user")))
        assertEquals(AuthMessages.WRONG_LOGIN, AuthMessages.fromException(
            com.google.firebase.auth.FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "bad")))
    }

    @Test
    fun erroDesconhecidoEmPortugues() {
        assertEquals(AuthMessages.GENERIC, AuthMessages.fromException(IllegalStateException("boom")))
    }
}
