package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_show_original
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_loading_translation
import com.livefast.eattrash.raccoonforfriendica.core.resources.translated_from
import com.livefast.eattrash.raccoonforfriendica.core.resources.translated_using
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.getAnimatedDots
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TranslationFooter(
    modifier: Modifier = Modifier,
    lang: String? = null,
    provider: String? = null,
    translationLoading: Boolean = false,
    isShowingTranslation: Boolean = false,
    onShowOriginal: (() -> Unit)? = null,
) {
    val translationFooterContent =
        buildAnnotatedString {
            when {
                translationLoading -> {
                    append(stringResource(CoreRes.string.message_loading_translation))
                    append(" ")
                    val animatedPart = getAnimatedDots().padEnd(3, ' ')
                    append(animatedPart)
                }

                isShowingTranslation -> {
                    if (lang != null) {
                        append(stringResource(CoreRes.string.translated_from, lang.uppercase()))
                        if (!provider.isNullOrEmpty()) {
                            append(" (")
                            append(stringResource(CoreRes.string.translated_using, provider))
                            append(")")
                        }
                        if (onShowOriginal != null) {
                            append(" ")
                            withLink(
                                LinkAnnotation.Clickable(
                                    tag = "action-show-original",
                                    linkInteractionListener = {
                                        onShowOriginal()
                                    },
                                    styles =
                                    TextLinkStyles(
                                        style =
                                        SpanStyle(
                                            color = MaterialTheme.colorScheme.primary,
                                            textDecoration = TextDecoration.Underline,
                                        ),
                                    ),
                                ),
                            ) {
                                append(stringResource(CoreRes.string.action_show_original))
                            }
                        }
                    }
                }

                else -> Unit
            }
        }
    if (translationFooterContent.isNotEmpty()) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = translationFooterContent,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA),
            )
        }
    }
}
