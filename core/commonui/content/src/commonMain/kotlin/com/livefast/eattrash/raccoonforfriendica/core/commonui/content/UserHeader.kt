package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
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
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_following
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_title
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassEqualOrAbove
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EmojiModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val USER_AVATAR_SIZE = 110.dp
private const val DESKTOP_BANNER_ASPECT_RATIO = 4f
private const val MOBILE_BANNER_ASPECT_RATIO = 16f / 9f
private const val BANNER_BOTTOM_PADDING_FACTOR = 0.8f
private const val AVATAR_OFFSET_FACTOR = 0.1f

@Composable
fun UserHeader(
    user: UserModel?,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
    editButtonEnabled: Boolean = false,
    onOpenImage: ((String) -> Unit)? = null,
    onOpenFollowers: (() -> Unit)? = null,
    onOpenFollowing: (() -> Unit)? = null,
    onOpenUrl: OpenUrlCallback? = null,
    onRelationshipClick: RelationshipStatusCallback? = null,
    onNotificationsClick: NotificationStatusCallback? = null,
    onEditClick: (() -> Unit)? = null,
) {
    val isDesktop = isWidthSizeClassEqualOrAbove(WindowWidthSizeClass.Expanded)
    val avatarSize = USER_AVATAR_SIZE

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 1000.dp),
        ) {
            Box {
                UserHeaderBanner(
                    bannerUrl = user?.header.orEmpty(),
                    autoloadImages = autoloadImages,
                    isDesktop = isDesktop,
                    avatarSize = avatarSize,
                    onOpenImage = onOpenImage,
                )

                Row(
                    modifier =
                    Modifier
                        .align(Alignment.BottomStart)
                        .offset(y = -avatarSize * AVATAR_OFFSET_FACTOR)
                        .padding(horizontal = Spacing.m),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    UserHeaderAvatar(
                        avatarUrl = user?.avatar.orEmpty(),
                        fallbackTitle = user?.displayName ?: user?.handle ?: "?",
                        avatarSize = avatarSize,
                        autoloadImages = autoloadImages,
                        onOpenImage = onOpenImage,
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                        horizontalAlignment = Alignment.End,
                    ) {
                        UserHeaderFollowStats(
                            followersCount = user?.followers ?: 0,
                            followingCount = user?.following ?: 0,
                            onOpenFollowers = onOpenFollowers,
                            onOpenFollowing = onOpenFollowing,
                        )

                        UserHeaderActionButtons(
                            notificationStatus = user?.notificationStatus,
                            notificationPending = user?.notificationStatusPending == true,
                            relationshipStatus = user?.relationshipStatus,
                            relationshipPending = user?.relationshipStatusPending == true,
                            locked = user?.locked == true,
                            editButtonEnabled = editButtonEnabled,
                            onNotificationsClick = onNotificationsClick,
                            onRelationshipClick = onRelationshipClick,
                            onEditClick = onEditClick,
                        )
                    }
                }
            }

            UserHeaderIdentity(
                modifier = Modifier.padding(horizontal = Spacing.s),
                displayName = (user?.displayName ?: user?.username).orEmpty(),
                handle = (user?.handle ?: user?.username).orEmpty(),
                bio = user?.bio,
                emojis = user?.emojis.orEmpty(),
                autoloadImages = autoloadImages,
                onOpenUrl = onOpenUrl,
            )
        }
    }
}

