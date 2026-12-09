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
fun EditTwoTextualInfosDialog(
    modifier: Modifier = Modifier,
    title: String = stringResource(CoreRes.string.action_edit),
    label1: String = "",
    label2: String = "",
    placeHolder1: String? = null,
    placeHolder2: String? = null,
    value1: String = "",
    value2: String = "",
    minLines: Int = 1,
    maxLines: Int = 20,
    isError1: Boolean = false,
    keyboardType1: KeyboardType = KeyboardType.Text,
    keyboardType2: KeyboardType = KeyboardType.Text,
    isError2: Boolean = false,
    singleLine: Boolean = false,
    onClose: ((value1: String?, value2: String?) -> Unit)? = null,
) {
    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke(null, null)
        },
    ) {
        EditTwoTextualInfosDialogContent(
            title = title,
            label1 = label1,
            label2 = label2,
            placeHolder1 = placeHolder1,
            placeHolder2 = placeHolder2,
            value1 = value1,
            value2 = value2,
            minLines = minLines,
            maxLines = maxLines,
            isError1 = isError1,
            keyboardType1 = keyboardType1,
            keyboardType2 = keyboardType2,
            isError2 = isError2,
            singleLine = singleLine,
            onClose = onClose,
        )
    }
}

@Composable
private fun EditTwoTextualInfosDialogContent(
    title: String,
    label1: String,
    label2: String,
    placeHolder1: String?,
    placeHolder2: String?,
    value1: String,
    value2: String,
    minLines: Int = 1,
    maxLines: Int = 20,
    isError1: Boolean = false,
    keyboardType1: KeyboardType = KeyboardType.Text,
    keyboardType2: KeyboardType = KeyboardType.Text,
    isError2: Boolean = false,
    singleLine: Boolean = false,
    onClose: ((String?, String?) -> Unit)? = null,
) {
    val textFieldState1 = rememberTextFieldState(initialText = value1)
    val textFieldState2 = rememberTextFieldState(initialText = value2)
    val lineLimits = if (singleLine) {
        TextFieldLineLimits.SingleLine
    } else {
        TextFieldLineLimits.MultiLine(minHeightInLines = minLines, maxHeightInLines = maxLines)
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
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(Spacing.s))

        TextField(
            modifier = Modifier.fillMaxWidth(),
            lineLimits = lineLimits,
            isError = isError1,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
            ),
            label = {
                Text(
                    text = label1,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            state = textFieldState1,
            placeholder = placeHolder1?.let { { Text(text = it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType1,
            ),
        )

        TextField(
            modifier = Modifier.fillMaxWidth(),
            lineLimits = lineLimits,
            isError = isError2,
            colors =
            TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
            ),
            label = {
                Text(
                    text = label2,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            state = textFieldState2,
            placeholder = placeHolder2?.let { { Text(text = it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType2,
            ),
        )

        Spacer(modifier = Modifier.height(Spacing.xs))

        Button(
            onClick = {
                onClose?.invoke(textFieldState1.text.toString(), textFieldState2.text.toString())
            },
        ) {
            Text(text = stringResource(CoreRes.string.button_confirm))
        }
    }
}

@Composable
@Preview
private fun EditTwoTextualInfosDialogPreview() {
    PreviewWrapper {
        EditTwoTextualInfosDialogContent(
            title = "Change server",
            label1 = "Protocol",
            label2 = "Address",
            placeHolder1 = "https",
            placeHolder2 = "friendica.example.com",
            value1 = "https",
            value2 = "",
        )
    }
}
