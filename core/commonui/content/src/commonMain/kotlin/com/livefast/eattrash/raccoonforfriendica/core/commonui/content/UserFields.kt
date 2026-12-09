package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.htmlparse.parseHtml
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.verified
import com.livefast.eattrash.raccoonforfriendica.core.resources.verified_field
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.FieldModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val FIELD_KEY_FONT_WEIGHT = 350

@Composable
fun UserFields(
    modifier: Modifier = Modifier,
    fields: List<FieldModel> = emptyList(),
    autoloadImages: Boolean = true,
    onOpenUrl: OpenUrlCallback? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Column(
        modifier = modifier.padding(horizontal = Spacing.s),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        for (field in fields) {
            Row(
                modifier = Modifier.padding(end = Spacing.xxs),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    modifier = Modifier.weight(0.5f),
                    text = field.key.uppercase(),
                    color = ancillaryColor,
                    style =
                    MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight(FIELD_KEY_FONT_WEIGHT),
                    ),
                )
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.weight(1f),
                ) {
                    val annotatedContent =
                        field.value.parseHtml(
                            linkColor = MaterialTheme.colorScheme.primary,
                            quoteColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA),
                        )
                    TextWithCustomEmojis(
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        text = annotatedContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoloadImages = autoloadImages,
                        onOpenUrl = { url ->
                            onOpenUrl?.invoke(url, false)
                        },
                    )
                }
                if (field.verified) {
                    Icon(
                        modifier = Modifier.size(IconSize.s),
                        imageVector = vectorResource(CoreRes.drawable.verified),
                        contentDescription = stringResource(CoreRes.string.verified_field),
                        tint = Color.Green,
                    )
                } else {
                    Spacer(modifier = Modifier.width(IconSize.s))
                }
            }
        }
    }
}
