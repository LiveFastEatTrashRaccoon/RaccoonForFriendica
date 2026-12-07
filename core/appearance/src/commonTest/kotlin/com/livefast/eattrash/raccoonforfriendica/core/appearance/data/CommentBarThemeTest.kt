package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class CommentBarThemeTest {
    @Test
    fun `given known int values when toCommentBarTheme then returns expected theme`() {
        assertEquals(CommentBarTheme.Rainbow, 0.toCommentBarTheme())
        assertEquals(CommentBarTheme.Blue, 1.toCommentBarTheme())
        assertEquals(CommentBarTheme.Green, 2.toCommentBarTheme())
        assertEquals(CommentBarTheme.Red, 3.toCommentBarTheme())
    }

    @Test
    fun `given null or unknown int when toCommentBarTheme then returns Rainbow`() {
        val nullValue: Int? = null

        assertEquals(CommentBarTheme.Rainbow, nullValue.toCommentBarTheme())
        assertEquals(CommentBarTheme.Rainbow, (-1).toCommentBarTheme())
        assertEquals(CommentBarTheme.Rainbow, 99.toCommentBarTheme())
    }

    @Test
    fun `given comment bar themes when toInt then returns expected int values`() {
        assertEquals(0, CommentBarTheme.Rainbow.toInt())
        assertEquals(1, CommentBarTheme.Blue.toInt())
        assertEquals(2, CommentBarTheme.Green.toInt())
        assertEquals(3, CommentBarTheme.Red.toInt())
    }

    @Test
    fun `given comment bar themes when round-tripped through int then returns original theme`() {
        val themes = listOf(
            CommentBarTheme.Rainbow,
            CommentBarTheme.Blue,
            CommentBarTheme.Green,
            CommentBarTheme.Red,
        )

        themes.forEach { theme ->
            assertEquals(theme, theme.toInt().toCommentBarTheme())
        }
    }

    @Test
    fun `given comment bar theme or null when toEmoji then returns expected emoji`() {
        val nullTheme: CommentBarTheme? = null

        assertEquals("\uD83E\uDD90", CommentBarTheme.Red.toEmoji())
        assertEquals("\uD83E\uDD8E", CommentBarTheme.Green.toEmoji())
        assertEquals("\uD83D\uDC33", CommentBarTheme.Blue.toEmoji())
        assertEquals("\uD83D\uDC0D", CommentBarTheme.Rainbow.toEmoji())
        assertEquals("\uD83D\uDC0D", nullTheme.toEmoji())
    }
}
