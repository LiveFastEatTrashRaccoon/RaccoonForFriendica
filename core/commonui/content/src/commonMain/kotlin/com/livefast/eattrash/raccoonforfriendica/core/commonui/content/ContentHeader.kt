package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.info_edited
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getFormattedDate
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.prettifyDate
import com.livefast.eattrash.raccoonforfriendica.core.utils.ellipsize
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import org.jetbrains.compose.resources.stringResource

private val SOURCE_PLATFORM_SIZE = 14.dp
private const val MAX_HANDLE_LENGTH = 30

@Composable
fun ContentHeader(
    modifier: Modifier = Modifier,
    user: UserModel? = null,
    date: String? = null,
    scheduleDate: String? = null,
    platform: String? = null,
    isEdited: Boolean = false,
    autoloadImages: Boolean = true,
    iconSize: Dp = IconSize.l,
    onOpenUser: UserCallback? = null,
) {
    val creatorName = user?.let { it.displayName ?: it.handle }.orEmpty()
    val creatorAvatar = user?.avatar.orEmpty()
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)
    val openUserAction: (() -> Unit)? =
        if (onOpenUser != null && user != null) {
            { onOpenUser(user) }
        } else {
            null
        }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        ContentHeaderAvatar(
            avatarUrl = creatorAvatar,
            creatorName = creatorName,
            iconSize = iconSize,
            autoloadImages = autoloadImages,
            onClick = openUserAction,
        )

        Column(
            modifier = Modifier.weight(1f),
        ) {
            TextWithCustomEmojis(
                text = creatorName,
                emojis = user?.emojis.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = fullColor,
                autoloadImages = autoloadImages,
                onClick = openUserAction,
            )

            Text(
                text =
                buildHeaderSubtitle(
                    handle = user?.handle,
                    date = date,
                    scheduleDate = scheduleDate,
                    isEdited = isEdited,
                    onOpenHandle = openUserAction,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = ancillaryColor,
            )
        }

        if (!platform.isNullOrBlank()) {
            Icon(
                modifier =
                Modifier
                    .padding(end = Spacing.xs)
                    .size(SOURCE_PLATFORM_SIZE),
                painter = platform.toPlatformIcon(),
                contentDescription = platform,
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun ContentHeaderAvatar(
    avatarUrl: String,
    creatorName: String,
    iconSize: Dp,
    autoloadImages: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val clickModifier =
        if (onClick != null) {
            Modifier
                .clearAndSetSemantics { }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                )
        } else {
            Modifier.clearAndSetSemantics { }
        }

    if (avatarUrl.isNotEmpty() && autoloadImages) {
        CustomImage(
            modifier =
            modifier
                .size(iconSize)
                .then(clickModifier)
                .clip(RoundedCornerShape(iconSize / 2)),
            url = avatarUrl,
            autoload = autoloadImages,
            quality = FilterQuality.Low,
            contentScale = ContentScale.FillBounds,
        )
    } else {
        PlaceholderImage(
            modifier = modifier.then(clickModifier),
            size = iconSize,
            title = creatorName,
        )
    }
}

@Composable
private fun buildHeaderSubtitle(
    handle: String?,
    date: String?,
    scheduleDate: String?,
    isEdited: Boolean,
    onOpenHandle: (() -> Unit)?,
): AnnotatedString {
    val formattedDate =
        formatHeaderDate(
            date = date,
            scheduleDate = scheduleDate,
            isEdited = isEdited,
        )
    return buildAnnotatedString {
        if (!handle.isNullOrBlank()) {
            pushLink(
                LinkAnnotation.Clickable(
                    tag = "user-handle",
                    linkInteractionListener = {
                        onOpenHandle?.invoke()
                    },
                ),
            )
            append(handle.ellipsize(MAX_HANDLE_LENGTH))
            pop()
        }
        if (formattedDate.isNotEmpty()) {
            if (length > 0) {
                append(" • ")
            }
            append(formattedDate)
        }
    }
}

@Composable
private fun formatHeaderDate(date: String?, scheduleDate: String?, isEdited: Boolean): String = when {
    !scheduleDate.isNullOrBlank() ->
        getFormattedDate(
            iso8601Timestamp = scheduleDate,
            format = "dd/MM/yy HH:mm:ss",
        )

    !date.isNullOrBlank() -> {
        val prettified = date.prettifyDate()
        val editedLabel = stringResource(CoreRes.string.info_edited)
        buildString {
            append(prettified)
            if (isEdited) {
                append(" (")
                append(editedLabel)
                append(")")
            }
        }
    }

    else -> ""
}
