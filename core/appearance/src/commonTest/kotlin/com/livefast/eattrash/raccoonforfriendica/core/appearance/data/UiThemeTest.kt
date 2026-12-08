package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UiThemeTest {
    @Test
    fun `given known int values when toUiTheme then returns expected theme`() {
        assertEquals(UiTheme.Default, 0.toUiTheme())
        assertEquals(UiTheme.Light, 1.toUiTheme())
        assertEquals(UiTheme.Dark, 2.toUiTheme())
        assertEquals(UiTheme.Black, 3.toUiTheme())
    }

    @Test
    fun `given unknown int when toUiTheme then returns Default`() {
        assertEquals(UiTheme.Default, (-1).toUiTheme())
        assertEquals(UiTheme.Default, 99.toUiTheme())
    }

    @Test
    fun `given themes when toInt then returns expected int values`() {
        assertEquals(0, UiTheme.Default.toInt())
        assertEquals(1, UiTheme.Light.toInt())
        assertEquals(2, UiTheme.Dark.toInt())
        assertEquals(3, UiTheme.Black.toInt())
    }

    @Test
    fun `given all themes when round-tripped through int then returns original theme`() {
        val themes = listOf(
            UiTheme.Default,
            UiTheme.Light,
            UiTheme.Dark,
            UiTheme.Black,
        )

        themes.forEach { theme ->
            assertEquals(theme, theme.toInt().toUiTheme())
        }
    }
}
