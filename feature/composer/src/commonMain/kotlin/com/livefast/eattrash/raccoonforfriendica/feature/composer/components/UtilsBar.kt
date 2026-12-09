package com.livefast.eattrash.raccoonforfriendica.feature.composer.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_insert_inline_image
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_insert_link
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_submit
import com.livefast.eattrash.raccoonforfriendica.core.resources.add_photo_alternate
import com.livefast.eattrash.raccoonforfriendica.core.resources.camera
import com.livefast.eattrash.raccoonforfriendica.core.resources.code
import com.livefast.eattrash.raccoonforfriendica.core.resources.format_bold
import com.livefast.eattrash.raccoonforfriendica.core.resources.format_italic
import com.livefast.eattrash.raccoonforfriendica.core.resources.format_monospace
import com.livefast.eattrash.raccoonforfriendica.core.resources.format_strikethrough
import com.livefast.eattrash.raccoonforfriendica.core.resources.format_underlined
import com.livefast.eattrash.raccoonforfriendica.core.resources.link
import com.livefast.eattrash.raccoonforfriendica.core.resources.pick_from_gallery_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.save
import com.livefast.eattrash.raccoonforfriendica.core.resources.schedule_send
import com.livefast.eattrash.raccoonforfriendica.core.resources.send
import com.livefast.eattrash.raccoonforfriendica.core.resources.strikethrough_s
import com.livefast.eattrash.raccoonforfriendica.feature.composer.PublicationType
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun UtilsBar(
    publicationType: PublicationType,
    modifier: Modifier = Modifier,
    attachmentsEnabled: Boolean = false,
    supportsRichEditing: Boolean = true,
    supportsInlineImages: Boolean = false,
    onClickLink: (() -> Unit)? = null,
    onClickAttachment: (() -> Unit)? = null,
    onClickBold: (() -> Unit)? = null,
    onClickItalic: (() -> Unit)? = null,
    onClickUnderline: (() -> Unit)? = null,
    onClickStrikethrough: (() -> Unit)? = null,
    onClickCode: (() -> Unit)? = null,
    onClickInlineImage: (() -> Unit)? = null,
    onSubmit: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.padding(horizontal = Spacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        ) {
            // add picture (from device gallery) button
            IconButton(
                enabled = attachmentsEnabled,
                onClick = {
                    onClickAttachment?.invoke()
                },
            ) {
                Icon(
                    imageVector = vectorResource(CoreRes.drawable.camera),
                    contentDescription = stringResource(CoreRes.string.pick_from_gallery_dialog_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (supportsInlineImages) {
                IconButton(
                    onClick = {
                        onClickInlineImage?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.add_photo_alternate),
                        contentDescription = stringResource(CoreRes.string.action_insert_inline_image),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (supportsRichEditing) {
                // insert link button
                IconButton(
                    onClick = {
                        onClickLink?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.link),
                        contentDescription = stringResource(CoreRes.string.action_insert_link),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // bold format button
                IconButton(
                    onClick = {
                        onClickBold?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.format_bold),
                        contentDescription = stringResource(CoreRes.string.format_bold),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // italic format button
                IconButton(
                    onClick = {
                        onClickItalic?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.format_italic),
                        contentDescription = stringResource(CoreRes.string.format_italic),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // underlined format button
                IconButton(
                    onClick = {
                        onClickUnderline?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.format_underlined),
                        contentDescription = stringResource(CoreRes.string.format_underlined),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // strikethrough format button
                IconButton(
                    onClick = {
                        onClickStrikethrough?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.strikethrough_s),
                        contentDescription = stringResource(CoreRes.string.format_strikethrough),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // monospace format button
                IconButton(
                    onClick = {
                        onClickCode?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.code),
                        contentDescription = stringResource(CoreRes.string.format_monospace),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // send/schedule/save button
        IconButton(
            onClick = {
                onSubmit?.invoke()
            },
        ) {
            Icon(
                imageVector =
                when (publicationType) {
                    PublicationType.Draft -> vectorResource(CoreRes.drawable.save)
                    is PublicationType.Scheduled -> vectorResource(CoreRes.drawable.schedule_send)
                    else -> vectorResource(CoreRes.drawable.send)
                },
                contentDescription = stringResource(CoreRes.string.action_submit),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
