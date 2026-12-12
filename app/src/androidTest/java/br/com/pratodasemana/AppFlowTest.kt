package br.com.pratodasemana

import androidx.annotation.StringRes
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Testes de ponta a ponta: abrem o app de verdade e usam a API real (precisa de internet).
 * Rodam no emulador com `./gradlew connectedDebugAndroidTest`.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun text(@StringRes id: Int, vararg args: Any): String = composeRule.activity.getString(id, *args)

    private fun waitForText(value: String) {
        composeRule.waitUntilAtLeastOneExists(hasText(value), timeoutMillis = NETWORK_TIMEOUT_MILLIS)
    }

    /**
     * Espera o texto aparecer e clica nele. Procura na árvore "não mesclada" porque, em botões como o
     * ExtendedFloatingActionButton, o texto fica num nó filho; o toque cai dentro do botão do mesmo jeito.
     */
    private fun clickText(value: String, scroll: Boolean = false) {
        composeRule.waitUntil(NETWORK_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText(value, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        val node = composeRule.onNodeWithText(value, useUnmergedTree = true)
        if (scroll) node.performScrollTo()
        node.performClick()
    }

    private fun openPizzaDetails() {
        composeRule.onNode(hasSetTextAction()).performTextInput("pizza")
        waitForText(PIZZA)
        clickText(PIZZA)
        waitForText(text(R.string.detail_ingredients))
    }

    @Test
    fun buscarAgendarEVerNoPlano() {
        openPizzaDetails()

        clickText(text(R.string.action_plan_recipe))
        waitForText(text(R.string.form_day_label))
        clickText(text(R.string.weekday_wednesday), scroll = true)
        clickText(text(R.string.action_save_plan), scroll = true)

        waitForText(text(R.string.plan_title))
        composeRule.waitUntilAtLeastOneExists(hasText(PIZZA), timeoutMillis = NETWORK_TIMEOUT_MILLIS)
    }

    @Test
    fun salvarSemEscolherDiaMostraErro() {
        openPizzaDetails()

        clickText(text(R.string.action_plan_recipe))
        waitForText(text(R.string.form_day_label))
        clickText(text(R.string.action_save_plan), scroll = true)

        waitForText(text(R.string.form_error_day_required))
    }

    @Test
    fun buscaSemResultadoMostraEstadoVazio() {
        composeRule.onNode(hasSetTextAction()).performTextInput("zzzz")
        waitForText(text(R.string.recipes_empty_title))
    }

    private companion object {
        const val PIZZA = "Pizza Margherita Clássica"
        const val NETWORK_TIMEOUT_MILLIS = 30_000L
    }
}
