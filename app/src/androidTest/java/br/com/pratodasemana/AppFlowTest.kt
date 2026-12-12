package br.com.pratodasemana

import androidx.annotation.StringRes
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

    private fun openPizzaDetails() {
        composeRule.onNode(hasSetTextAction()).performTextInput("pizza")
        waitForText(PIZZA)
        composeRule.onNodeWithText(PIZZA).performClick()
        waitForText(text(R.string.detail_ingredients))
    }

    @Test
    fun buscarAgendarEVerNoPlano() {
        openPizzaDetails()

        composeRule.onNodeWithText(text(R.string.action_plan_recipe)).performClick()
        waitForText(text(R.string.form_day_label))
        composeRule.onNodeWithText(text(R.string.weekday_wednesday)).performClick()
        composeRule.onNodeWithText(text(R.string.action_save_plan)).performClick()

        waitForText(text(R.string.plan_title))
        composeRule.waitUntilAtLeastOneExists(hasText(PIZZA), timeoutMillis = NETWORK_TIMEOUT_MILLIS)
    }

    @Test
    fun salvarSemEscolherDiaMostraErro() {
        openPizzaDetails()

        composeRule.onNodeWithText(text(R.string.action_plan_recipe)).performClick()
        waitForText(text(R.string.form_day_label))
        composeRule.onNodeWithText(text(R.string.action_save_plan)).performClick()

        waitForText(text(R.string.form_error_day_required))
    }

    @Test
    fun buscaSemResultadoMostraEstadoVazio() {
        composeRule.onNode(hasSetTextAction()).performTextInput("zzzz")
        waitForText(text(R.string.recipes_empty_title))
    }

    private companion object {
        const val PIZZA = "Classic Margherita Pizza"
        const val NETWORK_TIMEOUT_MILLIS = 30_000L
    }
}
