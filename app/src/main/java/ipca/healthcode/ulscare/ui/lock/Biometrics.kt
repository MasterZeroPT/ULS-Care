package ipca.healthcode.ulscare.ui.lock

import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

// Impressão digital com a BiometricPrompt do Android
// (developer.android.com/identity/sign-in/biometric-auth). A impressão digital nunca chega à app:
// o Android só diz se a pessoa foi reconhecida.
object Biometrics {

    fun canUseFingerprint(context : Context) : Boolean {
        return BiometricManager.from(context).canAuthenticate(BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    }

    // O telemóvel tem bloqueio de ecrã (PIN, padrão ou palavra-passe)?
    fun hasDeviceLock(context : Context) : Boolean {
        return context.getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true
    }

    // Pede a impressão digital. «Usar PIN» (ou impressão digital bloqueada) mostra o teclado;
    // fechar o pedido com «voltar» deixa a pessoa no ecrã da impressão digital.
    fun askFingerprint(activity : FragmentActivity, onSuccess : () -> Unit, onUsePin : () -> Unit) {
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Desbloquear ULS-Care")
            .setSubtitle("Toque no sensor de impressão digital")
            .setAllowedAuthenticators(BIOMETRIC_WEAK)
            .setNegativeButtonText("Usar PIN")
            .build()
        prompt(activity, onSuccess, onError = { code ->
            if (code != BiometricPrompt.ERROR_USER_CANCELED && code != BiometricPrompt.ERROR_CANCELED) onUsePin()
        }).authenticate(info)
    }

    // «Esqueci-me do PIN»: desbloqueia com o bloqueio do próprio telemóvel.
    fun askDeviceLock(activity : FragmentActivity, onSuccess : () -> Unit) {
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Desbloquear ULS-Care")
            .setSubtitle("Use o desbloqueio do telemóvel")
            .setAllowedAuthenticators(BIOMETRIC_WEAK or DEVICE_CREDENTIAL)
            .build()
        prompt(activity, onSuccess, onError = {}).authenticate(info)
    }

    private fun prompt(activity : FragmentActivity, onSuccess : () -> Unit, onError : (Int) -> Unit) : BiometricPrompt {
        return BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result : BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode : Int, errString : CharSequence) {
                    onError(errorCode)
                }
            }
        )
    }
}

// A atividade por trás de um Context do Compose (a BiometricPrompt precisa dela).
fun Context.findActivity() : FragmentActivity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is FragmentActivity) return context
        context = context.baseContext
    }
    return null
}
