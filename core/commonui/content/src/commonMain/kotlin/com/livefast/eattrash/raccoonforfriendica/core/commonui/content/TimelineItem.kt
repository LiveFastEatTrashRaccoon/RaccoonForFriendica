package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.TimelineLayout
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.original

@Composable
fun TimelineItem(
    post: PostModel,
    modifier: Modifier = Modifier,
    actionsEnabled: Boolean = true,
    pollEnabled: Boolean = true,
    extendedSocialInfoEnabled: Boolean = false,
    reshareAndReplyVisible: Boolean = true,
    followedHashtagsVisible: Boolean = true,
    blurNsfw: Boolean = true,
    autoloadImages: Boolean = true,
    maxTitleLines: Int = Int.MAX_VALUE,
    maxBodyLines: Int = Int.MAX_VALUE,
    layout: TimelineLayout = TimelineLayout.Full,
    options: List<Option> = emptyList(),
    onOpenUrl: OpenUrlCallback? = null,
    onClick: PostCallback? = null,
    onOpenUser: UserCallback? = null,
    onReply: PostCallback? = null,
    onReblog: PostCallback? = null,
    onFavorite: PostCallback? = null,
    onDislike: PostCallback? = null,
    onBookmark: PostCallback? = null,
    onOpenUsersFavorite: PostCallback? = null,
    onOpenUsersReblog: PostCallback? = null,
    onOpenImage: OpenImageCallback? = null,
    onSelectOption: OptionCallback? = null,
    onPollVote: PollVoteCallback? = null,
    onShowOriginal: (() -> Unit)? = null,
    onOpenQuote: PostCallback? = null,
) {
    val isReblog = post.reblog != null
    val isReply = post.inReplyTo != null
    val postToDisplay = post.original
    var optionsMenuOpen by remember { mutableStateOf(false) }

    val helperActions =
        buildTimelineAccessibilityActions(
            postToDisplay = postToDisplay,
            actionsEnabled = actionsEnabled,
            hasOptions = options.isNotEmpty(),
            rebloggedByUser = post.creator?.takeIf { reshareAndReplyVisible && isReblog },
            inReplyToUser = post.inReplyTo?.creator?.takeIf { reshareAndReplyVisible && isReply },
            onReply = onReply,
            onReblog = onReblog,
            onFavorite = onFavorite,
            onDislike = onDislike,
            onBookmark = onBookmark,
            onOpenUser = onOpenUser,
            onOpenOptions = { optionsMenuOpen = true },
        )

    val clickModifier =
        if (onClick != null) {
            Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                onClick(postToDisplay)
            }
        } else {
            Modifier
        }

    Box(
        modifier =
        modifier
            .then(clickModifier)
            .semantics(mergeDescendants = true) {
                if (helperActions.isNotEmpty()) {
                    customActions = helperActions
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        TimelineItemLayoutDispatch(
            layout = layout,
            post = postToDisplay,
            originalCreator = post.creator?.takeIf { isReblog },
            originalInReplyTo = post.inReplyTo?.takeIf { isReply },
            actionsEnabled = actionsEnabled,
            autoloadImages = autoloadImages,
            blurNsfw = blurNsfw,
            extendedSocialInfoEnabled = extendedSocialInfoEnabled,
            maxTitleLines = maxTitleLines,
            maxBodyLines = maxBodyLines,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            pollEnabled = pollEnabled,
            reshareAndReplyVisible = reshareAndReplyVisible,
            followedHashtagsVisible = followedHashtagsVisible,
            onBookmark = onBookmark,
            onClick = onClick,
            onFavorite = onFavorite,
            onDislike = onDislike,
            onOpenImage = onOpenImage,
            onOpenUrl = onOpenUrl,
            onOpenUser = onOpenUser,
            onOpenUsersFavorite = onOpenUsersFavorite,
            onOpenUsersReblog = onOpenUsersReblog,
            onSelectOption = onSelectOption,
            onToggleOptionsMenu = { optionsMenuOpen = it },
            onPollVote = onPollVote,
            onReblog = onReblog,
            onReply = onReply,
            onShowOriginal = onShowOriginal,
            onOpenQuote = onOpenQuote,
        )
    }
}

@Composable
private fun TimelineItemLayoutDispatch(
    layout: TimelineLayout,
    post: PostModel,
    originalCreator: UserModel?,
    originalInReplyTo: PostModel?,
    actionsEnabled: Boolean,
    autoloadImages: Boolean,
    blurNsfw: Boolean,
    extendedSocialInfoEnabled: Boolean,
    maxTitleLines: Int,
    maxBodyLines: Int,
    options: List<Option>,
    optionsMenuOpen: Boolean,
    pollEnabled: Boolean,
    reshareAndReplyVisible: Boolean,
    followedHashtagsVisible: Boolean,
    modifier: Modifier = Modifier,
    onBookmark: PostCallback? = null,
    onClick: PostCallback? = null,
    onFavorite: PostCallback? = null,
    onDislike: PostCallback? = null,
    onOpenImage: OpenImageCallback? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onOpenUser: UserCallback? = null,
    onOpenUsersFavorite: PostCallback? = null,
    onOpenUsersReblog: PostCallback? = null,
    onSelectOption: OptionCallback? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
    onPollVote: PollVoteCallback? = null,
    onReblog: PostCallback? = null,
    onReply: PostCallback? = null,
    onShowOriginal: (() -> Unit)? = null,
    onOpenQuote: PostCallback? = null,
) {
    when (layout) {
        TimelineLayout.Full, TimelineLayout.Card ->
            TimelineItemStandardLayout(
                modifier = modifier,
                isCard = layout == TimelineLayout.Card,
                post = post,
                originalCreator = originalCreator,
                originalInReplyTo = originalInReplyTo,
                actionsEnabled = actionsEnabled,
                autoloadImages = autoloadImages,
                blurNsfw = blurNsfw,
                extendedSocialInfoEnabled = extendedSocialInfoEnabled,
                maxTitleLines = maxTitleLines,
                maxBodyLines = maxBodyLines,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
                pollEnabled = pollEnabled,
                reshareAndReplyVisible = reshareAndReplyVisible,
                followedHashtagsVisible = followedHashtagsVisible,
                onBookmark = onBookmark,
                onClick = onClick,
                onFavorite = onFavorite,
                onDislike = onDislike,
                onOpenImage = onOpenImage,
                onOpenUrl = onOpenUrl,
                onOpenUser = onOpenUser,
                onOpenUsersFavorite = onOpenUsersFavorite,
                onOpenUsersReblog = onOpenUsersReblog,
                onSelectOption = onSelectOption,
                onToggleOptionsMenu = onToggleOptionsMenu,
                onPollVote = onPollVote,
                onReblog = onReblog,
                onReply = onReply,
                onShowOriginal = onShowOriginal,
                onOpenQuote = onOpenQuote,
            )

        TimelineLayout.Compact, TimelineLayout.DistractionFree ->
            TimelineItemAlternateLayout(
                modifier = modifier,
                isCompact = layout == TimelineLayout.Compact,
                post = post,
                originalCreator = originalCreator,
                originalInReplyTo = originalInReplyTo,
                actionsEnabled = actionsEnabled,
                autoloadImages = autoloadImages,
                blurNsfw = blurNsfw,
                extendedSocialInfoEnabled = extendedSocialInfoEnabled,
                maxTitleLines = maxTitleLines,
                maxBodyLines = maxBodyLines,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
                pollEnabled = pollEnabled,
                reshareAndReplyVisible = reshareAndReplyVisible,
                followedHashtagsVisible = followedHashtagsVisible,
                onBookmark = onBookmark,
                onClick = onClick,
                onFavorite = onFavorite,
                onDislike = onDislike,
                onOpenImage = onOpenImage,
                onOpenUrl = onOpenUrl,
                onOpenUser = onOpenUser,
                onOpenUsersFavorite = onOpenUsersFavorite,
                onOpenUsersReblog = onOpenUsersReblog,
                onSelectOption = onSelectOption,
                onToggleOptionsMenu = onToggleOptionsMenu,
                onPollVote = onPollVote,
                onReblog = onReblog,
                onReply = onReply,
                onShowOriginal = onShowOriginal,
                onOpenQuote = onOpenQuote,
            )
    }
}

@Composable
private fun TimelineItemStandardLayout(
    isCard: Boolean,
    post: PostModel,
    originalCreator: UserModel?,
    originalInReplyTo: PostModel?,
    actionsEnabled: Boolean,
    autoloadImages: Boolean,
    blurNsfw: Boolean,
    extendedSocialInfoEnabled: Boolean,
    maxTitleLines: Int,
    maxBodyLines: Int,
    options: List<Option>,
    optionsMenuOpen: Boolean,
    pollEnabled: Boolean,
    reshareAndReplyVisible: Boolean,
    followedHashtagsVisible: Boolean,
    modifier: Modifier = Modifier,
    onBookmark: PostCallback? = null,
    onClick: PostCallback? = null,
    onFavorite: PostCallback? = null,
    onDislike: PostCallback? = null,
    onOpenImage: OpenImageCallback? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onOpenUser: UserCallback? = null,
    onOpenUsersFavorite: PostCallback? = null,
    onOpenUsersReblog: PostCallback? = null,
    onSelectOption: OptionCallback? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
    onPollVote: PollVoteCallback? = null,
    onReblog: PostCallback? = null,
    onReply: PostCallback? = null,
    onShowOriginal: (() -> Unit)? = null,
    onOpenQuote: PostCallback? = null,
) {
    if (isCard) {
        CardTimelineItem(
            modifier = modifier,
            actionsEnabled = actionsEnabled,
            autoloadImages = autoloadImages,
            blurNsfw = blurNsfw,
            post = post,
            extendedSocialInfoEnabled = extendedSocialInfoEnabled,
            originalCreator = originalCreator,
            originalInReplyTo = originalInReplyTo,
            maxBodyLines = maxBodyLines,
            maxTitleLines = maxTitleLines,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            pollEnabled = pollEnabled,
            reshareAndReplyVisible = reshareAndReplyVisible,
            followedHashtagsVisible = followedHashtagsVisible,
            onBookmark = onBookmark,
            onClick = onClick,
            onFavorite = onFavorite,
            onDislike = onDislike,
            onOpenImage = onOpenImage,
            onOpenUrl = onOpenUrl,
            onOpenUser = onOpenUser,
            onOpenUsersFavorite = onOpenUsersFavorite,
            onOpenUsersReblog = onOpenUsersReblog,
            onSelectOption = onSelectOption,
            onOptionsMenuToggle = onToggleOptionsMenu,
            onPollVote = onPollVote,
            onReblog = onReblog,
            onReply = onReply,
            onShowOriginal = onShowOriginal,
            onOpenQuote = onOpenQuote,
        )
    } else {
        FullTimelineItem(
            modifier = modifier,
            actionsEnabled = actionsEnabled,
            autoloadImages = autoloadImages,
            blurNsfw = blurNsfw,
            post = post,
            extendedSocialInfoEnabled = extendedSocialInfoEnabled,
            originalCreator = originalCreator,
            originalInReplyTo = originalInReplyTo,
            maxBodyLines = maxBodyLines,
            maxTitleLines = maxTitleLines,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            pollEnabled = pollEnabled,
            reshareAndReplyVisible = reshareAndReplyVisible,
            followedHashtagsVisible = followedHashtagsVisible,
            onBookmark = onBookmark,
            onClick = onClick,
            onFavorite = onFavorite,
            onDislike = onDislike,
            onOpenImage = onOpenImage,
            onOpenUrl = onOpenUrl,
            onOpenUser = onOpenUser,
            onOpenUsersFavorite = onOpenUsersFavorite,
            onOpenUsersReblog = onOpenUsersReblog,
            onSelectOption = onSelectOption,
            onToggleOptionsMenu = onToggleOptionsMenu,
            onPollVote = onPollVote,
            onReblog = onReblog,
            onReply = onReply,
            onShowOriginal = onShowOriginal,
            onOpenQuote = onOpenQuote,
        )
    }
}

@Composable
private fun TimelineItemAlternateLayout(
    isCompact: Boolean,
    post: PostModel,
    originalCreator: UserModel?,
    originalInReplyTo: PostModel?,
    actionsEnabled: Boolean,
    autoloadImages: Boolean,
    blurNsfw: Boolean,
    extendedSocialInfoEnabled: Boolean,
    maxTitleLines: Int,
    maxBodyLines: Int,
    options: List<Option>,
    optionsMenuOpen: Boolean,
    pollEnabled: Boolean,
    reshareAndReplyVisible: Boolean,
    followedHashtagsVisible: Boolean,
    modifier: Modifier = Modifier,
    onBookmark: PostCallback? = null,
    onClick: PostCallback? = null,
    onFavorite: PostCallback? = null,
    onDislike: PostCallback? = null,
    onOpenImage: OpenImageCallback? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onOpenUser: UserCallback? = null,
    onOpenUsersFavorite: PostCallback? = null,
    onOpenUsersReblog: PostCallback? = null,
    onSelectOption: OptionCallback? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
    onPollVote: PollVoteCallback? = null,
    onReblog: PostCallback? = null,
    onReply: PostCallback? = null,
    onShowOriginal: (() -> Unit)? = null,
    onOpenQuote: PostCallback? = null,
) {
    if (isCompact) {
        CompactTimelineItem(
            modifier = modifier,
            actionsEnabled = actionsEnabled,
            autoloadImages = autoloadImages,
            blurNsfw = blurNsfw,
            post = post,
            extendedSocialInfoEnabled = extendedSocialInfoEnabled,
            originalCreator = originalCreator,
            originalInReplyTo = originalInReplyTo,
            maxBodyLines = maxBodyLines,
            maxTitleLines = maxTitleLines,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            pollEnabled = pollEnabled,
            reshareAndReplyVisible = reshareAndReplyVisible,
            followedHashtagsVisible = followedHashtagsVisible,
            onBookmark = onBookmark,
            onClick = onClick,
            onFavorite = onFavorite,
            onDislike = onDislike,
            onOpenImage = onOpenImage,
            onOpenUrl = onOpenUrl,
            onOpenUser = onOpenUser,
            onOpenUsersFavorite = onOpenUsersFavorite,
            onOpenUsersReblog = onOpenUsersReblog,
            onSelectOption = onSelectOption,
            onToggleOptionsMenu = onToggleOptionsMenu,
            onPollVote = onPollVote,
            onReblog = onReblog,
            onReply = onReply,
            onShowOriginal = onShowOriginal,
            onOpenQuote = onOpenQuote,
        )
    } else {
        DistractionFreeTimelineItem(
            modifier = modifier,
            actionsEnabled = actionsEnabled,
            autoloadImages = autoloadImages,
            post = post,
            originalCreator = originalCreator,
            originalInReplyTo = originalInReplyTo,
            maxBodyLines = maxBodyLines,
            maxTitleLines = maxTitleLines,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            reshareAndReplyVisible = reshareAndReplyVisible,
            followedHashtagsVisible = followedHashtagsVisible,
            onBookmark = onBookmark,
            onClick = onClick,
            onFavorite = onFavorite,
            onDislike = onDislike,
            onOpenUrl = onOpenUrl,
            onOpenUser = onOpenUser,
            onSelectOption = onSelectOption,
            onToggleOptionsMenu = onToggleOptionsMenu,
            onReblog = onReblog,
            onReply = onReply,
            onShowOriginal = onShowOriginal,
            onOpenQuote = onOpenQuote,
        )
    }
}
