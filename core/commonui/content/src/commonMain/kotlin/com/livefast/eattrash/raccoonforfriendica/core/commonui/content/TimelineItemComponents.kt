package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EmojiModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.MediaType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuoteStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.TagModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.spoilerToDisplay
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun TimelineItemScaffold(
    post: PostModel,
    modifier: Modifier = Modifier,
    actionsEnabled: Boolean = true,
    autoloadImages: Boolean = true,
    extendedSocialInfoEnabled: Boolean = false,
    options: List<Option> = emptyList(),
    optionsMenuOpen: Boolean = false,
    originalCreator: UserModel? = null,
    originalInReplyTo: PostModel? = null,
    reshareAndReplyVisible: Boolean = true,
    followedHashtagsVisible: Boolean = true,
    onBookmark: PostCallback? = null,
    onFavorite: PostCallback? = null,
    onDislike: PostCallback? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onOpenUser: UserCallback? = null,
    onOpenPostsQuoting: PostCallback? = null,
    onOpenUsersFavorite: PostCallback? = null,
    onOpenUsersReblog: PostCallback? = null,
    onSelectOption: OptionCallback? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
    onReblog: PostCallback? = null,
    onReply: PostCallback? = null,
    onShowOriginal: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val contentHorizontalPadding = Spacing.s
    val spoiler = post.spoilerToDisplay.orEmpty()
    val followedHashtags =
        if (followedHashtagsVisible) {
            post.tags.filter { it.following == true }
        } else {
            emptyList()
        }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        if (reshareAndReplyVisible) {
            TimelineItemMetadata(
                modifier = Modifier.padding(horizontal = contentHorizontalPadding),
                originalCreator = originalCreator,
                originalInReplyToCreator = originalInReplyTo?.creator,
                followedHashtags = followedHashtags,
                autoloadImages = autoloadImages,
                onOpenUser = onOpenUser,
                onOpenUrl = onOpenUrl,
            )
        }

        TimelineItemHeader(
            modifier = Modifier.padding(horizontal = contentHorizontalPadding),
            user = post.creator,
            date = post.updated ?: post.created,
            scheduleDate = post.scheduled,
            platform = post.sourcePlatform,
            isEdited = post.updated != null,
            autoloadImages = autoloadImages,
            showOptionsMenu = options.isNotEmpty() && !actionsEnabled,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            onOpenUser = onOpenUser,
            onSelectOption = onSelectOption,
            onToggleOptionsMenu = onToggleOptionsMenu,
        )

        TimelineItemSpoilerContent(
            spoiler = spoiler,
            autoloadImages = autoloadImages,
            contentHorizontalPadding = contentHorizontalPadding,
            content = content,
        )

        TimelineItemFooterSection(
            reblogCount = post.reblogCount,
            favoriteCount = post.favoriteCount,
            quoteCount = post.quoteCount,
            replyCount = post.replyCount,
            dislikesCount = post.dislikesCount,
            favorite = post.favorite,
            reblogged = post.reblogged,
            bookmarked = post.bookmarked,
            disliked = post.disliked,
            lang = post.lang,
            isShowingTranslation = post.isShowingTranslation,
            translationProvider = post.translationProvider,
            translationLoading = post.translationLoading,
            extendedSocialInfoEnabled = extendedSocialInfoEnabled,
            actionsEnabled = actionsEnabled,
            options = options,
            optionsMenuOpen = optionsMenuOpen,
            contentHorizontalPadding = contentHorizontalPadding,
            onOpenPostsQuoting = onOpenPostsQuoting.bindToPost(post),
            onOpenUsersReblog = onOpenUsersReblog.bindToPost(post),
            onOpenUsersFavorite = onOpenUsersFavorite.bindToPost(post),
            onShowOriginal = onShowOriginal,
            onSelectOption = onSelectOption,
            onToggleOptionsMenu = onToggleOptionsMenu,
            onReply = onReply.bindToPost(post),
            onReblog = onReblog.bindToPost(post),
            onFavorite = onFavorite.bindToPost(post),
            onBookmark = onBookmark.bindToPost(post),
            onDislike = onDislike.bindToPost(post),
        )
    }
}

@Composable
internal fun TimelineItemMetadata(
    originalCreator: UserModel?,
    originalInReplyToCreator: UserModel?,
    followedHashtags: List<TagModel>,
    autoloadImages: Boolean,
    modifier: Modifier = Modifier,
    onOpenUser: UserCallback? = null,
    onOpenUrl: OpenUrlCallback? = null,
) {
    val hasReblogOrReply = originalCreator != null || originalInReplyToCreator != null
    if (!hasReblogOrReply && followedHashtags.isEmpty()) return

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        if (hasReblogOrReply) {
            Column {
                if (originalCreator != null) {
                    ReblogInfo(
                        user = originalCreator,
                        autoloadImages = autoloadImages,
                        onOpenUser = onOpenUser,
                    )
                }
                if (originalInReplyToCreator != null) {
                    InReplyToInfo(
                        user = originalInReplyToCreator,
                        autoloadImages = autoloadImages,
                        onOpenUser = onOpenUser,
                    )
                }
            }
        }
        if (followedHashtags.isNotEmpty()) {
            FollowedHashtagsInfo(
                tags = followedHashtags,
                onOpenTag = { tag ->
                    tag.url?.also { onOpenUrl?.invoke(it, true) }
                },
            )
        }
    }
}

