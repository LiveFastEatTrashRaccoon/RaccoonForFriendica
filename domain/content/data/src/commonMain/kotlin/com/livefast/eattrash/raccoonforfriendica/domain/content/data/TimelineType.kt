package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.book
import com.livefast.eattrash.raccoonforfriendica.core.resources.cottage
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.public
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_all
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_local
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_subscriptions
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface TimelineType {
    data object All : TimelineType

    data object Subscriptions : TimelineType

    data object Local : TimelineType

    data class Circle(val circle: CircleModel? = null) : TimelineType

    data class Foreign(val otherInstance: String) : TimelineType
}

@Composable
fun TimelineType.toReadableName(): String = when (this) {
    TimelineType.All -> stringResource(CoreRes.string.timeline_all)
    TimelineType.Subscriptions -> stringResource(CoreRes.string.timeline_subscriptions)
    TimelineType.Local -> stringResource(CoreRes.string.timeline_local)
    is TimelineType.Circle -> circle?.name.orEmpty()
    is TimelineType.Foreign -> otherInstance
}

fun TimelineType.toInt(): Int = when (this) {
    TimelineType.All -> 1
    TimelineType.Subscriptions -> 2
    is TimelineType.Circle -> 3
    is TimelineType.Foreign -> 4
    else -> 0
}

fun Int.toTimelineType(): TimelineType = when (this) {
    1 -> TimelineType.All
    2 -> TimelineType.Subscriptions
    3 -> TimelineType.Circle()
    4 -> TimelineType.Foreign("")
    else -> TimelineType.Local
}

@Composable
fun TimelineType.toIcon(): ImageVector = when (this) {
    TimelineType.All -> vectorResource(CoreRes.drawable.public)
    TimelineType.Local -> vectorResource(CoreRes.drawable.cottage)
    TimelineType.Subscriptions -> vectorResource(CoreRes.drawable.book)
    is TimelineType.Circle -> (circle?.type ?: CircleType.Other).toIcon()
    is TimelineType.Foreign -> vectorResource(CoreRes.drawable.explore_fill)
}