@Composable
private fun UserHeaderBanner(
    bannerUrl: String,
    autoloadImages: Boolean,
    isDesktop: Boolean,
    avatarSize: Dp,
    modifier: Modifier = Modifier,
    onOpenImage: ((String) -> Unit)? = null,
) {
    val sharedTransitionScope = LocalUiDeps.current.navigationCoordinator.getSharedTransitionScope()
    val animatedVisibilityScope = LocalNavAnimatedContentScope.current

    with(sharedTransitionScope) {
        CustomImage(
            modifier =
            modifier
                .padding(bottom = avatarSize * BANNER_BOTTOM_PADDING_FACTOR)
                .aspectRatio(if (isDesktop) DESKTOP_BANNER_ASPECT_RATIO else MOBILE_BANNER_ASPECT_RATIO)
                .then(
                    if (bannerUrl.isNotBlank()) {
                        Modifier.sharedElement(
                            sharedContentState = rememberSharedContentState(key = bannerUrl),
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    } else {
                        Modifier
                    },
                )
                .then(
                    if (bannerUrl.isNotBlank() && onOpenImage != null) {
                        Modifier.clickable { onOpenImage(bannerUrl) }
                    } else {
                        Modifier
                    },
                ),
            url = bannerUrl,
            autoload = autoloadImages,
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
private fun UserHeaderAvatar(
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
                    .then(
                        onOpenImage?.let { Modifier.clickable { it(avatarUrl) } } ?: Modifier,
                    ),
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
private fun UserHeaderFollowStats(
    followersCount: Int,
    followingCount: Int,
    modifier: Modifier = Modifier,
    onOpenFollowers: (() -> Unit)? = null,
    onOpenFollowing: (() -> Unit)? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier =
            Modifier
                .clip(RoundedCornerShape(CornerSize.xl))
                .then(
                    if (followersCount > 0 && onOpenFollowers != null) {
                        Modifier.clickable(onClick = onOpenFollowers)
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = Spacing.s),
            text = pluralStringResource(CoreRes.plurals.account_follower, followersCount, followersCount),
            style = MaterialTheme.typography.labelMedium,
            color = ancillaryColor,
        )
        Text(
            text = "•",
            style = MaterialTheme.typography.labelMedium,
            color = ancillaryColor,
        )
        Text(
            modifier =
            Modifier
                .clip(RoundedCornerShape(CornerSize.xl))
                .then(
                    if (followingCount > 0 && onOpenFollowing != null) {
                        Modifier.clickable(onClick = onOpenFollowing)
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = Spacing.s),
            text = pluralStringResource(CoreRes.plurals.account_following, followingCount, followingCount),
            style = MaterialTheme.typography.labelMedium,
            color = ancillaryColor,
        )
    }
}

@Composable
private fun UserHeaderActionButtons(
    notificationStatus: NotificationStatus?,
    notificationPending: Boolean,
    relationshipStatus: RelationshipStatus?,
    relationshipPending: Boolean,
    locked: Boolean,
    editButtonEnabled: Boolean,
    modifier: Modifier = Modifier,
    onNotificationsClick: NotificationStatusCallback? = null,
    onRelationshipClick: RelationshipStatusCallback? = null,
    onEditClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        if (notificationStatus != null) {
            UserNotificationButton(
                status = notificationStatus,
                pending = notificationPending,
                onClick = onNotificationsClick,
            )
        }
        if (relationshipStatus != null) {
            UserRelationshipButton(
                status = relationshipStatus,
                locked = locked,
                pending = relationshipPending,
                onClick = onRelationshipClick,
            )
        }
        if (editButtonEnabled) {
            OutlinedButton(
                onClick = {
                    onEditClick?.invoke()
                },
            ) {
                Text(text = stringResource(CoreRes.string.edit_profile_title))
            }
        }
    }
}

@Composable
private fun UserHeaderIdentity(
    displayName: String,
    handle: String,
    bio: String?,
    emojis: List<EmojiModel>,
    autoloadImages: Boolean,
    modifier: Modifier = Modifier,
    onOpenUrl: OpenUrlCallback? = null,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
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
                    style = MaterialTheme.typography.titleMedium,
                    color = ancillaryColor,
                )
            }
        }
        if (!bio.isNullOrEmpty()) {
            ContentBody(
                content = bio,
                emojis = emojis,
                onOpenUrl = onOpenUrl?.let { block -> { url -> block(url, true) } },
            )
        }
    }
}

@Composable
@Preview
private fun UserHeaderPreview() {
    PreviewWrapper {
        UserHeader(
            modifier = Modifier.background(MaterialTheme.colorScheme.surface),
            user = UserModel(
                id = "1",
                displayName = "John Doe",
                handle = "@johndoe@example.com",
                bio = "Hello world! This is a bio.",
                followers = 1337,
                following = 42,
                relationshipStatus = RelationshipStatus.Following,
                notificationStatus = NotificationStatus.Enabled,
            ),
        )
    }
}
