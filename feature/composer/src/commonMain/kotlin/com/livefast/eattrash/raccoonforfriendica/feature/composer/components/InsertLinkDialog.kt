package com.livefast.eattrash.raccoonforfriendica.feature.composer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.insert_link_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.insert_link_field_anchor
import com.livefast.eattrash.raccoonforfriendica.core.resources.insert_link_field_url
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.ValidationError
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.isValidUrl
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.toReadableMessage
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.LinkInfo
import org.jetbrains.compose.resources.stringResource

@Composable
fun InsertLinkDialog(
    modifier: Modifier = Modifier,
    initialAnchor: String? = null,
    onClose: ((LinkInfo?) -> Unit)? = null,
) {
    val anchorTextFieldState = rememberTextFieldState(initialText = initialAnchor?.trim().orEmpty())
    var anchorError by remember { mutableStateOf<ValidationError?>(null) }
    val urlTextFieldState = rememberTextFieldState()
    var urlError by remember { mutableStateOf<ValidationError?>(null) }

    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke(null)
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
                text = stringResource(CoreRes.string.insert_link_dialog_title),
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
                        text = stringResource(CoreRes.string.insert_link_field_anchor),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                isError = anchorError != null,
                supportingText = {
                    val error = anchorError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                state = anchorTextFieldState,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                ),
            )

            TextField(
                modifier = Modifier.fillMaxWidth(),
                colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                ),
                label = {
                    Text(
                        text = stringResource(CoreRes.string.insert_link_field_url),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                isError = urlError != null,
                supportingText = {
                    val error = urlError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                state = urlTextFieldState,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                ),
            )

            Spacer(modifier = Modifier.height(Spacing.xs))

            Button(
                onClick = {
                    val anchor = anchorTextFieldState.text.toString()
                    val url = urlTextFieldState.text.toString()
                    anchorError =
                        if (anchor.isEmpty()) {
                            ValidationError.MissingField
                        } else {
                            null
                        }
                    urlError =
                        if (url.isEmpty()) {
                            ValidationError.MissingField
                        } else if (!url.isValidUrl()) {
                            ValidationError.InvalidField
                        } else {
                            null
                        }
                    if (anchorError == null && urlError == null) {
                        onClose?.invoke(LinkInfo(anchor = anchor, url = url))
                    }
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_confirm))
            }
        }
    }
}
