package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_load
import com.livefast.eattrash.raccoonforfriendica.core.resources.image
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun CustomImage(
    url: String,
    modifier: Modifier = Modifier,
    blurred: Boolean = false,
    autoload: Boolean = true,
    contentDescription: String? = null,
    quality: FilterQuality = FilterQuality.Medium,
    contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.Center,
    contentAlignment: Alignment = Alignment.Center,
    alpha: Float = DefaultAlpha,
    colorFilter: ColorFilter? = null,
    onLoading: @Composable (BoxScope.(Float?) -> Unit)? = null,
    onFailure: @Composable (BoxScope.(Throwable) -> Unit)? = null,
    onSuccess: @Composable (BoxScope.() -> Unit)? = null,
) {
    if (LocalInspectionMode.current) {
        val baseOffset = 100f
        Box(
            modifier = modifier.background(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Black, Color.DarkGray, Color.Black),
                    start = Offset(baseOffset, Float.POSITIVE_INFINITY),
                    end = Offset(Float.POSITIVE_INFINITY, baseOffset),
                ),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                modifier = Modifier.fillMaxSize(),
                imageVector = vectorResource(CoreRes.drawable.image),
                contentDescription = null,
                tint = Color.White,
            )
        }
        return
    }

    var painterState: AsyncImagePainter.State by remember {
        mutableStateOf(AsyncImagePainter.State.Empty)
    }
    var shouldBeRendered by remember(autoload) { mutableStateOf(autoload) }

    Box(
        modifier = modifier,
        contentAlignment = contentAlignment,
    ) {
        if (shouldBeRendered) {
            AsyncImage(
                modifier =
                Modifier
                    .fillMaxSize()
                    .blur(radius = if (blurred) 60.dp else 0.dp),
                model = url,
                contentDescription = contentDescription,
                filterQuality = quality,
                contentScale = contentScale,
                alignment = alignment,
                alpha = alpha,
                colorFilter = colorFilter,
                onState = {
                    painterState = it
                },
                imageLoader = LocalUiDeps.current.imageLoaderProvider.provide(),
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = {
                        shouldBeRendered = true
                    },
                ) {
                    Text(
                        text = stringResource(CoreRes.string.button_load),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        when (val state = painterState) {
            AsyncImagePainter.State.Empty -> Unit

            is AsyncImagePainter.State.Error -> {
                onFailure?.invoke(this, state.result.throwable)
            }

            is AsyncImagePainter.State.Loading -> {
                onLoading?.invoke(this, null)
            }

            is AsyncImagePainter.State.Success -> {
                onSuccess?.invoke(this)
            }
        }
    }
}

@Composable
@Preview
private fun CustomImagePreview() {
    PreviewWrapper {
        CustomImage(
            modifier = Modifier.size(200.dp),
            url = "fake-image",
        )
    }
}
