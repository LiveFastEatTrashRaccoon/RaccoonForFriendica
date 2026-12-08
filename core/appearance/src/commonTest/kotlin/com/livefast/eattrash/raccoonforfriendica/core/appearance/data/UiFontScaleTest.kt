package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UiFontScaleTest {
    @Test
    fun `given font scales when toScaleFactor then returns expected scale factors`() {
        assertEquals(1.25f, UiFontScale.Largest.toScaleFactor())
        assertEquals(1.2f, UiFontScale.Larger.toScaleFactor())
        assertEquals(1.15f, UiFontScale.Normal.toScaleFactor())
        assertEquals(1.1f, UiFontScale.Smaller.toScaleFactor())
        assertEquals(1f, UiFontScale.Smallest.toScaleFactor())
    }

    @Test
    fun `given font scales when toInt then returns expected int values`() {
        assertEquals(0, UiFontScale.Normal.toInt())
        assertEquals(1, UiFontScale.Largest.toInt())
        assertEquals(2, UiFontScale.Larger.toInt())
        assertEquals(3, UiFontScale.Smaller.toInt())
        assertEquals(4, UiFontScale.Smallest.toInt())
    }

    @Test
    fun `given known int values when toUiFontScale then returns expected font scale`() {
        assertEquals(UiFontScale.Normal, 0.toUiFontScale())
        assertEquals(UiFontScale.Largest, 1.toUiFontScale())
        assertEquals(UiFontScale.Larger, 2.toUiFontScale())
        assertEquals(UiFontScale.Smaller, 3.toUiFontScale())
        assertEquals(UiFontScale.Smallest, 4.toUiFontScale())
    }

    @Test
    fun `given unknown int when toUiFontScale then returns Normal`() {
        assertEquals(UiFontScale.Normal, (-1).toUiFontScale())
        assertEquals(UiFontScale.Normal, 99.toUiFontScale())
    }

    @Test
    fun `given all font scales when round-tripped through int then returns original font scale`() {
        val scales = listOf(
            UiFontScale.Largest,
            UiFontScale.Larger,
            UiFontScale.Normal,
            UiFontScale.Smaller,
            UiFontScale.Smallest,
        )

        scales.forEach { scale ->
            assertEquals(scale, scale.toInt().toUiFontScale())
        }
    }
}
