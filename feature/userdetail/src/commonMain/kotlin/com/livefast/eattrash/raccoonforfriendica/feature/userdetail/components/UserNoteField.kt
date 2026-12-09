package com.livefast.eattrash.raccoonforfriendica.feature.userdetail.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_save
import com.livefast.eattrash.raccoonforfriendica.core.resources.save
import com.livefast.eattrash.raccoonforfriendica.core.resources.user_field_personal_note
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun UserNoteField(
    note: String,
    modifier: Modifier = Modifier,
    editEnabled: Boolean = false,
    onChangeNote: ((String) -> Unit)? = null,
    onSave: (() -> Unit)? = null,
) {
    val textFieldState = rememberTextFieldState(initialText = note)
    val currentOnChangeNote by rememberUpdatedState(onChangeNote)

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.drop(1).collect {
            currentOnChangeNote?.invoke(it)
        }
    }
    LaunchedEffect(note, editEnabled) {
        if (!editEnabled && textFieldState.text.toString() != note) {
            textFieldState.setTextAndPlaceCursorAtEnd(note)
        }
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = MaterialTheme.colorScheme.onBackground,
                disabledTextColor = MaterialTheme.colorScheme.onBackground,
                disabledLabelColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.fillMaxWidth(),
            state = textFieldState,
            enabled = editEnabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = {
                onSave?.invoke()
            },
            label = { Text(text = stringResource(CoreRes.string.user_field_personal_note)) },
            textStyle = MaterialTheme.typography.bodySmall,
            trailingIcon = {
                if (editEnabled) {
                    IconButton(
                        onClick = {
                            onSave?.invoke()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.save),
                            contentDescription = stringResource(CoreRes.string.action_save),
                        )
                    }
                }
            },
        )
    }
}
