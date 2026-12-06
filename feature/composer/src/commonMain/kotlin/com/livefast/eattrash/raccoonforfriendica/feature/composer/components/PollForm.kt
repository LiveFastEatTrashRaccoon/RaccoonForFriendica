package com.livefast.eattrash.raccoonforfriendica.feature.composer.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsSwitchRow
import com.livefast.eattrash.raccoonforfriendica.core.l10n.LocalStrings
import com.livefast.eattrash.raccoonforfriendica.core.resources.LocalResources
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getFormattedDate
import com.livefast.eattrash.raccoonforfriendica.feature.composer.EditablePoll
import kotlinx.coroutines.flow.drop

@Composable
internal fun PollForm(
    poll: EditablePoll,
    optionLimit: Int = Int.MAX_VALUE,
    onChangeMultiple: ((Boolean) -> Unit)? = null,
    onAddOption: (() -> Unit)? = null,
    onRemoveOption: ((Long) -> Unit)? = null,
    onEditOption: ((Long, String) -> Unit)? = null,
    onEditExpirationDate: (() -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.padding(Spacing.m),
            text = LocalStrings.current.createPostPollSection,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (poll.options.size < optionLimit) {
            IconButton(
                onClick = {
                    onAddOption?.invoke()
                },
            ) {
                Icon(
                    imageVector = LocalResources.current.addCircle,
                    contentDescription = LocalStrings.current.actionAddNew,
                )
            }
        }
    }
    poll.options.forEachIndexed { idx, option ->
        key(option.id) {
            val titleState = rememberTextFieldState(option.title)
            val currentOnEditOption by rememberUpdatedState(onEditOption)
            LaunchedEffect(titleState) {
                snapshotFlow { titleState.text.toString() }.drop(1).collect {
                    currentOnEditOption?.invoke(option.id, it)
                }
            }

            OutlinedTextField(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = Spacing.xs,
                        horizontal = Spacing.s,
                    ),
                label = {
                    Text(
                        text =
                        buildString {
                            append(LocalStrings.current.createPostPollOptionLabel)
                            append(" ${idx + 1}")
                        },
                    )
                },
                textStyle = MaterialTheme.typography.bodySmall,
                lineLimits = TextFieldLineLimits.SingleLine,
                state = titleState,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                onKeyboardAction = {
                    focusManager.moveFocus(FocusDirection.Down)
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            onRemoveOption?.invoke(option.id)
                        },
                    ) {
                        Icon(
                            imageVector = LocalResources.current.close,
                            contentDescription = LocalStrings.current.buttonClose,
                        )
                    }
                },
            )
        }
    }
    SettingsSwitchRow(
        title = LocalStrings.current.createPostPollItemMultiple,
        value = poll.multiple,
        onValueChange = {
            onChangeMultiple?.invoke(it)
        },
    )
    SettingsRow(
        title = LocalStrings.current.createPostPollItemExpirationDate,
        value =
        buildString {
            if (poll.expiresAt.isNullOrBlank()) {
                append(LocalStrings.current.shortUnavailable)
            } else {
                append(
                    getFormattedDate(
                        iso8601Timestamp = poll.expiresAt,
                        format = "dd/MM/yy HH:mm",
                    ),
                )
            }
        },
        onTap = {
            onEditExpirationDate?.invoke()
        },
    )
}
