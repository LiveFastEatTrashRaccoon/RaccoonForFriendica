package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.file_open
import com.livefast.eattrash.raccoonforfriendica.core.resources.pick_from_gallery_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.utils.imageload.toComposeImageBitmap
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun SettingsImageInfo(
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.FillBounds,
    autoloadImages: Boolean = true,
    title: String = "",
    url: String? = null,
    bytes: ByteArray? = null,
    onEdit: (() -> Unit)? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(alpha = ANCILLARY_TEXT_ALPHA)

    Box(
        modifier =
        modifier
            .fillMaxWidth()
            .clip(
                shape = RoundedCornerShape(CornerSize.xl),
            ).then(
                onEdit?.let { Modifier.clickable(onClick = onEdit) } ?: Modifier,
            ).padding(
                vertical = Spacing.xs,
                horizontal = Spacing.m,
            ),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = ancillaryColor,
            )

            if (bytes != null && bytes.isNotEmpty()) {
                val imageBitmap = bytes.toComposeImageBitmap()
                Image(
                    modifier = imageModifier,
                    bitmap = imageBitmap,
                    contentDescription = null,
                    filterQuality = FilterQuality.Low,
                    contentScale = contentScale,
                )
            } else if (url.isNullOrEmpty()) {
                Box(
                    modifier = imageModifier,
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.file_open),
                        contentDescription = stringResource(CoreRes.string.pick_from_gallery_dialog_title),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            } else {
                CustomImage(
                    modifier = imageModifier,
                    url = url,
                    autoload = autoloadImages,
                    quality = FilterQuality.Low,
                    contentScale = contentScale,
                )
            }
        }
    }
}
