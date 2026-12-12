package com.grappim.wallosmobile.uikit.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * A modifier that saves whether the element it is applied to has focus and is on screen, and
 * focuses it again when its saved state is restored (configuration change, fold, process death).
 * On a text field that also brings the soft keyboard back.
 *
 * A focused element scrolled out of view is not restored: focusing it would bring it back into
 * view and undo the restored scroll position of the screen around it (plan §7.1).
 *
 * Losing focus or leaving the screen while the lifecycle is below STARTED is not recorded:
 * tearing the screen down removes the focused node and reports focus as lost after the state was
 * saved, and the enclosing state holder saves again on disposal, which would otherwise overwrite
 * `true`.
 *
 * Call it at the same composition position as the element, so the saved flag is dropped
 * together with the element when it leaves the composition.
 */
@Composable
fun rememberRestoreFocusModifier(): Modifier {
    var shouldRestoreFocus by rememberSaveable { mutableStateOf(false) }
    val hadFocusWhenRestored = remember { shouldRestoreFocus }
    var isFocused by remember { mutableStateOf(false) }
    var isOnScreen by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(focusRequester) {
        if (hadFocusWhenRestored) {
            focusRequester.requestFocus()
        }
    }

    return remember(focusRequester, lifecycle) {
        Modifier
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused || lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    isFocused = focusState.isFocused
                    shouldRestoreFocus = isFocused && isOnScreen
                }
            }
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInWindow()
                val onScreen = bounds.width > 0f && bounds.height > 0f
                if (onScreen || lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    isOnScreen = onScreen
                    shouldRestoreFocus = isFocused && isOnScreen
                }
            }
    }
}
