package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_close
import com.livefast.eattrash.raccoonforfriendica.core.resources.close
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_field_key
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_field_value
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.FieldModel
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun EditFieldItem(
    field: FieldModel,
    modifier: Modifier = Modifier,
    onValueChange: ((String, String) -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current
    val keyState = rememberTextFieldState(initialText = field.key)
    val valueState = rememberTextFieldState(initialText = field.value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(keyState, valueState) {
        snapshotFlow {
            keyState.text.toString() to valueState.text.toString()
        }.drop(1).collect { pair ->
            currentOnValueChange?.invoke(pair.first, pair.second)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(text = stringResource(CoreRes.string.edit_profile_item_field_key))
            },
            textStyle = MaterialTheme.typography.bodySmall,
            lineLimits = TextFieldLineLimits.SingleLine,
            state = keyState,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text,
            ),
            onKeyboardAction = {
                focusManager.moveFocus(FocusDirection.Down)
            },
            trailingIcon = {
                IconButton(onClick = { onDelete?.invoke() }) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.close),
                        contentDescription = stringResource(CoreRes.string.button_close),
                    )
                }
            },
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.xxs),
            label = {
                Text(text = stringResource(CoreRes.string.edit_profile_item_field_value))
            },
            textStyle = MaterialTheme.typography.bodySmall,
            lineLimits = TextFieldLineLimits.SingleLine,
            state = valueState,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text,
            ),
            onKeyboardAction = {
                focusManager.moveFocus(FocusDirection.Down)
            },
        )
    }
}
