package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun AlbumImageItem(
    attachment: AttachmentModel,
    modifier: Modifier = Modifier,
    autoload: Boolean = true,
    minHeight: Dp = 50.dp,
    maxHeight: Dp = Dp.Unspecified,
    onOpen: (() -> Unit)? = null,
    options: List<Option> = emptyList(),
    onSelectOption: OptionCallback? = null,
) {
    val sharedTransitionScope = LocalUiDeps.current.navigationCoordinator.getSharedTransitionScope()
    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
    val imageUrl = attachment.thumbnail ?: attachment.url
    val iconModifier =
        Modifier
            .border(
                width = Dp.Hairline,
                color = MaterialTheme.colorScheme.onBackground,
                shape = CircleShape,
            )
            .padding(2.5.dp)
            .clip(CircleShape)

    Box(
        modifier =
        modifier
            .fillMaxWidth()
            .heightIn(min = minHeight, max = maxHeight),
    ) {
        with(sharedTransitionScope) {
            CustomImage(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(key = imageUrl),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                    )
                    .clip(RoundedCornerShape(CornerSize.xl))
                    .then(onOpen?.let { Modifier.clickable(onClick = it) } ?: Modifier),
                url = imageUrl,
                autoload = autoload,
                contentDescription = attachment.description,
                quality = FilterQuality.Low,
                contentScale = ContentScale.FillWidth,
            )
        }

        if (options.isNotEmpty()) {
            AlbumImageOptionsMenu(
                modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(bottom = Spacing.xxs, end = Spacing.xs),
                options = options,
                onSelectOption = onSelectOption,
            )
        }

        if (attachment.loading) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(LOADING_ASPECT_RATIO),
            ) {
                CustomProgressIndicator(
                    modifier =
                    Modifier
                        .size(IconSize.l)
                        .align(Alignment.Center),
                )
            }
        }

        val description = attachment.description
        if (!description.isNullOrEmpty()) {
            Row(
                modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = Spacing.xxs, end = Spacing.xs),
            ) {
                AltTextPopupButton(
                    description = description,
                    iconModifier = iconModifier,
                )
            }
        }
    }
}

@Composable
private fun AlbumImageOptionsMenu(
    options: List<Option>,
    modifier: Modifier = Modifier,
    onSelectOption: OptionCallback? = null,
) {
    var optionsOffset by remember { mutableStateOf(Offset.Zero) }
    var optionsMenuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FilledIconButton(
            modifier =
            Modifier
                .padding(5.dp)
                .size(IconSize.s)
                .onGloballyPositioned {
                    optionsOffset = it.positionInParent()
                },
            onClick = {
                optionsMenuOpen = true
            },
        ) {
            Icon(
                modifier = Modifier.padding(2.5.dp),
                imageVector = vectorResource(CoreRes.drawable.more_vert),
                contentDescription = stringResource(CoreRes.string.action_open_options),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        CustomDropDown(
            expanded = optionsMenuOpen,
            onDismiss = {
                optionsMenuOpen = false
            },
            offset =
            with(LocalDensity.current) {
                DpOffset(
                    x = optionsOffset.x.toDp(),
                    y = optionsOffset.y.toDp(),
                )
            },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option.label)
                    },
                    onClick = {
                        optionsMenuOpen = false
                        onSelectOption?.invoke(option.id)
                    },
                )
            }
        }
    }
}

private const val LOADING_ASPECT_RATIO = 3.5f

private data class AlbumImageItemPreviewParameter(
    val attachment: AttachmentModel,
    val options: List<Option> = emptyList(),
)

private class AlbumImageItemPreviewParameterProvider : PreviewParameterProvider<AlbumImageItemPreviewParameter> {
    override val values: Sequence<AlbumImageItemPreviewParameter> = sequenceOf(
        AlbumImageItemPreviewParameter(
            attachment = AttachmentModel(id = "id", url = "fake-url"),
            options = listOf(Option(OptionId.Share, "share")),
        ),
        AlbumImageItemPreviewParameter(
            attachment = AttachmentModel(id = "id", url = "fake-url", description = "fake-description"),
            options = listOf(Option(OptionId.Share, "share")),
        ),
    )
}

@Composable
@Preview
private fun AlbumImageItemPreview(
    @PreviewParameter(AlbumImageItemPreviewParameterProvider::class) parameter: AlbumImageItemPreviewParameter,
) {
    PreviewWrapper {
        AlbumImageItem(
            modifier = Modifier.height(300.dp),
            attachment = parameter.attachment,
            options = parameter.options,
        )
    }
}
