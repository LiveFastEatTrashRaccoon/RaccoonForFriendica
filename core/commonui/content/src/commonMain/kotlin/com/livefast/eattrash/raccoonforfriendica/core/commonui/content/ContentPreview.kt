package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.VideoPlayerPreview
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.htmlparse.parseHtml
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_full_screen
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_link
import com.livefast.eattrash.raccoonforfriendica.core.resources.play_arrow_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.preview_image
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassEqualOrAbove
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PreviewCardModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PreviewType
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val DESKTOP_PREVIEW_WIDTH_FRACTION = 0.9f

@Composable
fun ContentPreview(
    card: PreviewCardModel,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
    onOpen: ((String) -> Unit)? = null,
    onOpenImage: ((String) -> Unit)? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)
    val type = card.type
    val image = card.image.orEmpty()
    val url = card.url
    val title = card.title
    val description = card.description.takeIf { !it.startsWith(title) }.orEmpty()
    val hasMediaInfo = image.isNotBlank() || (type == PreviewType.Video && url.isNotBlank())
    val hasTextualInfo = title.isNotBlank() || description.isNotBlank()
    val cornerSize = CornerSize.xl
    val contentPadding = 12.dp
    val isDesktop = isWidthSizeClassEqualOrAbove(WindowWidthSizeClass.Expanded)

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (hasMediaInfo || hasTextualInfo) {
            Column(
                modifier =
                Modifier
                    .fillMaxWidth(if (isDesktop) DESKTOP_PREVIEW_WIDTH_FRACTION else 1f)
                    .border(
                        width = Dp.Hairline,
                        color = ancillaryColor,
                        shape = RoundedCornerShape(cornerSize),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = stringResource(CoreRes.string.action_open_link),
                    ) {
                        if (url.isNotEmpty()) {
                            onOpen?.invoke(url)
                        }
                    }
                    .padding(bottom = contentPadding),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                ContentPreviewMedia(
                    type = type,
                    imageUrl = image,
                    url = url,
                    cornerSize = cornerSize,
                    isDesktop = isDesktop,
                    autoloadImages = autoloadImages,
                    onOpen = onOpen,
                    onOpenImage = onOpenImage,
                )

                ContentPreviewText(
                    modifier =
                    Modifier.padding(
                        top = Spacing.s,
                        end = contentPadding,
                        start = contentPadding,
                    ),
                    title = title,
                    description = description,
                )
            }
        }

        if (type == PreviewType.Link && url.isNotEmpty()) {
            LinkBanner(
                modifier = Modifier.padding(top = Spacing.s),
                url = url,
                onClick = {
                    onOpen?.invoke(url)
                },
            )
        }
    }
}

@Composable
private fun ContentPreviewMedia(
    type: PreviewType,
    imageUrl: String,
    url: String,
    cornerSize: Dp,
    isDesktop: Boolean,
    autoloadImages: Boolean,
    modifier: Modifier = Modifier,
    onOpen: ((String) -> Unit)? = null,
    onOpenImage: ((String) -> Unit)? = null,
) {
    if (!autoloadImages) return
    when {
        imageUrl.isNotBlank() ->
            ContentPreviewImage(
                modifier = modifier,
                imageUrl = imageUrl,
                cornerSize = cornerSize,
                isDesktop = isDesktop,
                onOpenImage = onOpenImage,
            )

        type == PreviewType.Video && url.isNotBlank() ->
            ContentPreviewVideo(
                modifier = modifier,
                url = url,
                onOpen = onOpen,
            )
    }
}

@Composable
private fun ContentPreviewImage(
    imageUrl: String,
    cornerSize: Dp,
    isDesktop: Boolean,
    modifier: Modifier = Modifier,
    onOpenImage: ((String) -> Unit)? = null,
) {
    val sharedTransitionScope = LocalUiDeps.current.navigationCoordinator.getSharedTransitionScope()
    val animatedVisibilityScope = LocalNavAnimatedContentScope.current

    Box(
        modifier =
        modifier.heightIn(
            min = 50.dp,
            max = if (isDesktop) 400.dp else 200.dp,
        ),
    ) {
        with(sharedTransitionScope) {
            CustomImage(
                modifier =
                Modifier
                    .fillMaxSize()
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(key = imageUrl),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                    )
                    .clip(
                        RoundedCornerShape(
                            topStart = cornerSize,
                            topEnd = cornerSize,
                        ),
                    )
                    .then(onOpenImage?.let { Modifier.clickable { it(imageUrl) } } ?: Modifier),
                url = imageUrl,
                contentDescription = stringResource(CoreRes.string.preview_image),
                quality = FilterQuality.Low,
                contentScale = if (isDesktop) ContentScale.Crop else ContentScale.FillWidth,
            )
        }
    }
}

@Composable
private fun ContentPreviewVideo(url: String, modifier: Modifier = Modifier, onOpen: ((String) -> Unit)? = null) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        VideoPlayerPreview(
            modifier = Modifier.fillMaxSize(),
            url = url,
        )

        FilledIconButton(
            colors =
            IconButtonDefaults.filledIconButtonColors().copy(
                containerColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier =
            Modifier
                .align(Alignment.Center)
                .padding(start = Spacing.xs),
            onClick = {
                onOpen?.invoke(url)
            },
        ) {
            Icon(
                imageVector = vectorResource(CoreRes.drawable.play_arrow_fill),
                contentDescription = stringResource(CoreRes.string.action_open_full_screen),
            )
        }
    }
}

@Composable
private fun ContentPreviewText(title: String, description: String, modifier: Modifier = Modifier) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)
    val linkColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        if (title.isNotBlank()) {
            Text(
                text = title.parseHtml(linkColor = linkColor, quoteColor = ancillaryColor),
                style = MaterialTheme.typography.bodyMedium,
                color = fullColor,
            )
        }
        if (description.isNotBlank()) {
            Text(
                text = description.parseHtml(linkColor = linkColor, quoteColor = ancillaryColor),
                style = MaterialTheme.typography.labelMedium,
                color = ancillaryColor,
            )
        }
    }
}
