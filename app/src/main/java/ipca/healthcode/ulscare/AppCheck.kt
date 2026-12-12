package ipca.healthcode.ulscare

import android.content.Context
import android.content.pm.ApplicationInfo
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize

// O Firestore (Extensão D01) só aceita pedidos com um token do App Check (RNF08).
// Em debug (emulador) o token aparece no Logcat ("DebugAppCheckProvider") e tem de ser
// registado na consola: App Check > Apps > Gerir tokens de depuração.
fun installAppCheck(context : Context) {
    Firebase.initialize(context)
    val isDebug = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    Firebase.appCheck.installAppCheckProviderFactory(
        if (isDebug) DebugAppCheckProviderFactory.getInstance()
        else PlayIntegrityAppCheckProviderFactory.getInstance()
    )
}
