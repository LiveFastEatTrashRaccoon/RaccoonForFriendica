package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UiFontFamilyTest {
    @Test
    fun `given known int values when toUiFontFamily then returns expected font family`() {
        assertEquals(UiFontFamily.Default, 0.toUiFontFamily())
        assertEquals(UiFontFamily.Exo2, 1.toUiFontFamily())
        assertEquals(UiFontFamily.NotoSans, 2.toUiFontFamily())
        assertEquals(UiFontFamily.AtkinsonHyperlegible, 3.toUiFontFamily())
    }

    @Test
    fun `given unknown int when toUiFontFamily then returns Default`() {
        assertEquals(UiFontFamily.Default, (-1).toUiFontFamily())
        assertEquals(UiFontFamily.Default, 99.toUiFontFamily())
    }

    @Test
    fun `given font families when toInt then returns expected int values`() {
        assertEquals(0, UiFontFamily.Default.toInt())
        assertEquals(1, UiFontFamily.Exo2.toInt())
        assertEquals(2, UiFontFamily.NotoSans.toInt())
        assertEquals(3, UiFontFamily.AtkinsonHyperlegible.toInt())
    }

    @Test
    fun `given all font families when round-tripped through int then returns original font family`() {
        val families = listOf(
            UiFontFamily.Default,
            UiFontFamily.Exo2,
            UiFontFamily.NotoSans,
            UiFontFamily.AtkinsonHyperlegible,
        )

        families.forEach { family ->
            assertEquals(family, family.toInt().toUiFontFamily())
        }
    }
}
