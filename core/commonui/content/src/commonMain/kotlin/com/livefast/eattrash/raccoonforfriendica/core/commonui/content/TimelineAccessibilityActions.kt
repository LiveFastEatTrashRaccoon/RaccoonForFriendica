package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.CustomAccessibilityAction
import com.livefast.eattrash.raccoonforfriendica.core.l10n.LocalStrings
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel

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
    val replyLabel = formatCountActionLabel(LocalStrings.current.actionReply, postToDisplay.replyCount)
    val reblogLabel = formatCountActionLabel(LocalStrings.current.actionReblog, postToDisplay.reblogCount)
    val favoriteBase =
        if (postToDisplay.favorite) {
            LocalStrings.current.actionRemoveFromFavorites
        } else {
            LocalStrings.current.actionAddToFavorites
        }
    val favoriteLabel = formatCountActionLabel(favoriteBase, postToDisplay.favoriteCount)
    val dislikeBase =
        if (postToDisplay.disliked) {
            LocalStrings.current.actionRemoveDislike
        } else {
            LocalStrings.current.actionDislike
        }
    val dislikeLabel = formatCountActionLabel(dislikeBase, postToDisplay.dislikesCount)
    val bookmarkLabel =
        if (postToDisplay.bookmarked) {
            LocalStrings.current.actionRemoveFromBookmarks
        } else {
            LocalStrings.current.actionAddToBookmarks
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
    val rebloggedLabel = formatUserActionLabel(rebloggedByUser, LocalStrings.current.rebloggedBy)
    val inReplyToLabel = formatUserActionLabel(inReplyToUser, LocalStrings.current.inReplyTo)
    val authorSuffix = "${LocalStrings.current.postTitle} ${LocalStrings.current.postBy}"
    val userLabel = formatUserActionLabel(author, authorSuffix)
    val optionsLabel = LocalStrings.current.actionOpenOptions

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
