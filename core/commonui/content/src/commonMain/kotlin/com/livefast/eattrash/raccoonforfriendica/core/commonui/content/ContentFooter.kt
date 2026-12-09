package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.FeedbackButton
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.bookmark
import com.livefast.eattrash.raccoonforfriendica.core.resources.bookmark_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorite
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorite_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.reply
import com.livefast.eattrash.raccoonforfriendica.core.resources.rocket_launch
import com.livefast.eattrash.raccoonforfriendica.core.resources.rocket_launch_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.thumb_down
import com.livefast.eattrash.raccoonforfriendica.core.resources.thumb_down_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.thumb_up
import com.livefast.eattrash.raccoonforfriendica.core.resources.thumb_up_fill
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ContentFooter(
    modifier: Modifier = Modifier,
    reblogged: Boolean = false,
    reblogCount: Int = 0,
    favorite: Boolean = false,
    favoriteCount: Int = 0,
    bookmarked: Boolean = false,
    replyCount: Int = 0,
    disliked: Boolean = false,
    dislikeCount: Int = 0,
    options: List<Option> = emptyList(),
    optionsMenuOpen: Boolean = false,
    onSelectOption: OptionCallback? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
    onReply: (() -> Unit)? = null,
    onReblog: (() -> Unit)? = null,
    onFavorite: (() -> Unit)? = null,
    onDislike: (() -> Unit)? = null,
    onBookmark: (() -> Unit)? = null,
) {
    val canLikeAndDislike = onFavorite != null && onDislike != null
    val itemModifier = Modifier.clearAndSetSemantics { }.padding(horizontal = Spacing.s)

    Row(
        modifier =
        modifier.padding(
            vertical = Spacing.xs,
            horizontal = Spacing.xxs,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (onReply != null) {
            FooterItem(
                modifier = itemModifier,
                icon = vectorResource(CoreRes.drawable.reply),
                value = replyCount,
                onClick = onReply,
            )
        }
        if (onReblog != null) {
            FooterItem(
                modifier = itemModifier,
                icon = vectorResource(CoreRes.drawable.rocket_launch),
                toggledIcon = vectorResource(CoreRes.drawable.rocket_launch_fill),
                value = reblogCount,
                toggled = reblogged,
                onClick = onReblog,
            )
        }
        if (onFavorite != null) {
            FooterItem(
                modifier = itemModifier,
                icon = vectorResource(
                    if (canLikeAndDislike) CoreRes.drawable.thumb_up else CoreRes.drawable.favorite,
                ),
                toggledIcon = vectorResource(
                    if (canLikeAndDislike) CoreRes.drawable.thumb_up_fill else CoreRes.drawable.favorite_fill,
                ),
                value = favoriteCount,
                toggled = favorite,
                onClick = onFavorite,
            )
        }
        if (onDislike != null) {
            FooterItem(
                modifier = itemModifier,
                icon = vectorResource(CoreRes.drawable.thumb_down),
                toggledIcon = vectorResource(CoreRes.drawable.thumb_down_fill),
                value = dislikeCount,
                toggled = disliked,
                onClick = onDislike,
            )
        }
        if (onBookmark != null) {
            FooterItem(
                modifier = itemModifier,
                icon = vectorResource(CoreRes.drawable.bookmark),
                toggledIcon = vectorResource(CoreRes.drawable.bookmark_fill),
                toggled = bookmarked,
                onClick = onBookmark,
            )
        }

        if (options.isNotEmpty()) {
            val noPreviousActions =
                listOf(onReblog, onReply, onBookmark, onFavorite, onDislike).all { it == null }
            if (noPreviousActions) {
                Spacer(Modifier.weight(1f))
            }
            OptionsOverflowMenu(
                modifier = itemModifier,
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
private fun FooterItem(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    value: Int = 0,
    toggledIcon: ImageVector? = null,
    toggled: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val toggledColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
            Modifier.then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeedbackButton(
                imageVector = toggledIcon.takeIf { toggled } ?: icon,
                contentDescription = contentDescription,
                tintColor = toggledColor.takeIf { toggled } ?: fullColor,
                enabled = onClick != null,
                onClick = onClick,
            )
            Text(
                modifier =
                Modifier
                    .padding(start = Spacing.xs)
                    .alpha(if (value == 0) 0f else 1f),
                text = value.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = toggledColor.takeIf { toggled } ?: fullColor,
            )
        }
    }
}
