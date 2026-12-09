package com.livefast.eattrash.raccoonforfriendica.feature.circles.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_cancel
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.circle_edit_field_name
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_circle_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_circle_title
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.toReadableMessage
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CircleEditorDialog(
    data: CircleEditorData,
    modifier: Modifier = Modifier,
    onDataChange: ((CircleEditorData) -> Unit)? = null,
    onClose: ((Boolean) -> Unit)? = null,
) {
    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke(false)
        },
    ) {
        val titleState = rememberTextFieldState(initialText = data.title)
        val currentOnDataChange by rememberUpdatedState(onDataChange)
        val currentData by rememberUpdatedState(data)

        LaunchedEffect(titleState) {
            snapshotFlow { titleState.text.toString() }.drop(1).collect {
                val newData = currentData.copy(title = it)
                currentOnDataChange?.invoke(newData)
            }
        }

        Column(
            modifier =
            Modifier
                .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
                .padding(Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                text =
                if (data.id == null) {
                    stringResource(CoreRes.string.create_circle_title)
                } else {
                    stringResource(CoreRes.string.edit_circle_title)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(Spacing.s))

            TextField(
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                ),
                label = {
                    Text(
                        text = stringResource(CoreRes.string.circle_edit_field_name),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                state = titleState,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                ),
                isError = data.titleError != null,
                supportingText = {
                    val error = data.titleError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(Spacing.xs))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        onClose?.invoke(false)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
                Button(
                    onClick = {
                        onClose?.invoke(true)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            }
        }
    }
}
