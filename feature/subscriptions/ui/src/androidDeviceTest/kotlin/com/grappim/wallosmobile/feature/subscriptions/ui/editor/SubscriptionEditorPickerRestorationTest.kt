package com.grappim.wallosmobile.feature.subscriptions.ui.editor

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.grappim.wallosmobile.strings.RString
import com.grappim.wallosmobile.strings.generated.resources.subscription_editor_currency
import com.grappim.wallosmobile.strings.generated.resources.subscription_editor_date_confirm
import com.grappim.wallosmobile.strings.generated.resources.subscription_editor_next_payment
import com.grappim.wallosmobile.uikit.WallosMobilePreviewTheme
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * An open picker is part of what Tier 3's `T-Config_State` expects to survive a configuration
 * change (plan §7.1, "Editor UI patterns"). `emulateSavedInstanceStateRestore()` disposes the
 * composition and rebuilds it from the saved state alone, so anything held in a plain `remember`
 * comes back closed.
 */
class SubscriptionEditorPickerRestorationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dropdownPickerStaysOpenAcrossRecreation() {
        val restorationTester = StateRestorationTester(composeTestRule)
        restorationTester.setContent {
            WallosMobilePreviewTheme {
                SubscriptionEditorContent(
                    uiState = SubscriptionEditorUiState(
                        currency = EditorPickerUiState(
                            options = persistentListOf(PickerOption(id = 1, label = "Euro"))
                        )
                    )
                )
            }
        }

        composeTestRule.onNodeWithText(string(RString.subscription_editor_currency)).performClick()
        composeTestRule.onNodeWithText("Euro").assertIsDisplayed()

        restorationTester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithText("Euro").assertIsDisplayed()
    }

    @Test
    fun dateDialogKeepsItsDraftAcrossRecreation() {
        var picked: LocalDate? = null
        val restorationTester = StateRestorationTester(composeTestRule)
        restorationTester.setContent {
            WallosMobilePreviewTheme {
                SubscriptionEditorContent(
                    uiState = SubscriptionEditorUiState(
                        nextPayment = LocalDate(2026, 1, 10),
                        onNextPaymentChange = { picked = it }
                    )
                )
            }
        }

        composeTestRule.onNodeWithText(string(RString.subscription_editor_next_payment)).performClick()
        composeTestRule.onNode(hasText("January 15", substring = true) and hasClickAction()).performClick()

        restorationTester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithText(string(RString.subscription_editor_date_confirm)).performClick()
        assertEquals(LocalDate(2026, 1, 15), picked)
    }

    private fun string(resource: StringResource): String = runBlocking { getString(resource) }
}
