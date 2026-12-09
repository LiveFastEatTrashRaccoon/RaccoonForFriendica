package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.htmlparse.prettifyHtml
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_view_details
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_circle_down
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_circle_up
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_close
import com.livefast.eattrash.raccoonforfriendica.core.resources.creation_date
import com.livefast.eattrash.raccoonforfriendica.core.resources.dislikes_count
import com.livefast.eattrash.raccoonforfriendica.core.resources.extended_social_info_favorites
import com.livefast.eattrash.raccoonforfriendica.core.resources.schedule
import com.livefast.eattrash.raccoonforfriendica.core.resources.update
import com.livefast.eattrash.raccoonforfriendica.core.resources.update_date
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.Visibility
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toIcon
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toReadableName
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun PostDetailDialog(post: PostModel, modifier: Modifier = Modifier, onClose: (() -> Unit)? = null) {
    val fullColor = MaterialTheme.colorScheme.onBackground

    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke()
        },
        content = {
            Column(
                modifier =
                Modifier
                    .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
                    .padding(Spacing.m),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(
                    text = stringResource(CoreRes.string.action_view_details),
                    style = MaterialTheme.typography.titleMedium,
                    color = fullColor,
                )

                PostDetailContentList(
                    modifier =
                    Modifier
                        .padding(vertical = Spacing.s, horizontal = Spacing.xs)
                        .heightIn(max = 400.dp),
                    post = post,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            onClose?.invoke()
                        },
                    ) {
                        Text(text = stringResource(CoreRes.string.button_close))
                    }
                }
            }
        },
    )
}

@Composable
private fun PostDetailContentList(post: PostModel, modifier: Modifier = Modifier) {
    val creationDate = post.created.orEmpty()
    val updateDate = post.updated.orEmpty()

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        item {
            PostDetailHeader(
                sourcePlatform = post.sourcePlatform.orEmpty(),
                sourceProtocol = post.sourceProtocol.orEmpty(),
                visibility = post.visibility,
            )
        }

        post.title?.takeIf { it.trim().isNotEmpty() }?.also { title ->
            item {
                PostDetailMonospaceText(
                    text = title.prettifyHtml(),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        post.spoiler?.takeIf { it.trim().isNotEmpty() }?.also { spoiler ->
            item {
                PostDetailMonospaceText(
                    text = spoiler.prettifyHtml(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        post.content.takeIf { it.trim().isNotEmpty() }?.also { content ->
            item {
                PostDetailMonospaceText(
                    text = content.prettifyHtml(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        if (post.attachments.isNotEmpty()) {
            item {
                PostDetailAttachments(
                    attachmentUrls = post.attachments.map { it.url },
                )
            }
        }

        if (updateDate.isNotEmpty()) {
            item {
                PostDetailDateRow(
                    icon = vectorResource(CoreRes.drawable.update),
                    contentDescription = stringResource(CoreRes.string.update_date),
                    date = updateDate,
                )
            }
        }

        if (creationDate.isNotEmpty()) {
            item {
                PostDetailDateRow(
                    icon = vectorResource(CoreRes.drawable.schedule),
                    contentDescription = stringResource(CoreRes.string.creation_date),
                    date = creationDate,
                )
            }
        }

        item {
            PostDetailReactionsRow(
                favoriteCount = post.favoriteCount,
                dislikesCount = post.dislikesCount,
            )
        }
    }
}

@Composable
private fun PostDetailHeader(
    sourcePlatform: String,
    sourceProtocol: String,
    visibility: Visibility,
    modifier: Modifier = Modifier,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Text(
            style = MaterialTheme.typography.labelMedium,
            text = sourcePlatform,
            color = fullColor,
        )
        if (sourceProtocol.isNotEmpty()) {
            Text(
                style = MaterialTheme.typography.labelMedium,
                text = "($sourceProtocol)",
                color = fullColor,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            style = MaterialTheme.typography.labelMedium,
            text = visibility.toReadableName(),
            color = fullColor,
        )
        Icon(
            modifier = Modifier.size(IconSize.s),
            imageVector = visibility.toIcon(),
            contentDescription = visibility.toReadableName(),
            tint = fullColor,
        )
    }
}

@Composable
private fun PostDetailMonospaceText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    SelectionContainer(modifier = modifier) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = text,
            style = style.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun PostDetailAttachments(attachmentUrls: List<String>, modifier: Modifier = Modifier) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    Column(modifier = modifier) {
        HorizontalDivider()
        Column(
            modifier = Modifier.padding(vertical = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            SelectionContainer {
                for (url in attachmentUrls) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = url,
                        style =
                        MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        color = fullColor,
                    )
                }
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun PostDetailDateRow(
    icon: ImageVector,
    contentDescription: String,
    date: String,
    modifier: Modifier = Modifier,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(IconSize.s),
            imageVector = icon,
            contentDescription = contentDescription,
            tint = fullColor,
        )
        Text(
            text = date,
            style =
            MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
            ),
            color = fullColor,
        )
    }
}

@Composable
private fun PostDetailReactionsRow(favoriteCount: Int, dislikesCount: Int, modifier: Modifier = Modifier) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Icon(
            modifier = Modifier.size(IconSize.s),
            imageVector = vectorResource(CoreRes.drawable.arrow_circle_up),
            contentDescription = pluralStringResource(
                CoreRes.plurals.extended_social_info_favorites,
                favoriteCount,
                favoriteCount,
            ),
            tint = fullColor,
        )
        Text(
            text = "$favoriteCount",
            style = MaterialTheme.typography.labelLarge,
            color = fullColor,
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            modifier = Modifier.size(IconSize.s),
            imageVector = vectorResource(CoreRes.drawable.arrow_circle_down),
            contentDescription = pluralStringResource(CoreRes.plurals.dislikes_count, dislikesCount, dislikesCount),
            tint = fullColor,
        )
        Text(
            text = "$dislikesCount",
            style = MaterialTheme.typography.labelLarge,
            color = fullColor,
        )
    }
}
