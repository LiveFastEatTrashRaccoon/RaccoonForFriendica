package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.notifications
import com.livefast.eattrash.raccoonforfriendica.core.resources.notifications_active
import org.jetbrains.compose.resources.vectorResource

sealed interface NotificationStatus {
    data object Enabled : NotificationStatus

    data object Disabled : NotificationStatus
}

fun RelationshipModel.toNotificationStatus(): NotificationStatus? = when {
    !following -> null
    notifying -> NotificationStatus.Enabled
    else -> NotificationStatus.Disabled
}

@Composable
fun NotificationStatus.toIcon(): ImageVector = when (this) {
    NotificationStatus.Disabled -> vectorResource(CoreRes.drawable.notifications)
    NotificationStatus.Enabled -> vectorResource(CoreRes.drawable.notifications_active)
}
