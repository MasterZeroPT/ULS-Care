package ipca.healthcode.ulscare

import android.content.Intent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ipca.healthcode.ulscare.reminders.ReminderReceiver
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Testa ações rápidas da notificação via BroadcastReceiver Hilt contra Room real.
@RunWith(AndroidJUnit4::class)
class ReminderReceiverTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text : String) {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun broadcastJaTomeiRegistaTomaNaBdEAtualizaHoje() {
        waitForText("Quem vai usar a app?")
        compose.onNodeWithText("Adulto").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Como quer ser chamado(a)? (opcional)")
            .performScrollTo()
            .performTextInput("Ricardo")
        Espresso.closeSoftKeyboard()
        compose.waitForIdle()
        compose.onNodeWithText("Continuar sem conta (só neste telemóvel)").performScrollTo().performClick()
        waitForText("Ricardo!")
        waitForText("1/3")

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val takeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_TAKE_DOSE
            putExtra(ReminderReceiver.EXTRA_MEDICATION_ID, "m1")
            putExtra(ReminderReceiver.EXTRA_MEDICATION_NAME, "Metformina")
            putExtra(ReminderReceiver.EXTRA_DOSE, "1 comprimido")
            putExtra(ReminderReceiver.EXTRA_TIME, "20:00")
        }
        context.sendBroadcast(takeIntent)

        // Room emite a nova toma e o anel passa de 1/3 para 2/3 no Hoje.
        waitForText("2/3")
    }
}