@Composable
internal fun TimelineItemHeader(
    user: UserModel?,
    date: String?,
    scheduleDate: String?,
    platform: String?,
    isEdited: Boolean,
    autoloadImages: Boolean,
    showOptionsMenu: Boolean,
    options: List<Option>,
    optionsMenuOpen: Boolean,
    modifier: Modifier = Modifier,
    onOpenUser: UserCallback? = null,
    onSelectOption: OptionCallback? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContentHeader(
            modifier = Modifier.weight(1f),
            user = user,
            autoloadImages = autoloadImages,
            date = date,
            scheduleDate = scheduleDate,
            platform = platform,
            isEdited = isEdited,
            onOpenUser = onOpenUser,
        )
        if (showOptionsMenu) {
            OptionsOverflowMenu(
                options = options,
                expanded = optionsMenuOpen,
                buttonModifier =
                Modifier
                    .padding(bottom = Spacing.xs, end = Spacing.s)
                    .size(height = IconSize.m, width = IconSize.l)
                    .clearAndSetSemantics { },
                onToggle = onToggleOptionsMenu,
                onSelectOption = onSelectOption,
            )
        }
    }
}

@Composable
internal fun OptionsOverflowMenu(
    options: List<Option>,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    buttonModifier: Modifier = Modifier,
    contentDescription: String? = null,
    onToggle: ((Boolean) -> Unit)? = null,
    onSelectOption: OptionCallback? = null,
) {
    var optionsOffset by remember { mutableStateOf(Offset.Zero) }
    Box(modifier = modifier) {
        IconButton(
            modifier =
            buttonModifier.onGloballyPositioned {
                optionsOffset = it.positionInParent()
            },
            onClick = {
                onToggle?.invoke(true)
            },
        ) {
            Icon(
                modifier = Modifier.size(IconSize.s),
                imageVector = vectorResource(CoreRes.drawable.more_vert),
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        CustomDropDown(
            expanded = expanded,
            onDismiss = {
                onToggle?.invoke(false)
            },
            offset =
            with(LocalDensity.current) {
                DpOffset(
                    x = optionsOffset.x.toDp(),
                    y = optionsOffset.y.toDp(),
                )
            },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option.label)
                    },
                    onClick = {
                        onToggle?.invoke(false)
                        onSelectOption?.invoke(option.id)
                    },
                )
            }
        }
    }
}

@Composable
internal fun TimelineItemSpoilerContent(
    spoiler: String,
    autoloadImages: Boolean,
    contentHorizontalPadding: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var spoilerActive by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        if (spoiler.isNotEmpty()) {
            SpoilerCard(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = Spacing.s,
                        horizontal = contentHorizontalPadding,
                    ),
                content = spoiler,
                autoloadImages = autoloadImages,
                active = spoilerActive,
                onClick = {
                    spoilerActive = !spoilerActive
                },
            )
        }

        AnimatedVisibility(
            modifier = Modifier.padding(horizontal = contentHorizontalPadding),
            visible = spoilerActive || spoiler.isEmpty(),
        ) {
            content()
        }
    }
}

@Composable
internal fun TimelineItemTextContent(
    title: String?,
    body: String,
    emojis: List<EmojiModel>,
    hideInlineQuotes: Boolean,
    autoloadImages: Boolean,
    maxTitleLines: Int,
    maxBodyLines: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onOpenUrl: OpenUrlCallback? = null,
) {
    val openUrlAction: ((String) -> Unit)? = onOpenUrl?.let { block -> { url -> block(url, true) } }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (!title.isNullOrBlank()) {
            ContentTitle(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
                content = title,
                maxLines = maxTitleLines,
                autoloadImages = autoloadImages,
                emojis = emojis,
                onClick = onClick,
                onOpenUrl = openUrlAction,
            )
        }

        if (body.isNotBlank()) {
            ContentBody(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (title == null) {
                            Modifier
                        } else {
                            Modifier.padding(top = Spacing.xxxs)
                        },
                    ),
                content = body,
                autoloadImages = autoloadImages,
                hideInlineQuotes = hideInlineQuotes,
                maxLines = maxBodyLines,
                emojis = emojis,
                onClick = onClick,
                onOpenUrl = openUrlAction,
            )
        }
    }
}

