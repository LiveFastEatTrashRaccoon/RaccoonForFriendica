package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UiBarThemeTest {
    @Test
    fun `given bar themes or null when toInt then returns expected int values`() {
        val nullTheme: UiBarTheme? = null

        assertEquals(0, UiBarTheme.Transparent.toInt())
        assertEquals(1, UiBarTheme.Solid.toInt())
        assertEquals(2, UiBarTheme.Opaque.toInt())
        assertEquals(0, nullTheme.toInt())
    }

    @Test
    fun `given known int values when toUIBarTheme then returns expected bar theme`() {
        assertEquals(UiBarTheme.Transparent, 0.toUIBarTheme())
        assertEquals(UiBarTheme.Solid, 1.toUIBarTheme())
        assertEquals(UiBarTheme.Opaque, 2.toUIBarTheme())
    }

    @Test
    fun `given unknown int when toUIBarTheme then returns Transparent`() {
        assertEquals(UiBarTheme.Transparent, (-1).toUIBarTheme())
        assertEquals(UiBarTheme.Transparent, 99.toUIBarTheme())
    }

    @Test
    fun `given all bar themes when round-tripped through int then returns original bar theme`() {
        val themes = listOf(
            UiBarTheme.Transparent,
            UiBarTheme.Solid,
            UiBarTheme.Opaque,
        )

        themes.forEach { theme ->
            assertEquals(theme, theme.toInt().toUIBarTheme())
        }
    }
}
