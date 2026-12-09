package com.livefast.eattrash.raccoonforfriendica.feature.drawer.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TextWithCustomEmojis
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_switch_account
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_drop_down
import com.livefast.eattrash.raccoonforfriendica.core.resources.change_node_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.node_via
import com.livefast.eattrash.raccoonforfriendica.core.resources.sidebar_anonymous_title
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun DrawerHeader(
    modifier: Modifier = Modifier,
    user: UserModel? = null,
    node: String? = null,
    canSwitchAccount: Boolean = false,
    autoloadImages: Boolean = true,
    onOpenChangeInstance: (() -> Unit)? = null,
    onOpenSwitchAccount: (() -> Unit)? = null,
    onOpenProfile: (() -> Unit)? = null,
) {
    val avatarSize = 52.dp
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(alpha = ANCILLARY_TEXT_ALPHA)

    Row(
        modifier =
        modifier.padding(
            top = Spacing.m,
            start = Spacing.s,
            end = Spacing.s,
            bottom = Spacing.s,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        if (user != null) {
            val username = (user.displayName ?: user.username).orEmpty()
            val userAvatar = user.avatar.orEmpty()
            val baseAvatarModifier = onOpenProfile?.let { Modifier.clickable(onClick = it) } ?: Modifier
            if (userAvatar.isNotEmpty() && autoloadImages) {
                CustomImage(
                    modifier =
                    baseAvatarModifier
                        .padding(Spacing.xxxs)
                        .size(avatarSize)
                        .clip(RoundedCornerShape(avatarSize / 2)),
                    url = userAvatar,
                    quality = FilterQuality.Low,
                    contentScale = ContentScale.FillBounds,
                )
            } else {
                PlaceholderImage(
                    modifier = baseAvatarModifier,
                    size = avatarSize,
                    title = username,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    TextWithCustomEmojis(
                        text = username,
                        emojis = user.emojis,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = fullColor,
                        autoloadImages = autoloadImages,
                    )
                    Text(
                        text = buildString {
                            append(stringResource(CoreRes.string.node_via))
                            append(" ")
                            append(node)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                        color = ancillaryColor,
                    )
                }
                if (canSwitchAccount) {
                    IconButton(
                        onClick = {
                            onOpenSwitchAccount?.invoke()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.arrow_drop_down),
                            contentDescription = stringResource(CoreRes.string.action_switch_account),
                        )
                    }
                }
            }
        } else {
            val anonymousTitle = stringResource(CoreRes.string.sidebar_anonymous_title)
            PlaceholderImage(
                size = avatarSize,
                title = anonymousTitle,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    text = anonymousTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = fullColor,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildString {
                            append(stringResource(CoreRes.string.node_via))
                            append(" ")
                            append(node)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                        color = ancillaryColor,
                    )
                }
            }
            IconButton(
                onClick = {
                    onOpenChangeInstance?.invoke()
                },
            ) {
                Icon(
                    imageVector = vectorResource(CoreRes.drawable.arrow_drop_down),
                    contentDescription = stringResource(CoreRes.string.change_node_dialog_title),
                )
            }
        }
    }
}

@Composable
@Preview
private fun DrawerHeaderPreview() {
    PreviewWrapper {
        Surface {
            DrawerHeader(
                user = UserModel(
                    id = "1",
                    displayName = "John Doe",
                    username = "johndoe",
                ),
                node = "example.com",
                canSwitchAccount = true,
            )
        }
    }
}

@Composable
@Preview
private fun DrawerHeaderAnonymousPreview() {
    PreviewWrapper {
        Surface {
            DrawerHeader(
                node = "example.com",
            )
        }
    }
}
