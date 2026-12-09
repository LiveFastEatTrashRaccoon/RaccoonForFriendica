package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.extended_social_info_favorites
import com.livefast.eattrash.raccoonforfriendica.core.resources.extended_social_info_quotes
import com.livefast.eattrash.raccoonforfriendica.core.resources.extended_social_info_reblogs
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorite
import com.livefast.eattrash.raccoonforfriendica.core.resources.format_quote_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.repeat
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ContentExtendedSocialInfo(
    modifier: Modifier = Modifier,
    favoriteCount: Int = 0,
    reblogCount: Int = 0,
    quoteCount: Int = 0,
    onOpenUsersFavorite: (() -> Unit)? = null,
    onOpenUsersReblog: (() -> Unit)? = null,
    onOpenPostsQuoting: (() -> Unit)? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SocialInfoItem(
            icon = vectorResource(CoreRes.drawable.repeat),
            text = pluralStringResource(CoreRes.plurals.extended_social_info_reblogs, reblogCount, reblogCount),
            color = ancillaryColor,
            onClick = onOpenUsersReblog.takeIf { reblogCount > 0 },
        )
        Text(
            text = "•",
            style = MaterialTheme.typography.labelMedium,
            color = ancillaryColor,
        )
        SocialInfoItem(
            icon = vectorResource(CoreRes.drawable.favorite),
            text = pluralStringResource(CoreRes.plurals.extended_social_info_favorites, favoriteCount, favoriteCount),
            color = ancillaryColor,
            onClick = onOpenUsersFavorite.takeIf { favoriteCount > 0 },
        )
        if (quoteCount > 0) {
            Text(
                text = "•",
                style = MaterialTheme.typography.labelMedium,
                color = ancillaryColor,
            )
            SocialInfoItem(
                icon = vectorResource(CoreRes.drawable.format_quote_fill),
                text = pluralStringResource(CoreRes.plurals.extended_social_info_quotes, quoteCount, quoteCount),
                color = ancillaryColor,
                onClick = onOpenPostsQuoting,
            )
        }
    }
}

@Composable
private fun SocialInfoItem(
    icon: ImageVector,
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
        modifier
            .clip(RoundedCornerShape(CornerSize.xl))
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                },
            ).padding(horizontal = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(IconSize.s),
            imageVector = icon,
            contentDescription = null,
            tint = color,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}
