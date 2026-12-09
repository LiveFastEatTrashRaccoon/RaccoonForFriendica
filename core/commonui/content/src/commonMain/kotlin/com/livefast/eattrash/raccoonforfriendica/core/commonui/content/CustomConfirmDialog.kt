package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_cancel
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_are_you_sure
import org.jetbrains.compose.resources.stringResource

@Composable
fun CustomConfirmDialog(
    title: String,
    body: String = stringResource(CoreRes.string.message_are_you_sure),
    confirmButtonLabel: String? = stringResource(CoreRes.string.button_confirm),
    cancelButtonLabel: String? = stringResource(CoreRes.string.button_cancel),
    onClose: ((Boolean) -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = {
            onClose?.invoke(false)
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Text(text = body)
        },
        dismissButton = {
            if (cancelButtonLabel != null) {
                Button(
                    onClick = {
                        onClose?.invoke(false)
                    },
                ) {
                    Text(text = cancelButtonLabel)
                }
            }
        },
        confirmButton = {
            if (confirmButtonLabel != null) {
                Button(
                    onClick = {
                        onClose?.invoke(true)
                    },
                ) {
                    Text(text = confirmButtonLabel)
                }
            }
        },
    )
}
