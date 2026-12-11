package com.grappim.wallosmobile.feature.subscriptions.ui.editor

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.grappim.wallosmobile.strings.RString
import com.grappim.wallosmobile.strings.generated.resources.subscription_editor_name
import com.grappim.wallosmobile.uikit.WallosMobilePreviewTheme
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.Rule
import kotlin.test.Test

/**
 * A focused field gets focus back after a recreation, which brings the soft keyboard back with it
 * (`rememberRestoreFocusModifier`, `uikit`). The recreation is a `SaveableStateHolder` key leaving
 * and re-entering the composition: the holder saves on disposal, the same late save a Nav3 entry
 * makes after the activity has already saved past `onStop`. That late save is what a focus loss
 * during teardown would overwrite, so the screen's lifecycle is dropped below `STARTED` first,
 * as the activity's is.
 */
class SubscriptionEditorFocusRestorationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class TestLifecycleOwner : LifecycleOwner {
        val registry = LifecycleRegistry.createUnsafe(this).apply {
            currentState = Lifecycle.State.RESUMED
        }
        override val lifecycle: Lifecycle get() = registry
    }

    private var isEditorShown by mutableStateOf(true)
    private val lifecycleOwner = TestLifecycleOwner()
    private val nameLabel = runBlocking { getString(RString.subscription_editor_name) }

    private fun setEditorContent() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides lifecycleOwner) {
                val holder = rememberSaveableStateHolder()
                if (isEditorShown) {
                    holder.SaveableStateProvider(EDITOR_KEY) {
                        WallosMobilePreviewTheme {
                            SubscriptionEditorContent(uiState = SubscriptionEditorUiState())
                        }
                    }
                }
            }
        }
    }

    private fun recreate(stopFirst: Boolean) {
        if (stopFirst) {
            composeTestRule.runOnIdle { lifecycleOwner.registry.currentState = Lifecycle.State.CREATED }
        }
        composeTestRule.runOnIdle { isEditorShown = false }
        composeTestRule.runOnIdle {
            lifecycleOwner.registry.currentState = Lifecycle.State.RESUMED
            isEditorShown = true
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun focusedFieldIsFocusedAgainAfterRecreation() {
        setEditorContent()
        composeTestRule.onNodeWithText(nameLabel).requestFocus()
        composeTestRule.onNodeWithText(nameLabel).assertIsFocused()

        recreate(stopFirst = true)

        composeTestRule.onNodeWithText(nameLabel).assertIsFocused()
    }

    @Test
    fun unfocusedFieldStaysUnfocusedAfterRecreation() {
        setEditorContent()

        recreate(stopFirst = true)

        composeTestRule.onNodeWithText(nameLabel).assertIsNotFocused()
    }

    @Test
    fun fieldLeftWhileRunningIsNotRefocusedWhenItReturns() {
        setEditorContent()
        composeTestRule.onNodeWithText(nameLabel).requestFocus()

        recreate(stopFirst = false)

        composeTestRule.onNodeWithText(nameLabel).assertIsNotFocused()
    }

    private companion object {
        const val EDITOR_KEY = "editor"
    }
}
