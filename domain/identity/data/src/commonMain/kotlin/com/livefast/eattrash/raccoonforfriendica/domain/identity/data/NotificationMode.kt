package com.livefast.eattrash.raccoonforfriendica.domain.identity.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_notification_mode_disabled
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_notification_mode_pull
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_notification_mode_push
import org.jetbrains.compose.resources.stringResource

sealed interface NotificationMode {
    data object Pull : NotificationMode

    data object Push : NotificationMode

    data object Disabled : NotificationMode
}

@Composable
fun NotificationMode.toReadableName(): String = when (this) {
    NotificationMode.Disabled -> stringResource(CoreRes.string.settings_notification_mode_disabled)
    NotificationMode.Pull -> stringResource(CoreRes.string.settings_notification_mode_pull)
    NotificationMode.Push -> stringResource(CoreRes.string.settings_notification_mode_push)
}

fun Int.toNotificationMode(): NotificationMode = when (this) {
    1 -> NotificationMode.Pull
    2 -> NotificationMode.Push
    else -> NotificationMode.Disabled
}

fun NotificationMode.toInt() = when (this) {
    NotificationMode.Pull -> 1
    NotificationMode.Push -> 2
    else -> 0
}
