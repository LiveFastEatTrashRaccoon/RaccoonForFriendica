package com.livefast.eattrash.raccoonforfriendica.core.appearance.theme

import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DefaultColorSchemeProviderTest {
    private val sut = DefaultColorSchemeProvider()

    @Test
    fun `when supportsDynamicColors then returns false on JVM`() {
        assertFalse(sut.supportsDynamicColors)
    }

    @Test
    fun `given static themes when getColorScheme then returns expected static color scheme`() {
        assertEquals(
            LightColors,
            sut.getColorScheme(
                theme = UiTheme.Light,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = true,
            ),
        )
        assertEquals(
            DarkColors,
            sut.getColorScheme(
                theme = UiTheme.Dark,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertEquals(
            BlackColors,
            sut.getColorScheme(
                theme = UiTheme.Black,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertEquals(
            LightColors,
            sut.getColorScheme(
                theme = UiTheme.Default,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertEquals(
            DarkColors,
            sut.getColorScheme(
                theme = UiTheme.Default,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = true,
            ),
        )
    }

    @Test
    fun `given dynamic true or custom seed when getColorScheme then delegates to static or custom scheme`() {
        val seed = Color(0xFF034078)

        assertEquals(
            DarkColors,
            sut.getColorScheme(
                theme = UiTheme.Dark,
                dynamic = true,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertColorSchemeEquals(
            getStaticOrCustomColorScheme(
                theme = UiTheme.Black,
                customSeed = seed,
                isSystemInDarkTheme = false,
            ),
            sut.getColorScheme(
                theme = UiTheme.Black,
                dynamic = true,
                customSeed = seed,
                isSystemInDarkTheme = false,
            ),
        )
    }
}
