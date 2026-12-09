package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_edit
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import org.jetbrains.compose.resources.stringResource

@Composable
fun EditTextualInfoDialog(
    modifier: Modifier = Modifier,
    title: String = stringResource(CoreRes.string.action_edit),
    label: String = "",
    value: String = "",
    minLines: Int = 1,
    maxLines: Int = 20,
    isError: Boolean = false,
    singleLine: Boolean = false,
    onClose: ((String?) -> Unit)? = null,
) {
    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke(null)
        },
    ) {
        EditTextualInfoDialogContent(
            title = title,
            label = label,
            value = value,
            minLines = minLines,
            maxLines = maxLines,
            isError = isError,
            singleLine = singleLine,
            onClose = onClose,
        )
    }
}

@Composable
private fun EditTextualInfoDialogContent(
    title: String,
    label: String,
    value: String,
    minLines: Int = 1,
    maxLines: Int = 20,
    isError: Boolean = false,
    singleLine: Boolean = false,
    onClose: ((String?) -> Unit)? = null,
) {
    val textFieldState = rememberTextFieldState(initialText = value)

    Column(
        modifier =
        Modifier
            .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
            .padding(Spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.s))

        TextField(
            modifier = Modifier.fillMaxWidth(),
            lineLimits = if (singleLine) {
                TextFieldLineLimits.SingleLine
            } else {
                TextFieldLineLimits.MultiLine(minHeightInLines = minLines, maxHeightInLines = maxLines)
            },
            isError = isError,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
            ),
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            state = textFieldState,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
            ),
        )

        Spacer(modifier = Modifier.height(Spacing.xs))
        Button(
            onClick = {
                onClose?.invoke(textFieldState.text.toString())
            },
        ) {
            Text(text = stringResource(CoreRes.string.button_confirm))
        }
    }
}

@Composable
@Preview
private fun EditTextualInfoDialogPreview() {
    PreviewWrapper {
        EditTextualInfoDialogContent(
            title = "Edit Bio",
            label = "Bio",
            value = "I am a Raccoon",
        )
    }
}
