package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SpinnerField
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SpinnerValue
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.change_node_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.field_node_name
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_other
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.ValidationError
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.toReadableMessage
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.DefaultFriendicaInstances
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChangeInstanceDialog(
    modifier: Modifier = Modifier,
    validationInProgress: Boolean = false,
    validationError: ValidationError? = null,
    exclusions: List<String> = emptyList(),
    onClose: (() -> Unit)? = null,
    onSubmit: ((String) -> Unit)? = null,
) {
    val nodeState = rememberTextFieldState()

    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke()
        },
    ) {
        Column(
            modifier =
            Modifier
                .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
                .padding(Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                text = stringResource(CoreRes.string.change_node_dialog_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.s))

            SpinnerField(
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        text = stringResource(CoreRes.string.field_node_name),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                isError = validationError != null,
                supportingText = {
                    if (validationError != null) {
                        Text(
                            text = validationError.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                values = buildList {
                    for (instance in DefaultFriendicaInstances.filter { it.node !in exclusions }) {
                        this += SpinnerValue(
                            title = buildString {
                                append(instance.node)
                                append("  ")
                                append(instance.lang)
                            },
                            value = instance.node,
                        )
                    }
                    this += SpinnerValue(title = stringResource(CoreRes.string.item_other), value = "")
                },
                state = nodeState,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                ),
            )

            Spacer(modifier = Modifier.height(Spacing.xs))

            Button(
                onClick = {
                    onSubmit?.invoke(nodeState.text.toString())
                },
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (validationInProgress) {
                        CustomProgressIndicator(
                            modifier = Modifier.size(IconSize.s),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            }
        }
    }
}
