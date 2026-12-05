package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.flow.drop

private const val MAX_PENDING_EMISSIONS = 64

@Composable
fun rememberBridgedTextFieldState(value: TextFieldValue, onValueChange: (TextFieldValue) -> Unit): TextFieldState {
    val state =
        rememberTextFieldState(
            initialText = value.text,
            initialSelection = value.selection,
        )
    val valueChangeCallback by rememberUpdatedState(onValueChange)
    val currentValue by rememberUpdatedState(value)
    val pendingEmitted = remember(state) { ArrayDeque<TextFieldValue>() }

    LaunchedEffect(state) {
        snapshotFlow {
            TextFieldValue(
                text = state.text.toString(),
                selection = state.selection,
            )
        }.drop(1).collect { emitted ->
            if (emitted.text != currentValue.text || emitted.selection != currentValue.selection) {
                if (pendingEmitted.size >= MAX_PENDING_EMISSIONS) {
                    pendingEmitted.removeFirst()
                }
                pendingEmitted.addLast(emitted)
                valueChangeCallback(emitted)
            }
        }
    }

    LaunchedEffect(state, value) {
        val echoIndex =
            pendingEmitted.indexOfFirst {
                it.text == value.text && it.selection == value.selection
            }
        if (echoIndex >= 0) {
            repeat(echoIndex + 1) { pendingEmitted.removeFirst() }
        } else {
            pendingEmitted.clear()
            val clampedSelection =
                TextRange(
                    start = value.selection.start.coerceIn(0, value.text.length),
                    end = value.selection.end.coerceIn(0, value.text.length),
                )
            if (state.text.toString() != value.text || state.selection != clampedSelection) {
                state.edit {
                    if (asCharSequence().toString() != value.text) {
                        replace(start = 0, end = length, text = value.text)
                    }
                    selection =
                        TextRange(
                            start = value.selection.start.coerceIn(0, length),
                            end = value.selection.end.coerceIn(0, length),
                        )
                }
            }
        }
    }

    return state
}

@Composable
fun rememberBridgedTextFieldState(value: String, onValueChange: (String) -> Unit): TextFieldState {
    val state = rememberTextFieldState(initialText = value)
    val valueChangeCallback by rememberUpdatedState(onValueChange)
    val currentValue by rememberUpdatedState(value)
    val pendingEmitted = remember(state) { ArrayDeque<String>() }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.drop(1).collect { emitted ->
            if (emitted != currentValue) {
                if (pendingEmitted.size >= MAX_PENDING_EMISSIONS) {
                    pendingEmitted.removeFirst()
                }
                pendingEmitted.addLast(emitted)
                valueChangeCallback(emitted)
            }
        }
    }

    LaunchedEffect(state, value) {
        val echoIndex = pendingEmitted.indexOfFirst { it == value }
        if (echoIndex >= 0) {
            repeat(echoIndex + 1) { pendingEmitted.removeFirst() }
        } else {
            pendingEmitted.clear()
            if (state.text.toString() != value) {
                state.setTextAndPlaceCursorAtEnd(value)
            }
        }
    }

    return state
}

fun KeyboardActions.toKeyboardActionHandler(options: KeyboardOptions): KeyboardActionHandler? =
    if (this == KeyboardActions.Default) {
        null
    } else {
        KeyboardActionHandler { performDefaultAction ->
            val action =
                when (options.imeAction) {
                    ImeAction.Done -> onDone
                    ImeAction.Go -> onGo
                    ImeAction.Next -> onNext
                    ImeAction.Previous -> onPrevious
                    ImeAction.Search -> onSearch
                    ImeAction.Send -> onSend
                    else -> null
                }
            if (action != null) {
                action.invoke(
                    object : KeyboardActionScope {
                        override fun defaultKeyboardAction(imeAction: ImeAction) = performDefaultAction()
                    },
                )
            } else {
                performDefaultAction()
            }
        }
    }
