package com.livefast.eattrash.raccoonforfriendica.feature.inbox.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.TimelineLayout
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OpenUrlCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PostCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.alternate_email
import com.livefast.eattrash.raccoonforfriendica.core.resources.bar_chart
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorite_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.format_quote_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_favorite
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_follow
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_follow_request
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_mention
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_poll
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_post
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_quote
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_quoted_update
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_reblog
import com.livefast.eattrash.raccoonforfriendica.core.resources.notification_type_update
import com.livefast.eattrash.raccoonforfriendica.core.resources.notifications
import com.livefast.eattrash.raccoonforfriendica.core.resources.person_add
import com.livefast.eattrash.raccoonforfriendica.core.resources.post_add
import com.livefast.eattrash.raccoonforfriendica.core.resources.rocket_launch_fill
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatusNextAction
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun NotificationItem(
    notification: NotificationModel,
    modifier: Modifier = Modifier,
    blurNsfw: Boolean = false,
    maxBodyLines: Int = Int.MAX_VALUE,
    autoloadImages: Boolean = true,
    onOpenUrl: OpenUrlCallback? = null,
    onOpenUser: UserCallback? = null,
    onOpenPost: PostCallback? = null,
    onClickUserRelationship: ((String, RelationshipStatusNextAction) -> Unit)? = null,
    onRevokeQuote: PostCallback? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)
    val post = notification.post
    val user = notification.user
    val contentHorizontalPadding = Spacing.xs

    Column(
        modifier = modifier.semantics(mergeDescendants = true) { },
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = contentHorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Icon(
                modifier = Modifier.size(IconSize.s).padding(1.dp),
                imageVector = notification.type.toIcon(),
                contentDescription = null,
                tint = ancillaryColor,
            )
            if (user != null) {
                NotificationHeaderUserInfo(
                    modifier = Modifier.padding(start = Spacing.xs),
                    user = user,
                    autoloadImages = autoloadImages,
                    onOpenUser = {
                        onOpenUser?.invoke(user)
                    },
                )
            }
            Text(
                modifier = Modifier.padding(horizontal = Spacing.xxs).weight(1f),
                text = notification.type.toReadableName(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = ancillaryColor,
            )

            // unread indicator
            if (!notification.read) {
                Box(
                    modifier =
                    Modifier
                        .size(IconSize.xs)
                        .padding(2.dp)
                        .background(
                            color = MaterialTheme.colorScheme.onBackground,
                            shape = CircleShape,
                        ),
                )
            }
        }

        OutlinedCard(
            modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.xxs),
            shape = RoundedCornerShape(CornerSize.l),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            ),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            ),
        ) {
            if (post != null) {
                TimelineItem(
                    modifier =
                    Modifier.padding(
                        top = Spacing.s,
                        bottom = Spacing.s,
                    ),
                    post =
                    post.let { post ->
                        // removes source platform indication from inbox
                        post.copy(
                            sourcePlatform = null,
                            reblog = post.reblog?.copy(sourcePlatform = null),
                        )
                    },
                    layout = TimelineLayout.DistractionFree,
                    blurNsfw = blurNsfw,
                    maxBodyLines = maxBodyLines,
                    autoloadImages = autoloadImages,
                    actionsEnabled = false,
                    pollEnabled = false,
                    onClick = {
                        onOpenPost?.invoke(post)
                    },
                    onOpenUser = onOpenUser,
                    onOpenUrl = onOpenUrl,
                    options = buildList {
                        if (notification.type == NotificationType.Quote && post.quoted?.id != null) {
                            this += OptionId.RevokeQuote.toOption()
                        }
                    },
                    onSelectOption = {
                        if (it == OptionId.RevokeQuote) {
                            onRevokeQuote?.invoke(post)
                        }
                    },
                )
            } else if (user != null) {
                NotificationUserInfo(
                    modifier =
                    Modifier.padding(
                        bottom = Spacing.m,
                    ),
                    user = user,
                    autoloadImages = autoloadImages,
                    onOpenUrl = onOpenUrl?.let { block -> { url -> block(url, true) } },
                    onOpenUser = {
                        onOpenUser?.invoke(user)
                    },
                    onClickRelationship = { nextAction ->
                        onClickUserRelationship?.invoke(user.id, nextAction)
                    },
                )
            }
        }
    }
}

@Composable
private fun NotificationType.toReadableName(): String = when (this) {
    NotificationType.Post -> stringResource(CoreRes.string.notification_type_post)
    NotificationType.Favorite -> stringResource(CoreRes.string.notification_type_favorite)
    NotificationType.Follow -> stringResource(CoreRes.string.notification_type_follow)
    NotificationType.FollowRequest -> stringResource(CoreRes.string.notification_type_follow_request)
    NotificationType.Mention -> stringResource(CoreRes.string.notification_type_mention)
    NotificationType.Poll -> stringResource(CoreRes.string.notification_type_poll)
    NotificationType.Reblog -> stringResource(CoreRes.string.notification_type_reblog)
    NotificationType.Update -> stringResource(CoreRes.string.notification_type_update)
    NotificationType.Quote -> stringResource(CoreRes.string.notification_type_quote)
    NotificationType.QuotedUpdate -> stringResource(CoreRes.string.notification_type_quoted_update)
    NotificationType.Unknown -> ""
}

@Composable
private fun NotificationType.toIcon(): ImageVector = when (this) {
    NotificationType.Post -> vectorResource(CoreRes.drawable.post_add)
    NotificationType.Favorite -> vectorResource(CoreRes.drawable.favorite_fill)
    NotificationType.Follow -> vectorResource(CoreRes.drawable.person_add)
    NotificationType.FollowRequest -> vectorResource(CoreRes.drawable.person_add)
    NotificationType.Mention -> vectorResource(CoreRes.drawable.alternate_email)
    NotificationType.Poll -> vectorResource(CoreRes.drawable.bar_chart)
    NotificationType.Reblog -> vectorResource(CoreRes.drawable.rocket_launch_fill)
    NotificationType.Update -> vectorResource(CoreRes.drawable.edit)
    NotificationType.Quote -> vectorResource(CoreRes.drawable.format_quote_fill)
    NotificationType.QuotedUpdate -> vectorResource(CoreRes.drawable.edit)
    NotificationType.Unknown -> vectorResource(CoreRes.drawable.notifications)
}
