package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_card
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_compact
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_distraction_free
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_full
import org.jetbrains.compose.resources.stringResource

enum class TimelineLayout {
    Full,
    DistractionFree,
    Compact,
    Card,
}

fun TimelineLayout.toInt(): Int = when (this) {
    TimelineLayout.DistractionFree -> 1
    TimelineLayout.Compact -> 2
    TimelineLayout.Card -> 3
    else -> 0
}

fun Int.toTimelineLayout(): TimelineLayout = when (this) {
    1 -> TimelineLayout.DistractionFree
    2 -> TimelineLayout.Compact
    3 -> TimelineLayout.Card
    else -> TimelineLayout.Full
}

@Composable
fun TimelineLayout.toReadableName(): String = when (this) {
    TimelineLayout.Full -> stringResource(CoreRes.string.timeline_layout_full)
    TimelineLayout.DistractionFree -> stringResource(CoreRes.string.timeline_layout_distraction_free)
    TimelineLayout.Compact -> stringResource(CoreRes.string.timeline_layout_compact)
    TimelineLayout.Card -> stringResource(CoreRes.string.timeline_layout_card)
}
