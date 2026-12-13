package ipca.healthcode.ulscare

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Testes de integração da Fase 2: fallback da câmara sem permissão e navegação da Doca após Stock.
@RunWith(AndroidJUnit4::class)
class ScanFlowTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text : String) {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun enterAdulto(name : String = "Ricardo") {
        waitForText("Quem vai usar a app?")
        compose.onNodeWithText("Adulto").performClick()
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
    fun camaraSemPermissaoMostraExplicacaoEFallbackParaEscreverAMao() {
        enterAdulto()
        clickDockTab("Caixas")
        waitForText("Fotografar nova caixa")
        compose.onNodeWithText("Fotografar nova caixa").performScrollTo().performClick()
        waitForText("Ler código da caixa")
        compose.onNodeWithText("Ler código da caixa").performClick()

        // Sem permissão CAMERA concedida, mostra explicação RGPD local e botão de escrita manual.
        waitForText("Usar a câmara para ler caixas e receitas")
        compose.onNodeWithText("Escrever à mão").performClick()
        waitForText("Adicionar caixa")
    }

    @Test
    fun navegarParaStockDepoisConsultasEVoltarAHojeNaoFicaPresoEmStock() {
        enterAdulto()
        waitForText("Em casa")
        compose.onNode(hasText("Em casa") and hasClickAction()).performScrollTo().performClick()
        waitForText("Quanto tenho em casa")

        clickDockTab("Consultas")
        waitForText("Preparar o que levar à consulta")

        clickDockTab("Hoje")
        waitForText("Ricardo!")
        waitForText("PRÓXIMA TOMA")
    }
}
