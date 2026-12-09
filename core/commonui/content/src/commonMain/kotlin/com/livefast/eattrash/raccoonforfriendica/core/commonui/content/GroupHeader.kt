package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_follower
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EmojiModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import org.jetbrains.compose.resources.pluralStringResource

private val GROUP_AVATAR_SIZE = 50.dp

@Composable
fun GroupHeader(
    user: UserModel?,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
    onOpenImage: ((String) -> Unit)? = null,
    onOpenFollowers: (() -> Unit)? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onRelationshipClick: RelationshipStatusCallback? = null,
) {
    val avatar = user?.avatar.orEmpty()
    val relationshipStatus = user?.relationshipStatus

    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            GroupHeaderAvatar(
                avatarUrl = avatar,
                fallbackTitle = user?.displayName ?: user?.handle ?: "?",
                avatarSize = GROUP_AVATAR_SIZE,
                autoloadImages = autoloadImages,
                onOpenImage = onOpenImage,
            )

            GroupHeaderInfo(
                modifier = Modifier.weight(1f),
                displayName = (user?.displayName ?: user?.username).orEmpty(),
                handle = (user?.handle ?: user?.username).orEmpty(),
                followersCount = user?.followers ?: 0,
                emojis = user?.emojis.orEmpty(),
                autoloadImages = autoloadImages,
                onOpenFollowers = onOpenFollowers,
            )

            if (relationshipStatus != null) {
                UserRelationshipButton(
                    status = relationshipStatus,
                    locked = user.locked,
                    pending = user.relationshipStatusPending,
                    onClick = onRelationshipClick,
                )
            }
        }

        val bio = user?.bio.orEmpty()
        if (bio.isNotEmpty()) {
            ContentBody(
                content = bio,
                emojis = user?.emojis.orEmpty(),
                onOpenUrl = onOpenUrl?.let { block -> { url -> block(url, true) } },
            )
        }
    }
}

@Composable
private fun GroupHeaderAvatar(
    avatarUrl: String,
    fallbackTitle: String,
    avatarSize: Dp,
    autoloadImages: Boolean,
    modifier: Modifier = Modifier,
    onOpenImage: ((String) -> Unit)? = null,
) {
    if (avatarUrl.isNotEmpty() && autoloadImages) {
        val sharedTransitionScope = LocalUiDeps.current.navigationCoordinator.getSharedTransitionScope()
        val animatedVisibilityScope = LocalNavAnimatedContentScope.current
        with(sharedTransitionScope) {
            CustomImage(
                modifier =
                modifier
                    .size(avatarSize)
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(key = avatarUrl),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                    )
                    .clip(RoundedCornerShape(avatarSize / 2))
                    .then(onOpenImage?.let { Modifier.clickable(onClick = { it(avatarUrl) }) } ?: Modifier),
                url = avatarUrl,
                quality = FilterQuality.Low,
                contentScale = ContentScale.Crop,
            )
        }
    } else {
        PlaceholderImage(
            modifier = modifier,
            size = avatarSize,
            title = fallbackTitle,
        )
    }
}

@Composable
private fun GroupHeaderInfo(
    displayName: String,
    handle: String,
    followersCount: Int,
    emojis: List<EmojiModel>,
    autoloadImages: Boolean,
    modifier: Modifier = Modifier,
    onOpenFollowers: (() -> Unit)? = null,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        TextWithCustomEmojis(
            text = displayName,
            emojis = emojis,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            autoloadImages = autoloadImages,
            color = fullColor,
        )

        Text(
            text = handle,
            style = MaterialTheme.typography.bodyMedium,
            color = ancillaryColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            modifier =
            Modifier
                .clip(RoundedCornerShape(CornerSize.s))
                .then(
                    if (followersCount > 0 && onOpenFollowers != null) {
                        Modifier.clickable(onClick = onOpenFollowers)
                    } else {
                        Modifier
                    },
                ),
            text = pluralStringResource(CoreRes.plurals.account_follower, followersCount, followersCount),
            style = MaterialTheme.typography.labelMedium,
            color = ancillaryColor,
        )
    }
}

@Composable
@Preview
private fun GroupHeaderPreview() {
    PreviewWrapper {
        GroupHeader(
            modifier = Modifier.background(MaterialTheme.colorScheme.surface),
            user = UserModel(
                id = "1",
                displayName = "Android Devs",
                handle = "!android@poliverso.org",
                bio = "A community for Android developers to discuss the platform.",
                followers = 1337,
                group = true,
                following = 42,
                relationshipStatus = RelationshipStatus.Following,
                notificationStatus = NotificationStatus.Enabled,
            ),
        )
    }
}
