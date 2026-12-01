package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationStatusNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatusNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel

/**
 * Parameters:
 * - selected post
 */
typealias PostCallback = (PostModel) -> Unit

/**
 * Parameters:
 * - selected [UserModel]
 */
typealias UserCallback = (UserModel) -> Unit

/**
 * Parameters:
 * - current [PostModel]
 * - list of poll option indices being selected
 */
typealias PollVoteCallback = (PostModel, List<Int>) -> Unit

/**
 * Parameters:
 * - list of URLs
 * - initial index
 * - list of element indices corresponding to videos
 */
typealias OpenImageCallback = (urls: List<String>, initialIndex: Int, videoIndices: List<Int>) -> Unit

/**
 * Parameters:
 * - URL to open
 * - flag to allow opening the URL internally in the app
 */
typealias OpenUrlCallback = (url: String, allowOpenInternal: Boolean) -> Unit

/**
 * Parameters:
 * - selected [OptionId]
 */
typealias OptionCallback = (OptionId) -> Unit

/**
 * Parameters:
 * - [RelationshipStatusNextAction] next relationship status
 */
typealias RelationshipStatusCallback = (RelationshipStatusNextAction) -> Unit

/**
 * Parameters:
 * - [NotificationStatusNextAction] next notification subscription status
 */
typealias NotificationStatusCallback = (NotificationStatusNextAction) -> Unit
