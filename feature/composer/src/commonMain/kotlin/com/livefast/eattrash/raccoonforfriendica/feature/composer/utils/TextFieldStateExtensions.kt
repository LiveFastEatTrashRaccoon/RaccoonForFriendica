package com.livefast.eattrash.raccoonforfriendica.feature.composer.utils

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.MarkupMode
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.ComposerTokenType
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.LinkInfo
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.TextFormat

internal fun TextFieldState.selectedTextOrNull(): String? {
    if (selection.collapsed) {
        return null
    }
    val start = selection.min.coerceIn(0, text.length)
    val end = selection.max.coerceIn(0, text.length)
    return text.substring(start, end)
}

internal fun TextFieldState.insertAtCursor(text: String) {
    edit {
        val start = selection.min.coerceIn(0, length)
        val end = selection.max.coerceIn(0, length)
        replace(start = start, end = end, text = text)
        selection = TextRange((start + text.length).coerceIn(0, length))
    }
}

private fun TextFieldState.wrapSelection(before: String, after: String) {
    if (before.isEmpty() && after.isEmpty()) {
        return
    }
    edit {
        val start = selection.min.coerceIn(0, length)
        val end = selection.max.coerceIn(0, length)
        val selectedText = asCharSequence().substring(start, end)
        val replacement = "$before$selectedText$after"
        replace(start = start, end = end, text = replacement)
        val newStart = (start + before.length).coerceIn(0, length)
        val newEnd = (end + before.length).coerceIn(0, length)
        selection =
            if (start == end) {
                TextRange(newStart)
            } else {
                TextRange(start = newStart, end = newEnd)
            }
    }
}

internal fun TextFieldState.applyFormat(format: TextFormat, mode: MarkupMode) {
    val delimiters = format.delimiters(mode)
    wrapSelection(before = delimiters.first, after = delimiters.second)
}

internal fun TextFieldState.insertCustomEmoji(code: String) {
    insertAtCursor(":$code:")
}

internal fun TextFieldState.insertMention(handle: String, privateToGroup: Boolean = false) {
    val prefix = if (privateToGroup) "!" else "@"
    insertAtCursor("$prefix$handle ")
}

internal fun TextFieldState.insertList(mode: MarkupMode) {
    val delimiters =
        when (mode) {
            MarkupMode.BBCode ->
                buildString {
                    appendLine()
                    appendLine("[ul]")
                    append("[li]")
                } to
                    buildString {
                        appendLine("[/li]")
                        append("[/ul]")
                    }

            MarkupMode.HTML ->
                buildString {
                    appendLine()
                    appendLine("<ul>")
                    append("<li>")
                } to "</li></ul>"

            MarkupMode.Markdown ->
                buildString {
                    appendLine()
                    appendLine()
                    append("* ")
                } to "\n"

            MarkupMode.PlainText -> "\n- " to "\n"
        }
    wrapSelection(before = delimiters.first, after = delimiters.second)
}

internal fun TextFieldState.insertLink(link: LinkInfo, mode: MarkupMode) {
    val delimiters =
        when (mode) {
            MarkupMode.HTML -> "<a href='${link.url}'>" to "</a>"
            MarkupMode.BBCode -> "[url=${link.url}]" to "[/url]"
            MarkupMode.Markdown -> "[" to "](${link.url})"
            MarkupMode.PlainText -> link.url to ""
        }
    val replacement = "${delimiters.first}${link.anchor}${delimiters.second}"
    val cursorOffset =
        if (link.anchor.isEmpty()) {
            delimiters.first.length
        } else {
            replacement.length
        }
    edit {
        val start = selection.min.coerceIn(0, length)
        val end = selection.max.coerceIn(0, length)
        replace(start = start, end = end, text = replacement)
        selection = TextRange((start + cursorOffset).coerceIn(0, length))
    }
}

internal fun TextFieldState.insertInlineImage(attachment: AttachmentModel, description: String) {
    val primaryUrl = attachment.url
    val secondaryUrl = attachment.thumbnail ?: attachment.previewUrl ?: primaryUrl
    insertAtCursor("\n[url=$primaryUrl][img=$secondaryUrl]$description[/img][/url]\n")
}

internal fun TextFieldState.completeToken(type: ComposerTokenType, value: String) {
    if (!selection.collapsed) {
        return
    }
    val currentPosition = selection.start - 1
    val currentText = text.toString()
    val match = type.regex.findAll(currentText).firstOrNull { it.range.contains(currentPosition) } ?: return
    val replacement = "${type.prefix}$value"
    edit {
        val start = match.range.first
        val end = match.range.last + 1
        replace(start = start, end = end, text = replacement)
        selection = TextRange((start + replacement.length).coerceIn(0, length))
    }
}
