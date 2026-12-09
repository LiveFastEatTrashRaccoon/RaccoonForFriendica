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
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.add_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_close
import com.livefast.eattrash.raccoonforfriendica.core.resources.close
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_poll_item_expiration_date
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_poll_item_multiple
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_poll_option_label
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_poll_section
import com.livefast.eattrash.raccoonforfriendica.core.resources.short_unavailable
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getFormattedDate
import com.livefast.eattrash.raccoonforfriendica.feature.composer.EditablePoll
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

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
            text = stringResource(CoreRes.string.create_post_poll_section),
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
                    imageVector = vectorResource(CoreRes.drawable.add_circle),
                    contentDescription = stringResource(CoreRes.string.action_add_new),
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
                            append(stringResource(CoreRes.string.create_post_poll_option_label))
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
                            imageVector = vectorResource(CoreRes.drawable.close),
                            contentDescription = stringResource(CoreRes.string.button_close),
                        )
                    }
                },
            )
        }
    }
    SettingsSwitchRow(
        title = stringResource(CoreRes.string.create_post_poll_item_multiple),
        value = poll.multiple,
        onValueChange = {
            onChangeMultiple?.invoke(it)
        },
    )
    SettingsRow(
        title = stringResource(CoreRes.string.create_post_poll_item_expiration_date),
        value =
        buildString {
            if (poll.expiresAt.isNullOrBlank()) {
                append(stringResource(CoreRes.string.short_unavailable))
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
