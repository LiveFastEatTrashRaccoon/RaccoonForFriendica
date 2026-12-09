package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_link
import com.livefast.eattrash.raccoonforfriendica.core.resources.link
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.LinkModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val IMAGE_BANNER_ALPHA = 0.45f

@Composable
fun LinkItem(
    link: LinkModel,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
    onOpen: ((String) -> Unit)? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)
    val url = link.url
    val image = link.image
    val cornerSize = CornerSize.xl
    val contentPadding = 12.dp
    var imageHeight by remember { mutableFloatStateOf(0f) }
    val minImageHeightForBanner = with(LocalDensity.current) { 50.dp.toPx() }
    val showBannerOnImage = imageHeight > minImageHeightForBanner

    Column(
        modifier =
        modifier
            .padding(horizontal = Spacing.m)
            .border(
                width = Dp.Hairline,
                color = ancillaryColor,
                shape = RoundedCornerShape(cornerSize),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (url.isNotEmpty()) {
                    onOpen?.invoke(url)
                }
            },
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (!image.isNullOrBlank()) {
            LinkItemImage(
                imageUrl = image,
                url = url,
                cornerSize = cornerSize,
                autoloadImages = autoloadImages,
                showBanner = showBannerOnImage,
                onImageHeightChange = { imageHeight = it },
            )
        }

        LinkItemTextContent(
            modifier =
            Modifier.padding(
                top = Spacing.s,
                end = contentPadding,
                start = contentPadding,
            ),
            title = link.title,
            description = link.description.orEmpty(),
        )

        if (!showBannerOnImage) {
            UrlBanner(
                url = url,
                modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        color =
                        MaterialTheme.colorScheme
                            .surfaceColorAtElevation(5.dp)
                            .copy(0.5f),
                        shape =
                        RoundedCornerShape(
                            bottomStart = cornerSize,
                            bottomEnd = cornerSize,
                        ),
                    )
                    .padding(Spacing.l),
            )
        } else {
            Spacer(modifier = Modifier.height(contentPadding))
        }
    }
}

@Composable
private fun LinkItemImage(
    imageUrl: String,
    url: String,
    cornerSize: Dp,
    autoloadImages: Boolean,
    showBanner: Boolean,
    onImageHeightChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.heightIn(min = 50.dp, max = 200.dp),
    ) {
        CustomImage(
            modifier =
            Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = cornerSize,
                        topEnd = cornerSize,
                    ),
                )
                .onGloballyPositioned {
                    onImageHeightChange(it.size.toSize().height)
                },
            url = imageUrl,
            autoload = autoloadImages,
            quality = FilterQuality.Low,
            contentScale = ContentScale.FillWidth,
        )
        if (showBanner) {
            UrlBanner(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        color =
                        MaterialTheme.colorScheme
                            .surfaceColorAtElevation(5.dp)
                            .copy(IMAGE_BANNER_ALPHA),
                    )
                    .padding(Spacing.l),
                url = url,
            )
        }
    }
}

@Composable
private fun LinkItemTextContent(title: String, description: String, modifier: Modifier = Modifier) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (title.isNotEmpty()) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = fullColor,
            )
        }
        if (description.isNotEmpty() && !description.contains(title)) {
            Text(
                text = description,
                style = MaterialTheme.typography.labelMedium,
                color = ancillaryColor,
            )
        }
    }
}

@Composable
private fun UrlBanner(url: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = url,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium,
        )
        Icon(
            imageVector = vectorResource(CoreRes.drawable.link),
            contentDescription = stringResource(CoreRes.string.action_open_link),
        )
    }
}
