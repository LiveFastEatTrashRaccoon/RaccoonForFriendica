package com.livefast.eattrash.raccoonforfriendica.core.appearance.repository

import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.CommentBarTheme
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiFontScale
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class DefaultThemeRepositoryTest {
    private val sut = DefaultThemeRepository()

    @Test
    fun `when changeTheme then value is as expected`() {
        val resBefore = sut.theme.value
        assertEquals(UiTheme.Default, resBefore)

        sut.changeTheme(UiTheme.Dark)

        val resAfter = sut.theme.value
        assertEquals(UiTheme.Dark, resAfter)
    }

    @Test
    fun `when changeCommentBarTheme then value is as expected`() {
        val resBefore = sut.commentBarTheme.value
        assertEquals(CommentBarTheme.Rainbow, resBefore)

        sut.changeCommentBarTheme(CommentBarTheme.Blue)

        val resAfter = sut.commentBarTheme.value
        assertEquals(CommentBarTheme.Blue, resAfter)
    }

    @Test
    fun `when changeFontFamily then value is as expected`() {
        val resBefore = sut.fontFamily.value
        assertEquals(UiFontFamily.Default, resBefore)

        sut.changeFontFamily(UiFontFamily.NotoSans)

        val resAfter = sut.fontFamily.value
        assertEquals(UiFontFamily.NotoSans, resAfter)
    }

    @Test
    fun `when changeFontScale then value is as expected`() {
        val resBefore = sut.fontScale.value
        assertEquals(UiFontScale.Normal, resBefore)

        val value = UiFontScale.Larger
        sut.changeFontScale(value)

        val resAfter = sut.fontScale.value
        assertEquals(value, resAfter)
    }

    @Test
    fun `when changeDynamicColors then value is as expected`() {
        val initial = sut.dynamicColors.value
        sut.changeDynamicColors(!initial)

        val res = sut.dynamicColors.value
        assertNotEquals(initial, res)
    }

    @Test
    fun `when changeCustomSeedColor then value is as expected`() {
        val resBefore = sut.customSeedColor.value
        assertNull(resBefore)

        sut.changeCustomSeedColor(Color.Red)

        val resAfter = sut.customSeedColor.value
        assertEquals(Color.Red, resAfter)

        sut.changeCustomSeedColor(null)
        assertNull(sut.customSeedColor.value)
    }

    @Test
    fun `when getCommentBarColors then value is as expected`() {
        val blueColors = sut.getCommentBarColors(CommentBarTheme.Blue)
        assertEquals(
            listOf(
                Color(0xFF012A4A),
                Color(0xFF013A63),
                Color(0xFF014F86),
                Color(0xFF2C7DA0),
                Color(0xFF61A5C2),
                Color(0xFFA9D6E5),
            ),
            blueColors,
        )

        val greenColors = sut.getCommentBarColors(CommentBarTheme.Green)
        assertEquals(
            listOf(
                Color(0xFF1B4332),
                Color(0xFF2D6A4F),
                Color(0xFF40916C),
                Color(0xFF52B788),
                Color(0xFF74C69D),
                Color(0xFF95D5B2),
            ),
            greenColors,
        )

        val redColors = sut.getCommentBarColors(CommentBarTheme.Red)
        assertEquals(
            listOf(
                Color(0xFF6A040F),
                Color(0xFF9D0208),
                Color(0xFFD00000),
                Color(0xFFDC2F02),
                Color(0xFFE85D04),
                Color(0xFFF48C06),
            ),
            redColors,
        )

        val rainbowColors = sut.getCommentBarColors(CommentBarTheme.Rainbow)
        assertEquals(
            listOf(
                Color(0xFF9400D3),
                Color(0xFF0000FF),
                Color(0xFF00FF00),
                Color(0xFFFFFF00),
                Color(0xFFFF7F00),
                Color(0xFFFF0000),
            ),
            rainbowColors,
        )
    }

    @Test
    fun `when getCommentBarColor then value is as expected`() {
        val themes = listOf(
            CommentBarTheme.Rainbow,
            CommentBarTheme.Blue,
            CommentBarTheme.Green,
            CommentBarTheme.Red,
        )

        themes.forEach { theme ->
            sut.changeCommentBarTheme(theme)
            val colors = sut.getCommentBarColors(theme)

            assertEquals(colors[0], sut.getCommentBarColor(0))
            assertEquals(colors[1], sut.getCommentBarColor(1))
            assertEquals(colors[5], sut.getCommentBarColor(5))
            assertEquals(colors[0], sut.getCommentBarColor(6))
            assertEquals(colors[2], sut.getCommentBarColor(8))
        }
    }
}