@Composable
internal fun TimelineItemAttachments(
    attachments: List<AttachmentModel>,
    blurNsfw: Boolean,
    autoloadImages: Boolean,
    sensitive: Boolean,
    modifier: Modifier = Modifier,
    onOpenImage: OpenImageCallback? = null,
) {
    val visualAttachments = attachments.filter { it.type == MediaType.Image || it.type == MediaType.Video }
    val audioAttachments = attachments.filter { it.type == MediaType.Audio }
    if (visualAttachments.isEmpty() && audioAttachments.isEmpty()) return

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (visualAttachments.isNotEmpty()) {
            ContentVisualAttachments(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = Spacing.s,
                        bottom = Spacing.xxxs,
                    ),
                attachments = visualAttachments,
                blurNsfw = blurNsfw,
                autoloadImages = autoloadImages,
                sensitive = sensitive,
                onOpenImage = onOpenImage,
            )
        }
        if (audioAttachments.isNotEmpty()) {
            ContentAudioAttachments(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.xxxs),
                attachments = audioAttachments,
            )
        }
    }
}

@Composable
internal fun TimelineItemQuotedPost(
    quotedPost: PostModel?,
    autoloadImages: Boolean,
    blurNsfw: Boolean,
    modifier: Modifier = Modifier,
    onOpenQuote: PostCallback? = null,
) {
    val acceptedQuote = quotedPost?.takeIf { it.quoteStatus == QuoteStatus.Accepted } ?: return
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    FullTimelineItem(
        modifier =
        modifier
            .padding(top = Spacing.xs)
            .fillMaxWidth()
            .border(
                width = Dp.Hairline,
                color = ancillaryColor,
                shape = RoundedCornerShape(CornerSize.xl),
            )
            .padding(Spacing.xs)
            .then(
                onOpenQuote?.let { Modifier.clickable { it(acceptedQuote) } } ?: Modifier,
            ),
        post = acceptedQuote,
        actionsEnabled = false,
        autoloadImages = autoloadImages,
        blurNsfw = blurNsfw,
        reshareAndReplyVisible = false,
        followedHashtagsVisible = false,
        pollEnabled = false,
    )
}

@Composable
internal fun TimelineItemFooterSection(
    reblogCount: Int,
    favoriteCount: Int,
    quoteCount: Int,
    replyCount: Int,
    dislikesCount: Int,
    favorite: Boolean,
    reblogged: Boolean,
    bookmarked: Boolean,
    disliked: Boolean,
    lang: String?,
    isShowingTranslation: Boolean,
    translationProvider: String?,
    translationLoading: Boolean,
    extendedSocialInfoEnabled: Boolean,
    actionsEnabled: Boolean,
    options: List<Option>,
    optionsMenuOpen: Boolean,
    contentHorizontalPadding: Dp,
    modifier: Modifier = Modifier,
    onOpenPostsQuoting: (() -> Unit)? = null,
    onOpenUsersReblog: (() -> Unit)? = null,
    onOpenUsersFavorite: (() -> Unit)? = null,
    onShowOriginal: (() -> Unit)? = null,
    onSelectOption: OptionCallback? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
    onReply: (() -> Unit)? = null,
    onReblog: (() -> Unit)? = null,
    onFavorite: (() -> Unit)? = null,
    onBookmark: (() -> Unit)? = null,
    onDislike: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        if (extendedSocialInfoEnabled) {
            ContentExtendedSocialInfo(
                modifier =
                Modifier.padding(
                    vertical = Spacing.xs,
                    horizontal = contentHorizontalPadding,
                ),
                reblogCount = reblogCount,
                favoriteCount = favoriteCount,
                quoteCount = quoteCount,
                onOpenPostsQuoting = onOpenPostsQuoting,
                onOpenUsersReblog = onOpenUsersReblog,
                onOpenUsersFavorite = onOpenUsersFavorite,
            )
        }

        TranslationFooter(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    top = Spacing.xs,
                    end = Spacing.m,
                ),
            isShowingTranslation = isShowingTranslation,
            lang = lang,
            provider = translationProvider,
            translationLoading = translationLoading,
            onShowOriginal = onShowOriginal,
        )

        if (actionsEnabled) {
            ContentFooter(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = Spacing.xxs,
                        start = contentHorizontalPadding,
                        end = contentHorizontalPadding,
                    ),
                favoriteCount = favoriteCount,
                favorite = favorite,
                reblogCount = reblogCount,
                reblogged = reblogged,
                bookmarked = bookmarked,
                replyCount = replyCount,
                disliked = disliked,
                dislikeCount = dislikesCount,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
                onSelectOption = onSelectOption,
                onToggleOptionsMenu = onToggleOptionsMenu,
                onReply = onReply,
                onReblog = onReblog,
                onFavorite = onFavorite,
                onBookmark = onBookmark,
                onDislike = onDislike,
            )
        } else {
            Spacer(Modifier.height(Spacing.xxs))
        }
    }
}

internal fun PostCallback?.bindToPost(post: PostModel): (() -> Unit)? = if (this != null) {
    { invoke(post) }
} else {
    null
}
