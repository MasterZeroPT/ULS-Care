package ipca.healthcode.ulscare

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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Fluxos end-to-end da Fase 1 (perfil Adulto) em emulador real com Orchestrator.
@RunWith(AndroidJUnit4::class)
class AdultoFlowsTest {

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
    fun hojeRegistaTomaEDesfazComAtualizacaoDoAnel() {
        enterAdulto()
        waitForText("1/3")
        compose.onNodeWithText("Já tomei").performScrollTo().performClick()
        waitForText("2/3")
        compose.onNodeWithText("Já tomei").performScrollTo().performClick()
        waitForText("TOMADA")
        waitForText("3/3")
        compose.onNodeWithText("Desfazer").performScrollTo().performClick()
        waitForText("2/3")
    }

    @Test
    fun adicionarCaixaDuplicadaAbreAvisoEGuardaDuvida() {
        enterAdulto()
        clickDockTab("Caixas")
        waitForText("Fotografar nova caixa")
        compose.onNodeWithText("Fotografar nova caixa").performScrollTo().performClick()
        waitForText("Escrever à mão")
        compose.onNodeWithText("Escrever à mão").performScrollTo().performClick()

        waitForText("Nome comercial na embalagem")
        compose.onNodeWithContentDescription("Nome comercial na embalagem")
            .performScrollTo()
            .performTextInput("Paracetamol Generis")
        compose.onNodeWithContentDescription("Princípio ativo (substância ativa)")
            .performScrollTo()
            .performTextInput("Paracetamol")
        compose.onNodeWithContentDescription("Posologia / Instrução de toma")
            .performScrollTo()
            .performTextInput("1 comprimido se dor")
        Espresso.closeSoftKeyboard()
        compose.waitForIdle()

        compose.onNodeWithText("Guardar caixa").performScrollTo().performClick()
        waitForText("Atenção: são o mesmo medicamento")

        compose.onNodeWithText("Guardar dúvida para o enfermeiro ou médico")
            .performScrollTo()
            .performClick()
        waitForText("Dúvidas")
        waitForText("Paracetamol Generis")
    }

    @Test
    fun suspenderMedicamentoMoveParaSuspensosERetoma() {
        enterAdulto()
        clickDockTab("Caixas")
        waitForText("Medicamentos")
        waitForText("Açúcar no sangue")
        compose.waitForIdle()
        compose.onNodeWithText("Açúcar no sangue", substring = true).performScrollTo().performClick()

        waitForText("Suspender temporariamente")
        compose.onNodeWithText("Suspender temporariamente").performScrollTo().performClick()
        waitForText("Retomar medicação")

        compose.onNodeWithContentDescription("Voltar").performClick()
        waitForText("Suspensos")
        compose.waitForIdle()

        compose.onNodeWithText("Açúcar no sangue", substring = true).performScrollTo().performClick()
        waitForText("Retomar medicação")
        compose.onNodeWithText("Retomar medicação").performScrollTo().performClick()
        waitForText("Suspender temporariamente")

        compose.onNodeWithContentDescription("Voltar").performClick()
        waitForText("Os dias contam-se pelo que tem em casa.")
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText("Suspensos")).fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun prepararResumoRGPDELimparReporDadosDeDemonstracao() {
        enterAdulto()
        clickDockTab("Consultas")
        waitForText("Preparar o que levar à consulta")
        compose.onNodeWithText("Preparar o que levar à consulta").performScrollTo().performClick()
        waitForText("Preparar a consulta")

        compose.onNodeWithText("Abrir resumo clínico para a consulta").performScrollTo().performClick()
        waitForText("Resumo para a consulta")
        compose.onNodeWithText("Ricardo", substring = true).assertIsDisplayed()
        compose.onAllNodes(hasText("N.º de SNS", substring = true)).assertCountEquals(0)

        compose.onNodeWithContentDescription("Voltar").performClick()
        waitForText("Preparar a consulta")
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitForText("Consultas")

        // Limpar dados nas Definições -> confirmar diálogo -> Hoje fica vazio -> Repor restaura o Ricardo.
        compose.onNodeWithContentDescription("Definições e perfil").performClick()
        waitForText("Limpar dados")
        compose.onNodeWithText("Limpar dados").performScrollTo().performClick()
        waitForText("Limpar todos os dados?")
        compose.onNodeWithText("Limpar").performClick()
        compose.onNodeWithContentDescription("Concluído").performClick()

        clickDockTab("Hoje")
        waitForText("Ainda não tem caixas")

        compose.onNodeWithContentDescription("Definições e perfil").performClick()
        waitForText("Repor dados de demonstração")
        compose.onNodeWithText("Repor dados de demonstração").performScrollTo().performClick()
        waitForText("Repor dados de demonstração?")
        compose.onNodeWithText("Repor").performClick()
        compose.onNodeWithContentDescription("Concluído").performClick()

        waitForText("Metformina")
    }

    @Test
    fun naoTomeiComDuvidaEGuiasComSemaforoDeChas() {
        enterAdulto()
        waitForText("Não tomei")
        compose.onNodeWithText("Não tomei").performScrollTo().performClick()
        waitForText("Tenho uma dúvida sobre esta toma (opcional)")
        compose.onNodeWithContentDescription("Tenho uma dúvida sobre esta toma (opcional)")
            .performScrollTo()
            .performTextInput("Posso tomar após o jantar?")
        Espresso.closeSoftKeyboard()
        compose.waitForIdle()
        compose.onNodeWithText("Guardar dúvida para a consulta").performScrollTo().performClick()
        waitForText("Dúvidas")
        waitForText("Posso tomar após o jantar?")

        compose.onNodeWithContentDescription("Voltar").performClick()
        waitForText("Metformina")
        clickDockTab("Guias")
        waitForText("Termos do hospital em palavras simples")
        compose.onNodeWithText("Chás, suplementos e alimentação").performScrollTo().performClick()
        waitForText("Seguros (sem problema habitual)")
        compose.onNodeWithText("Evitar sem falar com o médico").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Não percebi mesmo assim · Guardar para a consulta").performScrollTo().performClick()
        waitForText("Guardada para a próxima consulta")
    }
}
