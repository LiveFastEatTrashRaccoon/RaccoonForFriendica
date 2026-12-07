package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.TimelineLayout
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.original

@Composable
fun TimelineReplyItem(
    post: PostModel,
    modifier: Modifier = Modifier,
    actionsEnabled: Boolean = true,
    pollEnabled: Boolean = true,
    extendedSocialInfoEnabled: Boolean = false,
    blurNsfw: Boolean = true,
    autoloadImages: Boolean = true,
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
    val postToDisplay = post.original
    val depthZeroBased = (post.depth - 1).coerceAtLeast(0)
    val themeRepository = LocalUiDeps.current.themeRepository
    val barWidth = 3.dp
    val barColor = themeRepository.getCommentBarColor(depthZeroBased)
    var barHeight by remember { mutableStateOf(0.dp) }
    val indentAmount = Spacing.s + (barWidth + Spacing.s) * depthZeroBased
    val localDensity = LocalDensity.current
    var optionsMenuOpen by remember { mutableStateOf(false) }

    val helperActions =
        buildTimelineAccessibilityActions(
            postToDisplay = postToDisplay,
            actionsEnabled = actionsEnabled,
            hasOptions = options.isNotEmpty(),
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
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            Box(
                modifier =
                Modifier
                    .padding(start = indentAmount)
                    .size(width = barWidth, height = barHeight)
                    .background(
                        color = barColor,
                        shape = RoundedCornerShape(barWidth / 2),
                    ),
            )

            TimelineReplyContent(
                modifier =
                Modifier.onGloballyPositioned {
                    barHeight =
                        with(localDensity) {
                            it.size
                                .toSize()
                                .height
                                .toDp()
                        }
                },
                layout = layout,
                post = postToDisplay,
                actionsEnabled = actionsEnabled,
                autoloadImages = autoloadImages,
                blurNsfw = blurNsfw,
                extendedSocialInfoEnabled = extendedSocialInfoEnabled,
                pollEnabled = pollEnabled,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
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
}

@Composable
private fun TimelineReplyContent(
    layout: TimelineLayout,
    post: PostModel,
    actionsEnabled: Boolean,
    autoloadImages: Boolean,
    blurNsfw: Boolean,
    extendedSocialInfoEnabled: Boolean,
    pollEnabled: Boolean,
    options: List<Option>,
    optionsMenuOpen: Boolean,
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
            FullTimelineItem(
                modifier = modifier,
                actionsEnabled = actionsEnabled,
                autoloadImages = autoloadImages,
                blurNsfw = blurNsfw,
                post = post,
                extendedSocialInfoEnabled = extendedSocialInfoEnabled,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
                pollEnabled = pollEnabled,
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

        TimelineLayout.DistractionFree ->
            DistractionFreeTimelineItem(
                modifier = modifier,
                actionsEnabled = actionsEnabled,
                autoloadImages = autoloadImages,
                post = post,
                extendedSocialInfoEnabled = extendedSocialInfoEnabled,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
                onBookmark = onBookmark,
                onClick = onClick,
                onFavorite = onFavorite,
                onDislike = onDislike,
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

        TimelineLayout.Compact ->
            CompactTimelineItem(
                modifier = modifier,
                actionsEnabled = actionsEnabled,
                autoloadImages = autoloadImages,
                blurNsfw = blurNsfw,
                post = post,
                extendedSocialInfoEnabled = extendedSocialInfoEnabled,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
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
