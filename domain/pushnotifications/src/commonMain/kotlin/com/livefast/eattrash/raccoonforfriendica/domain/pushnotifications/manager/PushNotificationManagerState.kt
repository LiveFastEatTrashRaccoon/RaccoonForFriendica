package com.livefast.eattrash.raccoonforfriendica.domain.pushnotifications.manager

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_state_enabled
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_state_idle
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_state_initializing
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_state_no_distributor_selected
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_state_no_distributors
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_state_unsupported
import org.jetbrains.compose.resources.stringResource

sealed interface PushNotificationManagerState {
    data object Unsupported : PushNotificationManagerState

    data object Initializing : PushNotificationManagerState

    data object NoDistributors : PushNotificationManagerState

    data object NoDistributorSelected : PushNotificationManagerState

    data object Idle : PushNotificationManagerState

    data object Enabled : PushNotificationManagerState
}

@Composable
fun PushNotificationManagerState.toReadableName(): String = when (this) {
    PushNotificationManagerState.Unsupported -> stringResource(
        CoreRes.string.settings_push_notification_state_unsupported,
    )

    PushNotificationManagerState.Initializing -> stringResource(
        CoreRes.string.settings_push_notification_state_initializing,
    )

    PushNotificationManagerState.NoDistributors -> stringResource(
        CoreRes.string.settings_push_notification_state_no_distributors,
    )

    PushNotificationManagerState.Enabled -> stringResource(CoreRes.string.settings_push_notification_state_enabled)

    PushNotificationManagerState.Idle -> stringResource(CoreRes.string.settings_push_notification_state_idle)

    PushNotificationManagerState.NoDistributorSelected ->
        stringResource(CoreRes.string.settings_push_notification_state_no_distributor_selected)
}
