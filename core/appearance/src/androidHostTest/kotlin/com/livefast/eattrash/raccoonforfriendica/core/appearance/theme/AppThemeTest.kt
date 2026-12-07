package com.livefast.eattrash.raccoonforfriendica.core.appearance.theme

import androidx.activity.ComponentActivity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiBarTheme
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiTheme
import com.livefast.eattrash.raccoonforfriendica.core.appearance.repository.DefaultThemeRepository
import com.livefast.eattrash.raccoonforfriendica.core.resources.DefaultCoreResources
import com.livefast.eattrash.raccoonforfriendica.core.resources.LocalResources
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppThemeTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `given theme repository state when AppTheme composed then applies color scheme typography and bar theme`() {
        val repository = DefaultThemeRepository().apply {
            changeTheme(UiTheme.Dark)
            changeCustomSeedColor(Color.Red)
            changeFontFamily(UiFontFamily.NotoSans)
        }
        val colorSchemeProvider = mock<ColorSchemeProvider> {
            every {
                getColorScheme(
                    theme = UiTheme.Dark,
                    dynamic = true,
                    customSeed = Color.Red,
                    isSystemInDarkTheme = any(),
                )
            } returns DarkColors
        }
        val barColorProvider = DefaultBarColorProvider()
        var actualColorScheme: ColorScheme? = null
        var actualTypography: Typography? = null
        var expectedFontFamily: FontFamily? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalResources provides DefaultCoreResources()) {
                expectedFontFamily = LocalResources.current.notoSans
                AppTheme(
                    repository = repository,
                    barColorProvider = barColorProvider,
                    colorSchemeProvider = colorSchemeProvider,
                    useDynamicColors = true,
                    barTheme = UiBarTheme.Solid,
                ) {
                    actualColorScheme = MaterialTheme.colorScheme
                    actualTypography = MaterialTheme.typography
                }
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(DarkColors, actualColorScheme)
        assertEquals(expectedFontFamily, assertNotNull(actualTypography).bodyLarge.fontFamily)
        verify {
            colorSchemeProvider.getColorScheme(
                theme = UiTheme.Dark,
                dynamic = true,
                customSeed = Color.Red,
                isSystemInDarkTheme = any(),
            )
        }
        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(insetsController.isAppearanceLightStatusBars)
        assertFalse(insetsController.isAppearanceLightNavigationBars)
    }

    @Test
    fun `given repository updates when AppTheme recomposes then updates MaterialTheme and bar colors`() {
        val repository = DefaultThemeRepository().apply {
            changeTheme(UiTheme.Light)
            changeFontFamily(UiFontFamily.Default)
        }
        val colorSchemeProvider = mock<ColorSchemeProvider> {
            every {
                getColorScheme(
                    theme = UiTheme.Light,
                    dynamic = false,
                    customSeed = null,
                    isSystemInDarkTheme = any(),
                )
            } returns LightColors
            every {
                getColorScheme(
                    theme = UiTheme.Black,
                    dynamic = false,
                    customSeed = null,
                    isSystemInDarkTheme = any(),
                )
            } returns BlackColors
        }
        val barColorProvider = DefaultBarColorProvider()
        var actualColorScheme: ColorScheme? = null
        var actualTypography: Typography? = null
        var expectedExo2: FontFamily? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalResources provides DefaultCoreResources()) {
                expectedExo2 = LocalResources.current.exo2
                AppTheme(
                    repository = repository,
                    barColorProvider = barColorProvider,
                    colorSchemeProvider = colorSchemeProvider,
                    useDynamicColors = false,
                    barTheme = UiBarTheme.Transparent,
                ) {
                    actualColorScheme = MaterialTheme.colorScheme
                    actualTypography = MaterialTheme.typography
                }
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(LightColors, actualColorScheme)
        assertEquals(FontFamily.Default, assertNotNull(actualTypography).bodyLarge.fontFamily)
        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertTrue(insetsController.isAppearanceLightStatusBars)

        composeTestRule.runOnIdle {
            repository.changeTheme(UiTheme.Black)
            repository.changeFontFamily(UiFontFamily.Exo2)
        }
        composeTestRule.waitForIdle()

        assertEquals(BlackColors, actualColorScheme)
        assertEquals(expectedExo2, assertNotNull(actualTypography).bodyLarge.fontFamily)
        assertFalse(insetsController.isAppearanceLightStatusBars)
    }
}
