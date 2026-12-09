package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.VideoPlayerPreview
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_full_screen
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_load
import com.livefast.eattrash.raccoonforfriendica.core.resources.play_arrow_fill
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ContentVideo(
    url: String,
    modifier: Modifier = Modifier,
    sensitive: Boolean = false,
    autoload: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    var shouldBeRendered by remember { mutableStateOf(autoload) }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (shouldBeRendered) {
            VideoPlayerPreview(
                modifier =
                Modifier
                    .fillMaxSize()
                    .blur(radius = if (sensitive) 60.dp else 0.dp),
                url = url,
            )
            if (onClick != null) {
                FilledIconButton(
                    colors =
                    IconButtonDefaults.filledIconButtonColors().copy(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    modifier =
                    Modifier
                        .align(Alignment.Center)
                        .padding(
                            start = Spacing.xs,
                        ),
                    onClick = onClick,
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.play_arrow_fill),
                        contentDescription = stringResource(CoreRes.string.action_open_full_screen),
                    )
                }
            }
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
    }
}

@Composable
@Preview
private fun ContentVideoPreview() {
    PreviewWrapper {
        ContentVideo(
            url = "fake-url",
            onClick = {},
        )
    }
}
