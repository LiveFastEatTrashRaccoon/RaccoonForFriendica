package com.livefast.eattrash.raccoonforfriendica.domain.identity.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.markup_mode_bbcode
import com.livefast.eattrash.raccoonforfriendica.core.resources.markup_mode_html
import com.livefast.eattrash.raccoonforfriendica.core.resources.markup_mode_markdown
import com.livefast.eattrash.raccoonforfriendica.core.resources.markup_mode_plain_text
import org.jetbrains.compose.resources.stringResource

sealed interface MarkupMode {
    val supportsRichEditing: Boolean

    data object PlainText : MarkupMode {
        override val supportsRichEditing: Boolean get() = false
    }

    data object HTML : MarkupMode {
        override val supportsRichEditing: Boolean get() = true
    }

    data object BBCode : MarkupMode {
        override val supportsRichEditing: Boolean get() = true
    }

    data object Markdown : MarkupMode {
        override val supportsRichEditing: Boolean get() = true
    }
}

@Composable
fun MarkupMode.toReadableName() = when (this) {
    MarkupMode.BBCode -> stringResource(CoreRes.string.markup_mode_bbcode)
    MarkupMode.HTML -> stringResource(CoreRes.string.markup_mode_html)
    MarkupMode.Markdown -> stringResource(CoreRes.string.markup_mode_markdown)
    MarkupMode.PlainText -> stringResource(CoreRes.string.markup_mode_plain_text)
}

fun Int.toMarkupMode(): MarkupMode = when (this) {
    1 -> MarkupMode.HTML
    2 -> MarkupMode.BBCode
    3 -> MarkupMode.Markdown
    else -> MarkupMode.PlainText
}

fun MarkupMode.toInt() = when (this) {
    MarkupMode.HTML -> 1
    MarkupMode.BBCode -> 2
    MarkupMode.Markdown -> 3
    MarkupMode.PlainText -> 0
}
