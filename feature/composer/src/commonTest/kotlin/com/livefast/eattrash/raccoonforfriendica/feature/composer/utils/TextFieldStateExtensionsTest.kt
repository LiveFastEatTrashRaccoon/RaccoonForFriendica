package com.livefast.eattrash.raccoonforfriendica.feature.composer.utils

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.MarkupMode
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.ComposerTokenType
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.LinkInfo
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.TextFormat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TextFieldStateExtensionsTest {

    @Test
    fun `given collapsed selection when selectedTextOrNull then returns null`() {
        val state = TextFieldState(initialText = "hello world", initialSelection = TextRange(5))

        assertNull(state.selectedTextOrNull())
    }

    @Test
    fun `given forward selection when selectedTextOrNull then returns selected substring`() {
        val state = TextFieldState(initialText = "hello world", initialSelection = TextRange(0, 5))

        assertEquals("hello", state.selectedTextOrNull())
    }

    @Test
    fun `given reversed selection when selectedTextOrNull then returns selected substring`() {
        val state = TextFieldState(initialText = "hello world", initialSelection = TextRange(5, 0))

        assertEquals("hello", state.selectedTextOrNull())
    }

    @Test
    fun `given collapsed cursor when insertAtCursor then inserts text and advances cursor`() {
        val state = TextFieldState(initialText = "hello world", initialSelection = TextRange(5))

        state.insertAtCursor(" dear")

        assertEquals("hello dear world", state.text.toString())
        assertEquals(TextRange(10), state.selection)
    }

    @Test
    fun `given non empty selection when insertAtCursor then replaces selection and places cursor at end`() {
        val state = TextFieldState(initialText = "hello world", initialSelection = TextRange(6, 11))

        state.insertAtCursor("friend")

        assertEquals("hello friend", state.text.toString())
        assertEquals(TextRange(12), state.selection)
    }

    @Test
    fun `given collapsed cursor when applyFormat bold in BBCode then inserts tags and places cursor inside`() {
        val state = TextFieldState(initialText = "hello ", initialSelection = TextRange(6))

        state.applyFormat(format = TextFormat.Bold, mode = MarkupMode.BBCode)

        assertEquals("hello [b][/b]", state.text.toString())
        assertEquals(TextRange(9), state.selection)
    }

    @Test
    fun `given selected text when applyFormat bold in Markdown then wraps selection and preserves inner selection`() {
        val state = TextFieldState(initialText = "hello world", initialSelection = TextRange(6, 11))

        state.applyFormat(format = TextFormat.Bold, mode = MarkupMode.Markdown)

        assertEquals("hello **world**", state.text.toString())
        assertEquals(TextRange(8, 13), state.selection)
    }

    @Test
    fun `given PlainText mode when applyFormat then leaves text unchanged`() {
        val state = TextFieldState(initialText = "hello world", initialSelection = TextRange(0, 5))

        state.applyFormat(format = TextFormat.Italic, mode = MarkupMode.PlainText)

        assertEquals("hello world", state.text.toString())
        assertEquals(TextRange(0, 5), state.selection)
    }

    @Test
    fun `given HTML mode when applyFormat for all formats then wraps with expected tags`() {
        val cases =
            listOf(
                TextFormat.Bold to "<b>word</b>",
                TextFormat.Italic to "<i>word</i>",
                TextFormat.Underline to "<u>word</u>",
                TextFormat.Strikethrough to "<s>word</s>",
                TextFormat.Code to "<code>word</code>",
            )

        for (case in cases) {
            val state = TextFieldState(initialText = "word", initialSelection = TextRange(0, 4))
            state.applyFormat(format = case.first, mode = MarkupMode.HTML)
            assertEquals(case.second, state.text.toString())
        }
    }

    @Test
    fun `given BBCode mode when applyFormat for all formats then wraps with expected tags`() {
        val cases =
            listOf(
                TextFormat.Bold to "[b]word[/b]",
                TextFormat.Italic to "[i]word[/i]",
                TextFormat.Underline to "[u]word[/u]",
                TextFormat.Strikethrough to "[s]word[/s]",
                TextFormat.Code to "[code]word[/code]",
            )

        for (case in cases) {
            val state = TextFieldState(initialText = "word", initialSelection = TextRange(0, 4))
            state.applyFormat(format = case.first, mode = MarkupMode.BBCode)
            assertEquals(case.second, state.text.toString())
        }
    }

    @Test
    fun `given Markdown mode when applyFormat for all formats then wraps with expected delimiters`() {
        val cases =
            listOf(
                TextFormat.Bold to "**word**",
                TextFormat.Italic to "*word*",
                TextFormat.Underline to "<u>word</u>",
                TextFormat.Strikethrough to "~~word~~",
                TextFormat.Code to "`word`",
            )

        for (case in cases) {
            val state = TextFieldState(initialText = "word", initialSelection = TextRange(0, 4))
            state.applyFormat(format = case.first, mode = MarkupMode.Markdown)
            assertEquals(case.second, state.text.toString())
        }
    }

    @Test
    fun `when insertCustomEmoji then inserts shortcode at cursor`() {
        val state = TextFieldState(initialText = "hi ", initialSelection = TextRange(3))

        state.insertCustomEmoji("raccoon")

        assertEquals("hi :raccoon:", state.text.toString())
        assertEquals(TextRange(12), state.selection)
    }

    @Test
    fun `when insertMention then inserts at-handle with trailing space`() {
        val state = TextFieldState(initialText = "", initialSelection = TextRange(0))

        state.insertMention("alice@example.com")

        assertEquals("@alice@example.com ", state.text.toString())
        assertEquals(TextRange(19), state.selection)
    }

    @Test
    fun `given privateToGroup true when insertMention then uses bang prefix`() {
        val state = TextFieldState(initialText = "", initialSelection = TextRange(0))

        state.insertMention(handle = "kotlin@example.com", privateToGroup = true)

        assertEquals("!kotlin@example.com ", state.text.toString())
        assertEquals(TextRange(20), state.selection)
    }

    @Test
    fun `given BBCode mode when insertList then inserts list tags and places cursor inside item`() {
        val state = TextFieldState(initialText = "intro", initialSelection = TextRange(5))

        state.insertList(MarkupMode.BBCode)

        val expected =
            """
            intro
            [ul]
            [li][/li]
            [/ul]
            """.trimIndent()
        assertEquals(expected, state.text.toString())
        assertEquals(TextRange(15), state.selection)
    }

    @Test
    fun `given Markdown mode and non-empty anchor when insertLink then replaces selection and places cursor at end`() {
        val state = TextFieldState(initialText = "visit site now", initialSelection = TextRange(6, 10))

        state.insertLink(
            link = LinkInfo(anchor = "Raccoon", url = "https://example.com"),
            mode = MarkupMode.Markdown,
        )

        assertEquals("visit [Raccoon](https://example.com) now", state.text.toString())
        assertEquals(TextRange(36), state.selection)
    }

    @Test
    fun `given HTML mode and empty anchor when insertLink then places cursor between opening and closing tags`() {
        val state = TextFieldState(initialText = "", initialSelection = TextRange(0))

        state.insertLink(
            link = LinkInfo(anchor = "", url = "https://example.com"),
            mode = MarkupMode.HTML,
        )

        assertEquals("<a href='https://example.com'></a>", state.text.toString())
        assertEquals(TextRange(30), state.selection)
    }

    @Test
    fun `given attachment with thumbnail when insertInlineImage then uses thumbnail for img tag`() {
        val state = TextFieldState(initialText = "photo:", initialSelection = TextRange(6))
        val attachment =
            AttachmentModel(
                id = "1",
                url = "https://example.com/full.jpg",
                thumbnail = "https://example.com/thumb.jpg",
            )

        state.insertInlineImage(attachment = attachment, description = "a raccoon")

        assertEquals(
            "photo:\n[url=https://example.com/full.jpg][img=https://example.com/thumb.jpg]a raccoon[/img][/url]\n",
            state.text.toString(),
        )
        assertEquals(TextRange(state.text.length), state.selection)
    }

    @Test
    fun `given cursor on mention prefix when completeToken mention then replaces only matching mention`() {
        val state =
            TextFieldState(
                initialText = "hi @ali and @bob",
                initialSelection = TextRange(7),
            )

        state.completeToken(type = ComposerTokenType.Mention, value = "alice@example.com")

        assertEquals("hi @alice@example.com and @bob", state.text.toString())
        assertEquals(TextRange(21), state.selection)
    }

    @Test
    fun `given cursor on hashtag prefix when completeToken hashtag then replaces only matching hashtag`() {
        val state =
            TextFieldState(
                initialText = "hello #kot world #other",
                initialSelection = TextRange(10),
            )

        state.completeToken(type = ComposerTokenType.Hashtag, value = "kotlin")

        assertEquals("hello #kotlin world #other", state.text.toString())
        assertEquals(TextRange(13), state.selection)
    }

    @Test
    fun `given non collapsed selection when completeToken then leaves text unchanged`() {
        val state =
            TextFieldState(
                initialText = "hi @ali",
                initialSelection = TextRange(3, 7),
            )

        state.completeToken(type = ComposerTokenType.Mention, value = "alice@example.com")

        assertEquals("hi @ali", state.text.toString())
        assertEquals(TextRange(3, 7), state.selection)
    }
}
