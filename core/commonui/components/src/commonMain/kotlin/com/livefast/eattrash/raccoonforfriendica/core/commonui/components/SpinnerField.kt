package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.toSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_select
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_drop_down
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun SpinnerField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    values: List<SpinnerValue> = emptyList(),
) {
    val focusRequester = remember { FocusRequester() }
    var readOnly by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }
    var availableWidthPx by remember { mutableFloatStateOf(0f) }
    val availableWidth = with(LocalDensity.current) { availableWidthPx.toDp() }

    Box(
        modifier = modifier,
    ) {
        Column {
            OutlinedTextField(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned {
                        availableWidthPx = it.size.toSize().width
                    }.focusRequester(focusRequester),
                state = state,
                label = label,
                placeholder = placeholder,
                supportingText = supportingText,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = isError,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                trailingIcon = {
                    IconButton(
                        onClick = {
                            expanded = !expanded
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.arrow_drop_down),
                            contentDescription = stringResource(CoreRes.string.action_select),
                        )
                    }
                },
                readOnly = readOnly,
            )
            CustomDropDown(
                modifier = Modifier.width(availableWidth),
                expanded = expanded,
                onDismiss = {
                    expanded = false
                },
            ) {
                values.forEach { v ->
                    DropdownMenuItem(
                        onClick = {
                            state.setTextAndPlaceCursorAtEnd(v.value)
                            expanded = false
                            val isCustom = v.value.isBlank()
                            if (isCustom) {
                                focusRequester.requestFocus()
                            }
                            readOnly = !isCustom
                        },
                        text = {
                            Text(
                                text = v.title,
                                modifier = Modifier.wrapContentWidth().align(Alignment.Start),
                            )
                        },
                    )
                }
            }
        }

        if (readOnly) {
            Spacer(
                modifier =
                Modifier
                    .matchParentSize()
                    .background(Color.Transparent)
                    .padding(top = Spacing.s, bottom = Spacing.m)
                    .clickable(
                        onClick = { expanded = !expanded },
                    ),
            )
        }
    }
}

@Composable
@Preview
private fun SpinnerFieldPreview() {
    PreviewWrapper {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(Spacing.xs),
        ) {
            SpinnerField(
                state = rememberTextFieldState(),
                label = {
                    Text("Title")
                },
            )
        }
    }
}
