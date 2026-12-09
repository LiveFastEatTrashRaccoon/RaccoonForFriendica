package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_follow
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_send_follow_request
import com.livefast.eattrash.raccoonforfriendica.core.resources.relationship_status_following
import com.livefast.eattrash.raccoonforfriendica.core.resources.relationship_status_follows_you
import com.livefast.eattrash.raccoonforfriendica.core.resources.relationship_status_mutual
import com.livefast.eattrash.raccoonforfriendica.core.resources.relationship_status_requested_to_other
import com.livefast.eattrash.raccoonforfriendica.core.resources.relationship_status_requested_to_you
import org.jetbrains.compose.resources.stringResource

sealed interface RelationshipStatus {
    data object MutualFollow : RelationshipStatus

    data object Following : RelationshipStatus

    data object FollowsYou : RelationshipStatus

    data object RequestedToOther : RelationshipStatus

    data object RequestedToYou : RelationshipStatus

    data object Undetermined : RelationshipStatus
}

fun RelationshipModel.toStatus(): RelationshipStatus = when {
    following && followedBy -> RelationshipStatus.MutualFollow
    following -> RelationshipStatus.Following
    followedBy -> RelationshipStatus.FollowsYou
    requested -> RelationshipStatus.RequestedToOther
    requestedBy -> RelationshipStatus.RequestedToYou
    else -> RelationshipStatus.Undetermined
}

@Composable
fun RelationshipStatus.toReadableName(userLocked: Boolean = false): String = when {
    this == RelationshipStatus.Following -> stringResource(CoreRes.string.relationship_status_following)
    this == RelationshipStatus.FollowsYou -> stringResource(CoreRes.string.relationship_status_follows_you)
    this == RelationshipStatus.MutualFollow -> stringResource(CoreRes.string.relationship_status_mutual)
    this == RelationshipStatus.RequestedToOther -> stringResource(CoreRes.string.relationship_status_requested_to_other)
    this == RelationshipStatus.RequestedToYou -> stringResource(CoreRes.string.relationship_status_requested_to_you)
    userLocked -> stringResource(CoreRes.string.action_send_follow_request)
    else -> stringResource(CoreRes.string.action_follow)
}

@Composable
fun RelationshipStatus.isProminent(): Boolean = when (this) {
    RelationshipStatus.Following -> false
    RelationshipStatus.FollowsYou -> false
    RelationshipStatus.MutualFollow -> false
    RelationshipStatus.RequestedToOther -> false
    RelationshipStatus.RequestedToYou -> true
    RelationshipStatus.Undetermined -> true
}
