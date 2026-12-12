package ipca.healthcode.ulscare

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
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

// Testes de integração: correm a app a sério no emulador ou num telemóvel.
// O Android Test Orchestrator apaga os dados da app antes de cada teste
// (clearPackageData), por isso cada teste começa no primeiro arranque.
@RunWith(AndroidJUnit4::class)
class FirstLaunchTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    // 10 s: num emulador acabado de arrancar o primeiro ecrã pode demorar
    private fun waitForText(text : String) {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun continueAs(profile : String, name : String? = null) {
        waitForText("Quem vai usar a app?")
        compose.onNodeWithText(profile).performScrollTo().performClick()
        if (name != null) {
            compose.onNodeWithContentDescription("Como quer ser chamado(a)? (opcional)")
                .performScrollTo()
                .performTextInput(name)
            // o teclado muda o tamanho do ecrã: fecha-o antes de tocar no botão
            Espresso.closeSoftKeyboard()
            compose.waitForIdle()
        }
        compose.onNodeWithText("Continuar sem conta (só neste telemóvel)").performScrollTo().performClick()
    }

    @Test
    fun primeiroArranqueNaoPedeConta() {
        waitForText("Quem vai usar a app?")
        compose.onNodeWithText("Continuar sem conta (só neste telemóvel)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Já tenho conta · Entrar").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun semPerfilEscolhidoAvisaEmPortugues() {
        waitForText("Quem vai usar a app?")
        compose.onNodeWithText("Continuar sem conta (só neste telemóvel)").performScrollTo().performClick()
        compose.onNodeWithText("Escolha quem vai usar a app.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun adultoSemContaVaiParaHoje() {
        continueAs("Adulto", "Ricardo")
        waitForText("Ricardo!")
        // «Hoje» aparece no cabeçalho e no separador da doca: verifica o separador
        compose.onNode(
            hasText("Hoje") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        ).assertIsDisplayed()
        compose.onNodeWithText("Consultas").assertIsDisplayed()
        compose.onNodeWithText("Guias").assertIsDisplayed()
        compose.onNodeWithText("Pergunte sobre os seus medicamentos").assertIsDisplayed()
    }

    @Test
    fun voltarFechaOMenuMais() {
        continueAs("Adulto", "Ricardo")
        waitForText("Ricardo!")
        compose.onNodeWithContentDescription("Adicionar").performClick()
        waitForText("Fotografar caixa")
        // o «voltar» do Android fecha só o menu: a app continua no Hoje
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText("Fotografar caixa")).fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithText("Boa", substring = true).assertIsDisplayed()
    }

    @Test
    fun seniorTemTresSeparadores() {
        continueAs("Sénior")
        waitForText("Início")
        compose.onNode(hasText("Início") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).assertIsDisplayed()
        compose.onNode(hasText("Caixas") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).assertIsDisplayed()
        compose.onNode(hasText("Ajuda") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).assertIsDisplayed()
        compose.onAllNodes(hasText("Consultas")).assertCountEquals(0)
    }

    @Test
    fun entrarSemDadosMostraErroSimples() {
        waitForText("Já tenho conta · Entrar")
        compose.onNodeWithText("Já tenho conta · Entrar").performScrollTo().performClick()
        waitForText("Entrar na sua conta")
        compose.onNode(hasText("Entrar") and hasClickAction()).performScrollTo().performClick()
        compose.onNodeWithText("Escreva o seu email.").performScrollTo().assertIsDisplayed()
        // alternativa sempre visível para quem não quer conta
        compose.onNodeWithText("Usar sem conta neste telemóvel").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reduzirTransparenciasNasDefinicoes() {
        continueAs("Adulto", "Ana")
        waitForText("Ana!")
        compose.onNodeWithContentDescription("Definições e perfil").performClick()
        waitForText("Reduzir transparências")
        val toggle = compose.onNodeWithText("Reduzir transparências").performScrollTo()
        toggle.assertIsOff()
        toggle.performClick()
        // a opção é gravada no DataStore e volta ao ecrã pelo Flow: espera que chegue
        compose.waitUntil(5000) {
            compose.onAllNodes(hasText("Reduzir transparências") and isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        toggle.assertIsOn()
    }
}

