package ipca.healthcode.ulscare

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Bloqueio local com PIN (proposta, secção 3.3). A app é aberta duas vezes:
// cria-se o PIN, fecha-se e, ao abrir de novo, a app pede o PIN.
// Funciona com e sem impressão digital registada no telemóvel: se o Android abrir o seu
// pedido de impressão digital, o teste carrega em «Usar PIN».
@RunWith(AndroidJUnit4::class)
class AppLockTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    // 10 s: num emulador acabado de arrancar o primeiro ecrã pode demorar
    private fun waitForText(text : String) {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun typePin(pin : String) {
        pin.forEach { digit ->
            compose.onNode(hasText(digit.toString()) and hasClickAction()).performClick()
        }
    }

    @Test
    fun criarPinEDesbloquearAoAbrirDeNovo() {
        var scenario = ActivityScenario.launch(MainActivity::class.java)

        waitForText("Quem vai usar a app?")
        compose.onNodeWithText("Adulto").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Como quer ser chamado(a)? (opcional)").performScrollTo().performTextInput("Ana")
        Espresso.closeSoftKeyboard()
        compose.waitForIdle()
        compose.onNodeWithText("Continuar sem conta (só neste telemóvel)").performScrollTo().performClick()
        waitForText("Ana!")

        // o bloqueio vem desligado
        compose.onNodeWithContentDescription("Definições e perfil").performClick()
        waitForText("Entrada rápida")
        compose.onNodeWithText("Entrada rápida").performScrollTo().assertIsOff().performClick()

        // PIN fácil é recusado; depois escreve-se duas vezes
        waitForText("Crie um PIN de 4 algarismos")
        typePin("1234")
        waitForText("fácil de adivinhar")
        typePin("2580")
        waitForText("Escreva o PIN outra vez")
        typePin("2580")
        waitForText("Mudar PIN")

        // abrir a app de novo pede o PIN
        scenario.close()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForText("Olá de novo, Ana")
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.wait(Until.findObject(By.text("Usar PIN")), 3000)?.click()
        waitForText("Escreva o seu PIN")
        compose.onNodeWithText("Esqueci-me do PIN").assertExists()

        typePin("1111")
        waitForText("PIN errado")
        typePin("2580")
        waitForText("Ana!")
        assertTrue(compose.onAllNodes(hasText("Escreva o seu PIN")).fetchSemanticsNodes().isEmpty())
        scenario.close()
    }
}
