package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.alternate_email
import com.livefast.eattrash.raccoonforfriendica.core.resources.cottage
import com.livefast.eattrash.raccoonforfriendica.core.resources.lock
import com.livefast.eattrash.raccoonforfriendica.core.resources.lock_open
import com.livefast.eattrash.raccoonforfriendica.core.resources.public
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_local
import com.livefast.eattrash.raccoonforfriendica.core.resources.visibility_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.visibility_direct
import com.livefast.eattrash.raccoonforfriendica.core.resources.visibility_private
import com.livefast.eattrash.raccoonforfriendica.core.resources.visibility_public
import com.livefast.eattrash.raccoonforfriendica.core.resources.visibility_unlisted
import com.livefast.eattrash.raccoonforfriendica.core.resources.workspaces_fill
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface Visibility {
    // broadest visibility
    data object Public : Visibility

    // like "Public" but does not appear in timelines
    data object Unlisted : Visibility

    // only followers
    data object Private : Visibility

    // only mentions
    data object Direct : Visibility

    // only inside specific Circle
    data class Circle(val id: String? = null, val name: String? = null) : Visibility

    // like "Public" but only in local instance
    data object LocalPublic : Visibility

    // like "Unlisted" by only in local instance
    data object LocalUnlisted : Visibility
}

operator fun Visibility.compareTo(other: Visibility): Int = toSortKey().compareTo(other.toSortKey())

private fun Visibility.toSortKey() = when (this) {
    is Visibility.Circle -> 300
    Visibility.Direct -> 200
    Visibility.Private -> 300
    Visibility.Public -> 500
    Visibility.LocalPublic -> 450
    Visibility.Unlisted -> 400
    Visibility.LocalUnlisted -> 350
}

@Composable
fun Visibility.toIcon(): ImageVector = when (this) {
    Visibility.Direct -> vectorResource(CoreRes.drawable.alternate_email)
    Visibility.Private -> vectorResource(CoreRes.drawable.lock)
    Visibility.Public -> vectorResource(CoreRes.drawable.public)
    Visibility.LocalPublic -> vectorResource(CoreRes.drawable.cottage)
    Visibility.Unlisted -> vectorResource(CoreRes.drawable.lock_open)
    Visibility.LocalUnlisted -> vectorResource(CoreRes.drawable.cottage)
    is Visibility.Circle -> vectorResource(CoreRes.drawable.workspaces_fill)
}

@Composable
fun Visibility.toReadableName(): String = when (this) {
    Visibility.Direct -> stringResource(CoreRes.string.visibility_direct)

    Visibility.Private -> stringResource(CoreRes.string.visibility_private)

    Visibility.Public -> stringResource(CoreRes.string.visibility_public)

    Visibility.LocalPublic ->
        buildString {
            append(stringResource(CoreRes.string.timeline_local))
            append(" (")
            append(stringResource(CoreRes.string.visibility_public))
            append(")")
        }

    Visibility.Unlisted -> stringResource(CoreRes.string.visibility_unlisted)

    Visibility.LocalUnlisted ->
        buildString {
            append(stringResource(CoreRes.string.timeline_local))
            append(" (")
            append(stringResource(CoreRes.string.visibility_unlisted))
            append(")")
        }

    is Visibility.Circle -> name ?: stringResource(CoreRes.string.visibility_circle)
}

fun Visibility.toInt() = when (this) {
    Visibility.LocalUnlisted -> 6
    Visibility.LocalPublic -> 5
    is Visibility.Circle -> 4
    Visibility.Private -> 3
    Visibility.Direct -> 2
    Visibility.Unlisted -> 1
    Visibility.Public -> 0
}

fun Int.toVisibility(): Visibility = when (this) {
    6 -> Visibility.LocalUnlisted
    5 -> Visibility.LocalPublic
    4 -> Visibility.Circle()
    3 -> Visibility.Private
    2 -> Visibility.Direct
    1 -> Visibility.Unlisted
    else -> Visibility.Public
}
