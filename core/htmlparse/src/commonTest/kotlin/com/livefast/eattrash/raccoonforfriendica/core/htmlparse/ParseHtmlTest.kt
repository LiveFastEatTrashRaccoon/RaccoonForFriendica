package com.livefast.eattrash.raccoonforfriendica.core.htmlparse

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ParseHtmlTest {

    @Test
    fun `given two paragraphs when parseHtml then separated by single blank line`() {
        val html = "<p>First</p><p>Second</p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("First\n\nSecond", result.text)
    }

    @Test
    fun `given paragraphs separated by literal newline when parseHtml then separated by single blank line`() {
        val html = "<p>First</p>\n<p>Second</p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("First\n\nSecond", result.text)
    }

    @Test
    fun `given br paragraph between paragraphs when parseHtml then separated by single blank line`() {
        val html = "<p>First</p><p><br/></p><p>Second</p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("First\n\nSecond", result.text)
    }

    @Test
    fun `given paragraph ending with br followed by paragraph when parseHtml then separated by single blank line`() {
        val html = "<p>First<br/></p><p>Second</p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("First\n\nSecond", result.text)
    }

    @Test
    fun `given empty paragraph between paragraphs when parseHtml then separated by single blank line`() {
        val html = "<p>First</p><p></p><p>Second</p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("First\n\nSecond", result.text)
    }

    @Test
    fun `given unordered list followed by paragraph when parseHtml then separated by single blank line`() {
        val html = "<p>Intro</p><ul><li>One</li><li>Two</li></ul><p>Outro</p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals(
            """
            Intro
             • One
             • Two

            Outro
            """.trimIndent(),
            result.text,
        )
    }

    @Test
    fun `given paragraph followed by newline and unordered list when parseHtml then no extra blank line`() {
        val html = "<p>Intro</p>\n<ul><li>One</li></ul>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("Intro\n • One\n", result.text)
    }

    @Test
    fun `given ordered list at start followed by paragraph when parseHtml then single blank line`() {
        val html = "<ol><li>First</li><li>Second</li></ol><p>Outro</p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals(
            """
             1. First
             2. Second

            Outro
            """.trimIndent(),
            result.text,
        )
    }

    @Test
    fun `given quote-inline paragraph and hideInlineQuotes false when parseHtml then inline quote is kept`() {
        val html = """<p>Hello</p><p class="quote-inline">RE: https://example.com</p>"""

        val result =
            html.parseHtml(
                linkColor = Color.Blue,
                quoteColor = Color.Gray,
                hideInlineQuotes = false,
            )

        assertEquals("Hello\n\nRE: https://example.com", result.text)
    }

    @Test
    fun `given quote-inline paragraph and hideInlineQuotes true when parseHtml then inline quote is hidden`() {
        val html = """<p>Hello</p><p class="quote-inline">RE: https://example.com</p>"""

        val result =
            html.parseHtml(
                linkColor = Color.Blue,
                quoteColor = Color.Gray,
                hideInlineQuotes = true,
            )

        assertEquals("Hello", result.text)
    }

    @Test
    fun `given link tag when parseHtml then applies link annotation and underline style`() {
        val html = """<p>Visit <a href="https://example.com">Example</a></p>"""

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("Visit Example", result.text)
        val linkAnnotations = result.getStringAnnotations(tag = "link", start = 0, end = result.length)
        assertEquals(1, linkAnnotations.size)
        assertEquals("https://example.com", linkAnnotations.first().item)
        assertTrue(
            result.spanStyles.any {
                it.item.color == Color.Blue && it.item.textDecoration == TextDecoration.Underline
            },
        )
    }

    @Test
    fun `given inline formatting tags when parseHtml then applies expected span styles`() {
        val html = "<p><b>bold</b><i>italic</i><u>under</u><s>strike</s><code>code</code></p>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("bolditalicunderstrikecode", result.text)
        assertTrue(result.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
        assertTrue(result.spanStyles.any { it.item.fontStyle == FontStyle.Italic })
        assertTrue(result.spanStyles.any { it.item.textDecoration == TextDecoration.Underline })
        assertTrue(result.spanStyles.any { it.item.textDecoration == TextDecoration.LineThrough })
        assertTrue(result.spanStyles.any { it.item.fontFamily == FontFamily.Monospace })
    }

    @Test
    fun `given blockquote tag when parseHtml then applies indent and quote style`() {
        val html = "<blockquote>Quoted text</blockquote>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("Quoted text", result.text)
        assertTrue(
            result.paragraphStyles.any {
                it.item.textIndent == TextIndent(firstLine = 8.sp, restLine = 8.sp)
            },
        )
        assertTrue(
            result.spanStyles.any {
                it.item.color == Color.Gray && it.item.fontStyle == FontStyle.Italic
            },
        )
    }

    @Test
    fun `given heading after paragraph when parseHtml then bolds heading and separates by single blank line`() {
        val html = "<p>Intro</p><h2>Title</h2>"

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals("Intro\n\nTitle", result.text)
        assertTrue(result.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
    }

    @Test
    fun `given img tag with and without alt when parseHtml then preserves img markup`() {
        val html = """<img src="https://example.com/a.png" alt="desc" /><img src="https://example.com/b.png" />"""

        val result = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray)

        assertEquals(
            """<img src="https://example.com/a.png" alt="desc" /><img src="https://example.com/b.png" />""",
            result.text,
        )
    }

    @Test
    fun `given escaped html tags when parseHtml then parses tags only when requiresHtmlDecode is true`() {
        val html = "&lt;b&gt;bold&lt;/b&gt;"

        val decoded = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray, requiresHtmlDecode = true)
        val raw = html.parseHtml(linkColor = Color.Blue, quoteColor = Color.Gray, requiresHtmlDecode = false)

        assertEquals("bold", decoded.text)
        assertTrue(decoded.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
        assertEquals("<b>bold</b>", raw.text)
        assertTrue(raw.spanStyles.isEmpty())
    }
}
