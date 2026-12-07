package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.contentToDisplay
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.pollToDisplay
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.titleToDisplay

@Composable
internal fun CardTimelineItem(
    post: PostModel,
    modifier: Modifier = Modifier,
    actionsEnabled: Boolean = true,
    autoloadImages: Boolean = true,
    blurNsfw: Boolean = true,
    extendedSocialInfoEnabled: Boolean = false,
    maxBodyLines: Int = Int.MAX_VALUE,
    maxTitleLines: Int = Int.MAX_VALUE,
    options: List<Option> = emptyList(),
    optionsMenuOpen: Boolean = false,
    originalCreator: UserModel? = null,
    originalInReplyTo: PostModel? = null,
    pollEnabled: Boolean = true,
    reshareAndReplyVisible: Boolean = true,
    followedHashtagsVisible: Boolean = false,
    onBookmark: PostCallback? = null,
    onClick: PostCallback? = null,
    onFavorite: PostCallback? = null,
    onDislike: PostCallback? = null,
    onOpenImage: OpenImageCallback? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onOpenUser: UserCallback? = null,
    onOpenPostsQuoting: PostCallback? = null,
    onOpenUsersFavorite: PostCallback? = null,
    onOpenUsersReblog: PostCallback? = null,
    onSelectOption: OptionCallback? = null,
    onOptionsMenuToggle: ((Boolean) -> Unit)? = null,
    onPollVote: PollVoteCallback? = null,
    onReblog: PostCallback? = null,
    onReply: PostCallback? = null,
    onShowOriginal: (() -> Unit)? = null,
    onOpenQuote: PostCallback? = null,
) {
    PostCard(modifier = modifier) {
        TimelineItemScaffold(
            modifier = Modifier.padding(vertical = Spacing.s),
            post = post,
            actionsEnabled = actionsEnabled,
            autoloadImages = autoloadImages,
            extendedSocialInfoEnabled = extendedSocialInfoEnabled,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            originalCreator = originalCreator,
            originalInReplyTo = originalInReplyTo,
            reshareAndReplyVisible = reshareAndReplyVisible,
            followedHashtagsVisible = followedHashtagsVisible,
            onBookmark = onBookmark,
            onFavorite = onFavorite,
            onDislike = onDislike,
            onOpenUrl = onOpenUrl,
            onOpenUser = onOpenUser,
            onOpenPostsQuoting = onOpenPostsQuoting,
            onOpenUsersFavorite = onOpenUsersFavorite,
            onOpenUsersReblog = onOpenUsersReblog,
            onSelectOption = onSelectOption,
            onToggleOptionsMenu = onOptionsMenuToggle,
            onReblog = onReblog,
            onReply = onReply,
            onShowOriginal = onShowOriginal,
        ) {
            CardTimelineItemBody(
                post = post,
                autoloadImages = autoloadImages,
                blurNsfw = blurNsfw,
                maxTitleLines = maxTitleLines,
                maxBodyLines = maxBodyLines,
                pollEnabled = pollEnabled,
                onClick = onClick,
                onOpenUrl = onOpenUrl,
                onOpenImage = onOpenImage,
                onPollVote = onPollVote,
                onOpenQuote = onOpenQuote,
            )
        }
    }
}

@Composable
private fun CardTimelineItemBody(
    post: PostModel,
    autoloadImages: Boolean,
    blurNsfw: Boolean,
    maxTitleLines: Int,
    maxBodyLines: Int,
    pollEnabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: PostCallback? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onOpenImage: OpenImageCallback? = null,
    onPollVote: PollVoteCallback? = null,
    onOpenQuote: PostCallback? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        TimelineItemTextContent(
            title = post.titleToDisplay,
            body = post.contentToDisplay,
            emojis = post.emojis,
            hideInlineQuotes = post.quoted != null,
            autoloadImages = autoloadImages,
            maxTitleLines = maxTitleLines,
            maxBodyLines = maxBodyLines,
            onClick = onClick.bindToPost(post),
            onOpenUrl = onOpenUrl,
        )

        TimelineItemAttachments(
            attachments = post.attachmentsToDisplayWithoutInlineImages,
            blurNsfw = blurNsfw,
            autoloadImages = autoloadImages,
            sensitive = post.sensitive,
            onOpenImage = onOpenImage,
        )

        post.pollToDisplay?.also { poll ->
            PollCard(
                modifier = Modifier.fillMaxWidth(),
                poll = poll,
                emojis = post.emojis,
                enabled = pollEnabled,
                onVote = { choices ->
                    onPollVote?.invoke(post, choices)
                },
            )
        }

        TimelineItemQuotedPost(
            quotedPost = post.quoted,
            autoloadImages = autoloadImages,
            blurNsfw = blurNsfw,
            onOpenQuote = onOpenQuote,
        )
    }
}
