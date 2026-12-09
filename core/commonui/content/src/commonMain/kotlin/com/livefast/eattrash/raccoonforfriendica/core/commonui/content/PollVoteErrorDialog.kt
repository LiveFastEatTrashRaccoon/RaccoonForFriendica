package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_close
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_poll_error_open_issue
import com.livefast.eattrash.raccoonforfriendica.core.resources.dialog_error_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_poll_vote_error_body
import org.jetbrains.compose.resources.stringResource

@Composable
fun PollVoteErrorDialog(modifier: Modifier = Modifier, onDismissRequest: () -> Unit) {
    val issueLink = "https://github.com/friendica/friendica/issues/11093"
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = stringResource(CoreRes.string.dialog_error_title))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(text = stringResource(CoreRes.string.message_poll_vote_error_body))
            }
        },
        dismissButton = {
            Button(
                onClick = {
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_close))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    uriHandler.openUri(issueLink)
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_poll_error_open_issue))
            }
        },
    )
}
