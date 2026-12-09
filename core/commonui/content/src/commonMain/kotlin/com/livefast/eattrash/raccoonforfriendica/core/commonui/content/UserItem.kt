package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun UserItem(
    user: UserModel,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
    withSubtitle: Boolean = true,
    options: List<Option> = emptyList(),
    onClick: (() -> Unit)? = null,
    onRelationshipClick: RelationshipStatusCallback? = null,
    onSelectOption: OptionCallback? = null,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)
    val relationshipStatus = user.relationshipStatus
    var optionsMenuOpen by remember { mutableStateOf(false) }

    Row(
        modifier =
        modifier
            .then(
                onClick?.let {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = it,
                    )
                } ?: Modifier,
            )
            .padding(vertical = Spacing.s, horizontal = Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserItemAvatar(
            avatarUrl = user.avatar.orEmpty(),
            fallbackTitle = user.displayName ?: user.handle ?: "?",
            avatarSize = IconSize.l,
            autoloadImages = autoloadImages,
        )

        Column(
            modifier = Modifier.weight(1f),
        ) {
            TextWithCustomEmojis(
                text = (user.displayName ?: user.username).orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                color = fullColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                emojis = user.emojis,
                autoloadImages = autoloadImages,
                onClick = onClick,
            )
            if (withSubtitle) {
                Text(
                    text = (user.handle ?: user.username).orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = ancillaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (relationshipStatus != null) {
            UserRelationshipButton(
                status = relationshipStatus,
                pending = user.relationshipStatusPending,
                locked = user.locked,
                onClick = onRelationshipClick,
            )
        }
        if (options.isNotEmpty()) {
            OptionsOverflowMenu(
                options = options,
                expanded = optionsMenuOpen,
                contentDescription = stringResource(CoreRes.string.action_open_options),
                onToggle = { optionsMenuOpen = it },
                onSelectOption = onSelectOption,
            )
        }
    }
}

@Composable
private fun UserItemAvatar(
    avatarUrl: String,
    fallbackTitle: String,
    avatarSize: Dp,
    autoloadImages: Boolean,
    modifier: Modifier = Modifier,
) {
    if (avatarUrl.isNotEmpty() && autoloadImages) {
        CustomImage(
            modifier =
            modifier
                .size(avatarSize)
                .clip(RoundedCornerShape(avatarSize / 2)),
            url = avatarUrl,
            quality = FilterQuality.Low,
            contentScale = ContentScale.FillBounds,
        )
    } else {
        PlaceholderImage(
            modifier = modifier,
            size = avatarSize,
            title = fallbackTitle,
        )
    }
}
