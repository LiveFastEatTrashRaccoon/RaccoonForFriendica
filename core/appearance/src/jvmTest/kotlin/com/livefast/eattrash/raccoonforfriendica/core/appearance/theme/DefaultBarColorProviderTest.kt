package com.livefast.eattrash.raccoonforfriendica.core.appearance.theme

import kotlin.test.Test
import kotlin.test.assertFalse

class DefaultBarColorProviderTest {
    private val sut = DefaultBarColorProvider()

    @Test
    fun `when isBarThemeSupported then returns false on JVM`() {
        assertFalse(sut.isBarThemeSupported)
    }
}
