package ipca.healthcode.ulscare

import android.content.Intent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import ipca.healthcode.ulscare.ui.senior.SeniorHelpViewState
import ipca.healthcode.ulscare.ui.senior.buildDialIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Fluxos end-to-end da Fase 3 (perfil Sénior): uma toma de cada vez, A+, Caixas, Ajuda e lembrete estilo chamada.
@RunWith(AndroidJUnit4::class)
class SeniorFlowsTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text : String, substring : Boolean = true) {
        try {
            compose.waitUntil(10_000) {
                compose.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e : Throwable) {
            throw AssertionError("Timeout '$text'. Tree:\n${compose.onRoot().printToString()}", e)
        }
    }

    private fun enterSenior(name : String = "Maria") {
        waitForText("Quem vai usar a app?")
        compose.onNodeWithText("Sénior").performClick()
        compose.onNodeWithContentDescription("Como quer ser chamado(a)? (opcional)")
            .performTextInput(name)
        Espresso.closeSoftKeyboard()
        compose.waitForIdle()
        compose.onNodeWithText("Continuar sem conta (só neste telemóvel)").performClick()
        waitForText("$name!")
    }

    private fun clickDockTab(label : String) {
        compose.onNode(
            hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        ).performClick()
    }

    @Test
    fun seniorInicioMostraUmaTomaAtivaLetraMaiorEMarcaToma() {
        enterSenior()
        waitForText("Ouvir")
        waitForText("Letra maior")
        waitForText("Já tomei")

        // Regra de interface do perfil Sénior: sem separador «Consultas» no Início
        compose.onAllNodes(hasText("Consultas")).assertCountEquals(0)

        // Ativar «A+ Letra maior» não parte nem esconde os botões principais
        compose.onNodeWithText("Letra maior").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Já tomei").performScrollTo().assertIsDisplayed()

        // Marcar a toma atual avança ou conclui o dia
        compose.onNodeWithText("Já tomei").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Já tomei").performScrollTo().performClick()
        waitForText("Tudo tomado por agora")
        // Garante que «Desfazer registo» fica acima da Doca flutuante mesmo com A+ ativo
        compose.onNodeWithText("Alta e casa segura").performScrollTo()
        compose.onNodeWithText("Desfazer registo").performClick()
        waitForText("Já tomei")
    }

    @Test
    fun seniorCaixasEAjudaComChamadaDeLembreteSemMarcarAutomaticamente() {
        enterSenior()

        // Caixas em 1 coluna com detalhe acessível
        clickDockTab("Caixas")
        waitForText("As minhas caixas")
        waitForText("Açúcar no sangue")
        compose.onNodeWithText("Açúcar no sangue", substring = true).performScrollTo().performClick()
        waitForText("Suspender temporariamente")
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitForText("As minhas caixas")

        // Separador Ajuda: voz, SNS 24, 112 e teste de chamada de lembrete
        clickDockTab("Ajuda")
        waitForText("Gravar dúvida por voz")
        waitForText("Ligar Linha SNS 24")
        waitForText("Emergência · Ligar 112")

        // Lembrete estilo chamada: mostra aviso anti-burla e «Atender» abre o Início sem marcar TOMADA
        compose.onNodeWithText("Testar lembrete de chamada").performScrollTo().performClick()
        waitForText("Não é uma chamada telefónica, é a aplicação")
        compose.onNodeWithText("Atender").performScrollTo().performClick()
        waitForText("Já tomei")
    }

    @Test
    fun dialIntentsUsamSempreActionDialNuncaActionCall() {
        val sns24 = buildDialIntent(SeniorHelpViewState.SNS24_DISPLAY)
        assertNotNull(sns24)
        assertEquals(Intent.ACTION_DIAL, sns24?.action)
        assertEquals("tel:808242424", sns24?.dataString)

        val emergency = buildDialIntent(SeniorHelpViewState.EMERGENCY_PHONE)
        assertNotNull(emergency)
        assertEquals(Intent.ACTION_DIAL, emergency?.action)
        assertEquals("tel:112", emergency?.dataString)
    }
}
