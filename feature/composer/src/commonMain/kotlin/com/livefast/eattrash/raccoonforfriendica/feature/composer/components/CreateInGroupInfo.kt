package com.livefast.eattrash.raccoonforfriendica.feature.composer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_create_thread_in_group
import com.livefast.eattrash.raccoonforfriendica.core.resources.post_add
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun CreateInGroupInfo(username: String, modifier: Modifier = Modifier) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Icon(
            modifier = Modifier.size(IconSize.s),
            imageVector = vectorResource(CoreRes.drawable.post_add),
            contentDescription = null,
            tint = ancillaryColor,
        )
        Text(
            text =
            buildAnnotatedString {
                append(stringResource(CoreRes.string.action_create_thread_in_group))
                append(" ")
                withStyle(SpanStyle(color = fullColor)) {
                    append(username)
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = ancillaryColor,
        )
    }
}

@Composable
@Preview
private fun CreateInGroupInfoPreview() {
    PreviewWrapper {
        Surface {
            CreateInGroupInfo(
                username = "Group name",
            )
        }
    }
}
