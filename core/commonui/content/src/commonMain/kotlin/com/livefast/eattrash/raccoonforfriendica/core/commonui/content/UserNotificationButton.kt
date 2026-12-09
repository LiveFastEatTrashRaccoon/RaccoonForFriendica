package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_disable_notifications
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_enable_notifications
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.getNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toIcon
import org.jetbrains.compose.resources.stringResource

@Composable
fun UserNotificationButton(
    status: NotificationStatus,
    modifier: Modifier = Modifier,
    pending: Boolean = false,
    onClick: NotificationStatusCallback? = null,
) {
    Box(
        modifier = modifier,
    ) {
        if (!pending) {
            OutlinedIconButton(
                onClick = {
                    val nextAction = status.getNextAction()
                    onClick?.invoke(nextAction)
                },
            ) {
                Icon(
                    imageVector = status.toIcon(),
                    contentDescription =
                    when (status) {
                        NotificationStatus.Disabled -> stringResource(CoreRes.string.action_enable_notifications)
                        NotificationStatus.Enabled -> stringResource(CoreRes.string.action_disable_notifications)
                    },
                )
            }
        } else {
            CustomProgressIndicator(
                Modifier
                    .padding(5.dp)
                    .size(37.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA),
                        shape = CircleShape,
                    ).padding(6.dp),
                color = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA),
            )
        }
    }
}
