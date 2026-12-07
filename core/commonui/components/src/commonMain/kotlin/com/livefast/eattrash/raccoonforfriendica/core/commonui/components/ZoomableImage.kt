package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val LOADING_ANIMATION_DURATION = 1000
private const val MAX_ZOOM = 16f
private const val DOUBLE_TAP_ZOOM_FACTOR = 2.5f

private data class ZoomTransform(val scale: Float, val offset: Offset)

@Composable
fun ZoomableImage(url: String, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit) {
    var scale by remember {
        mutableFloatStateOf(1f)
    }
    var offset by remember {
        mutableStateOf(Offset.Zero)
    }
    var visible by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(contentScale) {
        visible = false
        delay(50.milliseconds)
        visible = true
    }

    BoxWithConstraints(
        modifier =
        modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(visible = visible) {
            CustomImage(
                modifier =
                Modifier
                    .zoomableGestures(
                        constraints = constraints,
                        getScale = { scale },
                        getOffset = { offset },
                        onTransform = { newScale, newOffset ->
                            scale = newScale
                            offset = newOffset
                        },
                    ).graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y,
                    ),
                url = url,
                contentScale = contentScale,
                quality = FilterQuality.High,
                onLoading = { progress ->
                    ZoomableImageLoadingIndicator(progress = progress)
                },
            )
        }
    }
}

private fun Modifier.zoomableGestures(
    constraints: Constraints,
    getScale: () -> Float,
    getOffset: () -> Offset,
    onTransform: (Float, Offset) -> Unit,
): Modifier = combinedClickable(
    onClick = {},
    onDoubleClick = {
        val currentScale = getScale()
        if (currentScale > 1f) {
            onTransform(1f, Offset.Zero)
        } else {
            onTransform(currentScale * DOUBLE_TAP_ZOOM_FACTOR, getOffset())
        }
    },
).pointerInput(constraints) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        handleZoomPanGesture(
            constraints = constraints,
            getScale = getScale,
            getOffset = getOffset,
            onTransform = onTransform,
        )
    }
}

private suspend fun AwaitPointerEventScope.handleZoomPanGesture(
    constraints: Constraints,
    getScale: () -> Float,
    getOffset: () -> Offset,
    onTransform: (Float, Offset) -> Unit,
) {
    do {
        val event = awaitPointerEvent()
        val canceled = event.changes.any { it.isConsumed }
        if (!canceled) {
            processZoomPanEvent(
                event = event,
                constraints = constraints,
                getScale = getScale,
                getOffset = getOffset,
                onTransform = onTransform,
            )
        }
    } while (!canceled && event.changes.any { it.pressed })
}

private fun processZoomPanEvent(
    event: PointerEvent,
    constraints: Constraints,
    getScale: () -> Float,
    getOffset: () -> Offset,
    onTransform: (Float, Offset) -> Unit,
) {
    val currentScale = getScale()
    val zoomChange = event.calculateZoom()
    if (currentScale <= 1f && zoomChange == 1f) return

    val next = calculateNextTransform(
        currentScale = currentScale,
        currentOffset = getOffset(),
        zoomChange = zoomChange,
        panChange = event.calculatePan(),
        constraints = constraints,
    )
    onTransform(next.scale, next.offset)

    // consume the gesture so pager doesn't intercept it while zoomed in
    if (next.scale > 1f) {
        event.changes.forEach {
            if (it.positionChanged()) {
                it.consume()
            }
        }
    }
}

private fun calculateNextTransform(
    currentScale: Float,
    currentOffset: Offset,
    zoomChange: Float,
    panChange: Offset,
    constraints: Constraints,
): ZoomTransform {
    val extraWidth = (currentScale - 1) * constraints.maxWidth
    val extraHeight = (currentScale - 1) * constraints.maxHeight
    val maxX = extraWidth / 2
    val maxY = extraHeight / 2

    val newScale = (currentScale * zoomChange).coerceIn(1f, MAX_ZOOM)
    val newOffset =
        if (newScale > 1f) {
            Offset(
                x =
                (currentOffset.x + panChange.x * newScale).coerceIn(
                    minimumValue = -maxX,
                    maximumValue = maxX,
                ),
                y =
                (currentOffset.y + panChange.y * newScale).coerceIn(
                    minimumValue = -maxY,
                    maximumValue = maxY,
                ),
            )
        } else {
            Offset.Zero
        }
    return ZoomTransform(scale = newScale, offset = newOffset)
}

@Composable
private fun ZoomableImageLoadingIndicator(progress: Float?, modifier: Modifier = Modifier) {
    val effectiveProgress =
        if (progress != null) {
            progress
        } else {
            val transition = rememberInfiniteTransition()
            val animatedProgress by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                InfiniteRepeatableSpec(
                    animation = tween(LOADING_ANIMATION_DURATION),
                ),
            )
            animatedProgress
        }
    CustomProgressIndicator(
        modifier = modifier,
        progress = { effectiveProgress },
    )
}

@Composable
@Preview
private fun ZoomableImagePreview() {
    PreviewWrapper {
        ZoomableImage(url = "fake-image")
    }
}
