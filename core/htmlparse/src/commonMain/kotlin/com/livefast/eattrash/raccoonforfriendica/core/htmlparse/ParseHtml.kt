package com.livefast.eattrash.raccoonforfriendica.core.htmlparse

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.sp
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import com.mohamedrejeb.ksoup.entities.KsoupEntities
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlHandler
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlParser

private const val PARAGRAPH_BREAK_NEWLINES = 2
private const val LIST_START_NEWLINES = 1
private val QUOTE_INDENT = 8.sp
private val HEADING_TAGS = setOf("h1", "h2", "h3", "h4", "h5", "h6")
private val INLINE_SPAN_STYLES =
    mapOf(
        "b" to SpanStyle(fontWeight = FontWeight.Bold),
        "strong" to SpanStyle(fontWeight = FontWeight.Bold),
        "u" to SpanStyle(textDecoration = TextDecoration.Underline),
        "i" to SpanStyle(fontStyle = FontStyle.Italic),
        "em" to SpanStyle(fontStyle = FontStyle.Italic),
        "s" to SpanStyle(textDecoration = TextDecoration.LineThrough),
        "code" to SpanStyle(fontFamily = FontFamily.Monospace),
    )

fun String.parseHtml(
    linkColor: Color,
    quoteColor: Color,
    requiresHtmlDecode: Boolean = true,
    hideInlineQuotes: Boolean = false,
): AnnotatedString {
    val context =
        HtmlParseContext(
            linkColor = linkColor,
            quoteColor = quoteColor,
            hideInlineQuotes = hideInlineQuotes,
        )
    val handler =
        KsoupHtmlHandler
            .Builder()
            .onOpenTag { name, attributes, _ ->
                context.onOpenTag(name, attributes)
            }.onCloseTag { name, _ ->
                context.onCloseTag(name)
            }.onText { text ->
                context.onText(text)
            }.build()

    val html = sanitize(requiresHtmlDecode)

    KsoupHtmlParser(handler).apply {
        write(html)
        end()
    }

    return safeCall {
        context.builder.toAnnotatedString()
    } ?: AnnotatedString(text = "")
}

private class HtmlParseContext(
    private val linkColor: Color,
    private val quoteColor: Color,
    private val hideInlineQuotes: Boolean,
) {
    val builder = AnnotatedString.Builder()
    private var inOrderedList = false
    private var inInlineQuote = false
    private var orderedListIndex = 0
    private var trailingNewlines = 0

    private val shouldShowContent: Boolean
        get() = !(hideInlineQuotes && inInlineQuote)

    fun onOpenTag(name: String, attributes: Map<String, String>) {
        val inlineStyle = INLINE_SPAN_STYLES[name]
        if (inlineStyle != null) {
            builder.pushStyle(inlineStyle)
            return
        }

        when (name) {
            "p" -> handleOpenParagraph(attributes)

            "span" -> Unit

            "br" -> appendText("\n")

            "ul" -> ensureNewlines(LIST_START_NEWLINES)

            "a" -> {
                builder.pushStringAnnotation(
                    tag = "link",
                    annotation = attributes["href"].orEmpty(),
                )
                builder.pushStyle(
                    SpanStyle(
                        color = linkColor,
                        textDecoration = TextDecoration.Underline,
                    ),
                )
            }

            in HEADING_TAGS -> {
                builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                ensureNewlines(PARAGRAPH_BREAK_NEWLINES)
            }

            "ol" -> {
                ensureNewlines(LIST_START_NEWLINES)
                inOrderedList = true
            }

            "li" -> appendListItemMarker()

            "blockquote" -> {
                builder.pushStyle(
                    ParagraphStyle(
                        textIndent =
                        TextIndent(
                            firstLine = QUOTE_INDENT,
                            restLine = QUOTE_INDENT,
                        ),
                    ),
                )
                builder.pushStyle(
                    SpanStyle(
                        color = quoteColor,
                        fontStyle = FontStyle.Italic,
                    ),
                )
            }

            "img" -> appendImageTag(attributes)

            else -> println("onOpenTag: Unhandled tag $name")
        }
    }

    fun onCloseTag(name: String) {
        when (name) {
            "p" -> inInlineQuote = false

            "span", "br", "img", "ul" -> Unit

            in INLINE_SPAN_STYLES ->
                safeCall {
                    builder.pop()
                }

            "a" ->
                safeCall {
                    builder.pop() // corresponds to pushStyle
                    builder.pop() // corresponds to pushStringAnnotation
                }

            in HEADING_TAGS -> builder.pop()

            "ol" -> {
                orderedListIndex = 0
                inOrderedList = false
            }

            "li" -> appendText("\n")

            "blockquote" ->
                safeCall {
                    builder.pop() // corresponds to pushStyle (ParagraphStyle)
                    builder.pop() // corresponds to pushStyle (SpanStyle)
                }

            else -> println("onCloseTag: Unhandled tag $name")
        }
    }

    fun onText(text: String) {
        // remove any elements with the quote-inline CSS class when hideInlineQuotes is enabled
        if (shouldShowContent) {
            appendText(text)
        }
    }

    private fun handleOpenParagraph(attributes: Map<String, String>) {
        inInlineQuote = attributes["class"]?.contains("quote-inline") == true
        if (shouldShowContent) {
            ensureNewlines(PARAGRAPH_BREAK_NEWLINES)
        }
    }

    private fun ensureNewlines(count: Int) {
        if (builder.length == 0) return
        val missing = (count - trailingNewlines).coerceAtLeast(0)
        repeat(missing) {
            appendText("\n")
        }
    }

    private fun appendText(text: String) {
        builder.append(text)
        val trailing = text.takeLastWhile { it in "\r\n" }
        val newlineCount = trailing.count { it == '\n' }
        trailingNewlines =
            if (trailing.length == text.length) {
                trailingNewlines + newlineCount
            } else {
                newlineCount
            }
    }

    private fun appendListItemMarker() {
        if (inOrderedList) {
            orderedListIndex++
            appendText(" $orderedListIndex. ")
        } else {
            appendText(" • ")
        }
    }

    private fun appendImageTag(attributes: Map<String, String>) {
        val url = attributes["src"]
        val alt = attributes["alt"]
        val altAttr = if (!alt.isNullOrBlank()) " alt=\"$alt\"" else ""
        appendText("<img src=\"$url\"$altAttr />")
    }
}

private fun String.sanitize(requiresHtmlDecode: Boolean): String = run {
    if (requiresHtmlDecode) {
        KsoupEntities.decodeHtml(this)
    } else {
        this
    }
}.replace(
    regex = Regex("<p><br\\s*?/?></p>"),
    replacement = "<br/>",
).replace(
    regex = Regex("<p><br\\s*?/?>"),
    replacement = "<p>",
)
