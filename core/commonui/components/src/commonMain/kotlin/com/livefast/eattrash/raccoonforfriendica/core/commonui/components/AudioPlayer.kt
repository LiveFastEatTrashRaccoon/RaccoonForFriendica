package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import chaintech.videoplayer.host.MediaPlayerHost
import chaintech.videoplayer.model.AudioFile
import chaintech.videoplayer.model.AudioPlayerConfig
import chaintech.videoplayer.ui.audio.AudioPlayerComposable
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_play
import com.livefast.eattrash.raccoonforfriendica.core.resources.music_note
import com.livefast.eattrash.raccoonforfriendica.core.resources.play_arrow_fill
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val ALBUM_ART_BOTTOM_SPACER_WEIGHT = 0.05f
private const val ALBUM_ART_HEIGHT_FRACTION = 0.7f
private const val ALBUM_ART_ICON_FRACTION = 0.8f

private val CONTROLS_BOTTOM_PADDING = 4.dp

@Composable
fun AudioPlayer(urls: List<String>, titles: List<String>, modifier: Modifier = Modifier, autoplay: Boolean = false) {
    if (urls.isEmpty()) return
    var isInitial by remember { mutableStateOf(true) }

    if (!autoplay && isInitial) {
        FakeAudioPlayerComposable(
            modifier = modifier,
            audioPlayerConfig = AudioPlayerConfig(controlsBottomPadding = CONTROLS_BOTTOM_PADDING),
            onPlay = {
                isInitial = false
            },
        )
    } else {
        val playerHost =
            remember {
                MediaPlayerHost(
                    mediaUrl = urls.first(),
                )
            }
        AudioPlayerComposable(
            modifier = modifier,
            audioPlayerConfig = AudioPlayerConfig(controlsBottomPadding = CONTROLS_BOTTOM_PADDING),
            playerHost = playerHost,
            audios =
            urls.mapIndexed { idx, url ->
                AudioFile(
                    audioUrl = url,
                    audioTitle = titles.getOrNull(idx).orEmpty(),
                )
            },
        )
    }
}

/**
 * Create a "fake" player with the same aspect as the original one, when tapping on the play
 * button it calls the onPlay callback which can be used to display the real player.
 *
 * It also hides all the controls except "play" in order to make it easier to skip with talkback.
 */
@Composable
private fun FakeAudioPlayerComposable(
    audioPlayerConfig: AudioPlayerConfig,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(audioPlayerConfig.backgroundColor),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = audioPlayerConfig.controlsBottomPadding),
                verticalArrangement = Arrangement.spacedBy(30.dp),
            ) {
                FakeAlbumArt(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(0.5f),
                    coverBackground = audioPlayerConfig.coverBackground,
                )

                if (audioPlayerConfig.isControlsVisible) {
                    FakeAudioSeekBar(
                        modifier = Modifier.fillMaxWidth(),
                        thumbColor = audioPlayerConfig.seekBarThumbColor,
                        inactiveTrackColor = audioPlayerConfig.seekBarInactiveTrackColor,
                        activeTrackColor = audioPlayerConfig.seekBarActiveTrackColor,
                        durationColor = audioPlayerConfig.fontColor,
                        durationTextStyle = audioPlayerConfig.durationTextStyle,
                    )

                    val controlPanelHeight =
                        max(
                            audioPlayerConfig.pauseResumeIconSize,
                            audioPlayerConfig.previousNextIconSize,
                        )

                    FakeAudioPlayControl(
                        modifier = Modifier.fillMaxWidth(),
                        panelHeight = controlPanelHeight,
                        iconTintColor = audioPlayerConfig.iconsTintColor,
                        onPlay = onPlay,
                    )
                }
            }
        }
    }
}

@Composable
private fun FakeAlbumArt(coverBackground: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 25.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(modifier = Modifier.weight(0.25f))
        // fake AlbumArt
        Box(
            modifier =
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(ALBUM_ART_HEIGHT_FRACTION)
                .clip(RoundedCornerShape(CornerSize.l))
                .background(
                    color = coverBackground,
                    shape = RoundedCornerShape(CornerSize.l),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(CoreRes.drawable.music_note),
                contentDescription = "",
                tint = Color.White,
                modifier = Modifier.fillMaxSize(ALBUM_ART_ICON_FRACTION), // Scale down the icon size
            )
        }
        Spacer(modifier = Modifier.weight(ALBUM_ART_BOTTOM_SPACER_WEIGHT))
    }
}

@Composable
private fun FakeAudioSeekBar(
    thumbColor: Color,
    inactiveTrackColor: Color,
    activeTrackColor: Color,
    durationColor: Color,
    durationTextStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Slider(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .height(25.dp)
                    .clearAndSetSemantics { },
                enabled = false,
                value = 0f,
                onValueChange = {},
                colors =
                SliderDefaults.colors(
                    thumbColor = thumbColor,
                    inactiveTrackColor = inactiveTrackColor,
                    activeTrackColor = activeTrackColor,
                ),
            )

            // fake TimeDetails
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "--:--",
                    color = durationColor,
                    style = durationTextStyle,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "--:--",
                    color = durationColor,
                    style = durationTextStyle,
                )
            }
        }
    }
}

@Composable
private fun FakeAudioPlayControl(
    panelHeight: Dp,
    iconTintColor: Color,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.height(panelHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        IconButton(
            onClick = onPlay,
        ) {
            Icon(
                imageVector = vectorResource(CoreRes.drawable.play_arrow_fill),
                contentDescription = stringResource(CoreRes.string.action_play),
                tint = iconTintColor,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
@Preview
private fun AudioPlayerPreview() {
    PreviewWrapper {
        AudioPlayer(
            modifier = Modifier.height(250.dp),
            urls = emptyList(),
            titles = emptyList(),
            autoplay = false,
        )
    }
}
