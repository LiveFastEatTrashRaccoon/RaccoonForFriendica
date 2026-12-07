package com.livefast.eattrash.raccoonforfriendica.feature.composer.data

import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.MarkupMode

internal enum class TextFormat(
    private val html: Pair<String, String>,
    private val bbCode: Pair<String, String>,
    private val markdown: Pair<String, String>,
) {
    Bold(html = "<b>" to "</b>", bbCode = "[b]" to "[/b]", markdown = "**" to "**"),
    Italic(html = "<i>" to "</i>", bbCode = "[i]" to "[/i]", markdown = "*" to "*"),
    Underline(html = "<u>" to "</u>", bbCode = "[u]" to "[/u]", markdown = "<u>" to "</u>"),
    Strikethrough(html = "<s>" to "</s>", bbCode = "[s]" to "[/s]", markdown = "~~" to "~~"),
    Code(html = "<code>" to "</code>", bbCode = "[code]" to "[/code]", markdown = "`" to "`"),
    ;

    fun delimiters(mode: MarkupMode): Pair<String, String> = when (mode) {
        MarkupMode.HTML -> html
        MarkupMode.BBCode -> bbCode
        MarkupMode.Markdown -> markdown
        MarkupMode.PlainText -> "" to ""
    }
}
