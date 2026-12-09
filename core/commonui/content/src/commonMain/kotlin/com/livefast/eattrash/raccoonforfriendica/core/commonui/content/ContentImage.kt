package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_toggle_reveal
import com.livefast.eattrash.raccoonforfriendica.core.resources.visibility
import com.livefast.eattrash.raccoonforfriendica.core.resources.visibility_off
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ContentImage(
    url: String,
    modifier: Modifier = Modifier,
    sensitive: Boolean = false,
    autoload: Boolean = true,
    contentDescription: String? = null,
    blurHash: String? = null,
    originalWidth: Int = 0,
    originalHeight: Int = 0,
    minHeight: Dp = 50.dp,
    maxHeight: Dp = 200.dp,
    cornerSize: Dp = CornerSize.xl,
    contentScale: ContentScale = ContentScale.FillWidth,
    onOpen: (() -> Unit)? = null,
    centerComposable: (@Composable () -> Unit) = {},
) {
    var revealing by remember { mutableStateOf(!sensitive) }
    val sharedTransitionScope = LocalUiDeps.current.navigationCoordinator.getSharedTransitionScope()
    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
    var hasFinishedLoadingSuccessfully by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.heightIn(min = minHeight, max = maxHeight),
    ) {
        if (!hasFinishedLoadingSuccessfully) {
            BlurredPreview(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(cornerSize))
                    .then(onOpen?.let { Modifier.clickable(onClick = it) } ?: Modifier),
                originalWidth = originalWidth,
                originalHeight = originalHeight,
                blurHash = blurHash,
                contentScale = contentScale,
            )
        }

        with(sharedTransitionScope) {
            CustomImage(
                modifier =
                Modifier
                    .fillMaxSize()
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(key = url),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                    )
                    .clip(RoundedCornerShape(cornerSize))
                    .then(onOpen?.let { Modifier.clickable(onClick = it) } ?: Modifier),
                url = url,
                autoload = autoload,
                contentDescription = contentDescription,
                quality = FilterQuality.None,
                blurred = !revealing,
                contentScale = contentScale,
                onSuccess = {
                    hasFinishedLoadingSuccessfully = true
                },
            )
        }

        Box(
            modifier = Modifier.align(Alignment.Center),
        ) {
            centerComposable()
        }

        ContentImageOverlayControls(
            modifier =
            Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    bottom = Spacing.xxs,
                    end = Spacing.xs,
                ),
            contentDescription = contentDescription,
            sensitive = sensitive,
            revealing = revealing,
            onToggleReveal = {
                revealing = !revealing
            },
        )
    }
}

@Composable
private fun ContentImageOverlayControls(
    contentDescription: String?,
    sensitive: Boolean,
    revealing: Boolean,
    onToggleReveal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconModifier =
        Modifier
            .border(
                width = Dp.Hairline,
                color = MaterialTheme.colorScheme.onBackground,
                shape = CircleShape,
            )
            .padding(2.5.dp)
            .clip(CircleShape)

    Row(modifier = modifier) {
        if (!contentDescription.isNullOrEmpty()) {
            AltTextPopupButton(
                description = contentDescription,
                iconModifier = iconModifier,
            )
        }
        if (sensitive) {
            IconButton(onClick = onToggleReveal) {
                Icon(
                    modifier = iconModifier,
                    imageVector =
                    if (revealing) {
                        vectorResource(CoreRes.drawable.visibility_off)
                    } else {
                        vectorResource(CoreRes.drawable.visibility)
                    },
                    contentDescription = stringResource(CoreRes.string.action_toggle_reveal),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}
