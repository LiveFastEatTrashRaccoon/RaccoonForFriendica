package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.abc
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_show_content_description
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.math.roundToInt

private const val ALT_TEXT_BACKGROUND_ALPHA = 0.9f

@Composable
internal fun AltTextPopupButton(
    description: String,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
) {
    var showingAltText by remember { mutableStateOf(false) }
    var popupOffset by remember { mutableStateOf(Offset.Zero) }
    val additionalOffset = with(LocalDensity.current) { Spacing.xl.toPx().roundToInt() }

    Box(modifier = modifier) {
        if (showingAltText) {
            Popup(
                offset =
                IntOffset(
                    x = 0,
                    y = popupOffset.y.roundToInt() - additionalOffset,
                ),
                onDismissRequest = {},
                content = {
                    Box(
                        modifier =
                        Modifier
                            .padding(Spacing.s)
                            .background(
                                color =
                                MaterialTheme.colorScheme
                                    .surfaceColorAtElevation(5.dp)
                                    .copy(alpha = ALT_TEXT_BACKGROUND_ALPHA),
                                shape = RoundedCornerShape(CornerSize.xl),
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                showingAltText = false
                            }
                            .padding(
                                vertical = Spacing.s,
                                horizontal = Spacing.m,
                            ),
                    ) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        }
        IconButton(
            modifier =
            Modifier.onGloballyPositioned {
                popupOffset = it.positionInParent()
            },
            onClick = {
                showingAltText = !showingAltText
            },
        ) {
            Icon(
                modifier = iconModifier,
                imageVector = vectorResource(CoreRes.drawable.abc),
                contentDescription = stringResource(CoreRes.string.action_show_content_description),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}
