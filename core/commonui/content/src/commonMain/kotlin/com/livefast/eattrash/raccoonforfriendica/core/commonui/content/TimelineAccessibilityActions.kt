package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.CustomAccessibilityAction
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_to_bookmarks
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_to_favorites
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_dislike
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_reblog
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove_dislike
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove_from_bookmarks
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove_from_favorites
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_reply
import com.livefast.eattrash.raccoonforfriendica.core.resources.post_by
import com.livefast.eattrash.raccoonforfriendica.core.resources.post_in_reply_to
import com.livefast.eattrash.raccoonforfriendica.core.resources.post_reblogged_by
import com.livefast.eattrash.raccoonforfriendica.core.resources.post_title
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun buildTimelineAccessibilityActions(
    postToDisplay: PostModel,
    actionsEnabled: Boolean,
    hasOptions: Boolean,
    rebloggedByUser: UserModel? = null,
    inReplyToUser: UserModel? = null,
    onReply: PostCallback? = null,
    onReblog: PostCallback? = null,
    onFavorite: PostCallback? = null,
    onDislike: PostCallback? = null,
    onBookmark: PostCallback? = null,
    onOpenUser: UserCallback? = null,
    onOpenOptions: (() -> Unit)? = null,
): List<CustomAccessibilityAction> {
    val interactionActions =
        if (actionsEnabled) {
            buildPostInteractionActions(
                postToDisplay = postToDisplay,
                onReply = onReply,
                onReblog = onReblog,
                onFavorite = onFavorite,
                onDislike = onDislike,
                onBookmark = onBookmark,
            )
        } else {
            emptyList()
        }
    val navigationActions =
        buildPostNavigationActions(
            author = postToDisplay.creator,
            rebloggedByUser = rebloggedByUser,
            inReplyToUser = inReplyToUser,
            hasOptions = hasOptions,
            onOpenUser = onOpenUser,
            onOpenOptions = onOpenOptions,
        )
    return interactionActions + navigationActions
}

@Composable
private fun buildPostInteractionActions(
    postToDisplay: PostModel,
    onReply: PostCallback?,
    onReblog: PostCallback?,
    onFavorite: PostCallback?,
    onDislike: PostCallback?,
    onBookmark: PostCallback?,
): List<CustomAccessibilityAction> {
    val replyLabel = formatCountActionLabel(stringResource(CoreRes.string.action_reply), postToDisplay.replyCount)
    val reblogLabel = formatCountActionLabel(stringResource(CoreRes.string.action_reblog), postToDisplay.reblogCount)
    val favoriteBase =
        if (postToDisplay.favorite) {
            stringResource(CoreRes.string.action_remove_from_favorites)
        } else {
            stringResource(CoreRes.string.action_add_to_favorites)
        }
    val favoriteLabel = formatCountActionLabel(favoriteBase, postToDisplay.favoriteCount)
    val dislikeBase =
        if (postToDisplay.disliked) {
            stringResource(CoreRes.string.action_remove_dislike)
        } else {
            stringResource(CoreRes.string.action_dislike)
        }
    val dislikeLabel = formatCountActionLabel(dislikeBase, postToDisplay.dislikesCount)
    val bookmarkLabel =
        if (postToDisplay.bookmarked) {
            stringResource(CoreRes.string.action_remove_from_bookmarks)
        } else {
            stringResource(CoreRes.string.action_add_to_bookmarks)
        }

    return buildList {
        addPostAction(replyLabel, postToDisplay, onReply)
        addPostAction(reblogLabel, postToDisplay, onReblog)
        addPostAction(favoriteLabel, postToDisplay, onFavorite)
        addPostAction(dislikeLabel, postToDisplay, onDislike)
        addPostAction(bookmarkLabel, postToDisplay, onBookmark)
    }
}

@Composable
private fun buildPostNavigationActions(
    author: UserModel?,
    rebloggedByUser: UserModel?,
    inReplyToUser: UserModel?,
    hasOptions: Boolean,
    onOpenUser: UserCallback?,
    onOpenOptions: (() -> Unit)?,
): List<CustomAccessibilityAction> {
    val rebloggedLabel = formatUserActionLabel(rebloggedByUser, stringResource(CoreRes.string.post_reblogged_by))
    val inReplyToLabel = formatUserActionLabel(inReplyToUser, stringResource(CoreRes.string.post_in_reply_to))
    val authorSuffix = "${stringResource(CoreRes.string.post_title)} ${stringResource(CoreRes.string.post_by)}"
    val userLabel = formatUserActionLabel(author, authorSuffix)
    val optionsLabel = stringResource(CoreRes.string.action_open_options)

    return buildList {
        if (rebloggedByUser != null && onOpenUser != null) {
            add(
                CustomAccessibilityAction(label = rebloggedLabel) {
                    onOpenUser(rebloggedByUser)
                    true
                },
            )
        }
        if (inReplyToUser != null && onOpenUser != null) {
            add(
                CustomAccessibilityAction(label = inReplyToLabel) {
                    onOpenUser(inReplyToUser)
                    true
                },
            )
        }
        if (onOpenUser != null) {
            add(
                CustomAccessibilityAction(label = userLabel) {
                    author?.let { onOpenUser(it) }
                    true
                },
            )
        }
        if (hasOptions && onOpenOptions != null) {
            add(
                CustomAccessibilityAction(label = optionsLabel) {
                    onOpenOptions()
                    true
                },
            )
        }
    }
}

private fun MutableList<CustomAccessibilityAction>.addPostAction(
    label: String,
    post: PostModel,
    callback: PostCallback?,
) {
    if (callback != null) {
        add(
            CustomAccessibilityAction(label = label) {
                callback(post)
                true
            },
        )
    }
}

private fun formatCountActionLabel(baseLabel: String, count: Int): String = buildString {
    append(baseLabel)
    if (count > 0) {
        append(": ")
        append(count)
    }
}

private fun formatUserActionLabel(user: UserModel?, suffix: String): String = buildString {
    val name = user?.let { it.displayName ?: it.handle }.orEmpty()
    if (name.isNotEmpty()) {
        append(name)
        append(": ")
    }
    append(suffix)
}
