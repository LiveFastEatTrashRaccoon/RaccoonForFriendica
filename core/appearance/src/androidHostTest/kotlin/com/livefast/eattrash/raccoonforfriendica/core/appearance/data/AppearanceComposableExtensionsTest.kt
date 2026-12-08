package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.livefast.eattrash.raccoonforfriendica.core.l10n.DefaultStrings
import com.livefast.eattrash.raccoonforfriendica.core.l10n.LocalStrings
import com.livefast.eattrash.raccoonforfriendica.core.resources.DefaultCoreResources
import com.livefast.eattrash.raccoonforfriendica.core.resources.LocalResources
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppearanceComposableExtensionsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `given comment bar themes when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<CommentBarTheme?, String>()
        val expected = mutableMapOf<CommentBarTheme?, String>()

        composeTestRule.setContent {
            CompositionLocalProvider(LocalStrings provides DefaultStrings()) {
                val strings = LocalStrings.current
                expected[CommentBarTheme.Red] = strings.commentBarThemeRed
                expected[CommentBarTheme.Green] = strings.commentBarThemeGreen
                expected[CommentBarTheme.Blue] = strings.commentBarThemeBlue
                expected[CommentBarTheme.Rainbow] = strings.commentBarThemeRainbow
                expected[null] = strings.commentBarThemeRainbow

                actual[CommentBarTheme.Red] = CommentBarTheme.Red.toReadableName()
                actual[CommentBarTheme.Green] = CommentBarTheme.Green.toReadableName()
                actual[CommentBarTheme.Blue] = CommentBarTheme.Blue.toReadableName()
                actual[CommentBarTheme.Rainbow] = CommentBarTheme.Rainbow.toReadableName()
                actual[null] = (null as CommentBarTheme?).toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given theme colors when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<ThemeColor, String>()
        val expected = mutableMapOf<ThemeColor, String>()

        composeTestRule.setContent {
            CompositionLocalProvider(LocalStrings provides DefaultStrings()) {
                val strings = LocalStrings.current
                expected[ThemeColor.Blue] = strings.themeColorBlue
                expected[ThemeColor.LightBlue] = strings.themeColorLightBlue
                expected[ThemeColor.Purple] = strings.themeColorPurple
                expected[ThemeColor.Green] = strings.themeColorGreen
                expected[ThemeColor.Red] = strings.themeColorRed
                expected[ThemeColor.Orange] = strings.themeColorOrange
                expected[ThemeColor.Yellow] = strings.themeColorYellow
                expected[ThemeColor.Gray] = strings.themeColorGray
                expected[ThemeColor.Pink] = strings.themeColorPink
                expected[ThemeColor.White] = strings.themeColorWhite

                expected.keys.forEach { color ->
                    actual[color] = color.toReadableName()
                }
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given timeline layouts when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<TimelineLayout, String>()
        val expected = mutableMapOf<TimelineLayout, String>()

        composeTestRule.setContent {
            CompositionLocalProvider(LocalStrings provides DefaultStrings()) {
                val strings = LocalStrings.current
                expected[TimelineLayout.Full] = strings.timelineLayoutFull
                expected[TimelineLayout.DistractionFree] = strings.timelineLayoutDistractionFree
                expected[TimelineLayout.Compact] = strings.timelineLayoutCompact
                expected[TimelineLayout.Card] = strings.timelineLayoutCard

                TimelineLayout.entries.forEach { layout ->
                    actual[layout] = layout.toReadableName()
                }
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given bar themes when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<UiBarTheme?, String>()
        val expected = mutableMapOf<UiBarTheme?, String>()

        composeTestRule.setContent {
            CompositionLocalProvider(LocalStrings provides DefaultStrings()) {
                val strings = LocalStrings.current
                expected[UiBarTheme.Transparent] = strings.barThemeTransparent
                expected[UiBarTheme.Opaque] = strings.barThemeOpaque
                expected[UiBarTheme.Solid] = strings.barThemeSolid
                expected[null] = strings.barThemeSolid

                actual[UiBarTheme.Transparent] = UiBarTheme.Transparent.toReadableName()
                actual[UiBarTheme.Opaque] = UiBarTheme.Opaque.toReadableName()
                actual[UiBarTheme.Solid] = UiBarTheme.Solid.toReadableName()
                actual[null] = (null as UiBarTheme?).toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given font families when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<UiFontFamily, String>()
        var expectedDefault = ""

        composeTestRule.setContent {
            CompositionLocalProvider(LocalStrings provides DefaultStrings()) {
                expectedDefault = LocalStrings.current.systemDefault
                actual[UiFontFamily.AtkinsonHyperlegible] = UiFontFamily.AtkinsonHyperlegible.toReadableName()
                actual[UiFontFamily.Exo2] = UiFontFamily.Exo2.toReadableName()
                actual[UiFontFamily.NotoSans] = UiFontFamily.NotoSans.toReadableName()
                actual[UiFontFamily.Default] = UiFontFamily.Default.toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals("Atkinson Hyperlegible", actual[UiFontFamily.AtkinsonHyperlegible])
        assertEquals("Exo2", actual[UiFontFamily.Exo2])
        assertEquals("Noto Sans", actual[UiFontFamily.NotoSans])
        assertEquals(expectedDefault, actual[UiFontFamily.Default])
        assertTrue(expectedDefault.isNotBlank())
    }

    @Test
    fun `given font scales when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<UiFontScale, String>()
        val expected = mutableMapOf<UiFontScale, String>()

        composeTestRule.setContent {
            CompositionLocalProvider(LocalStrings provides DefaultStrings()) {
                val strings = LocalStrings.current
                expected[UiFontScale.Largest] = strings.fontScaleLargest
                expected[UiFontScale.Larger] = strings.fontScaleLarger
                expected[UiFontScale.Normal] = strings.fontScaleNormal
                expected[UiFontScale.Smaller] = strings.fontScaleSmaller
                expected[UiFontScale.Smallest] = strings.fontScaleSmallest

                expected.keys.forEach { scale ->
                    actual[scale] = scale.toReadableName()
                }
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given themes when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<UiTheme?, String>()
        val expected = mutableMapOf<UiTheme?, String>()

        composeTestRule.setContent {
            CompositionLocalProvider(LocalStrings provides DefaultStrings()) {
                val strings = LocalStrings.current
                expected[UiTheme.Black] = strings.settingsThemeBlack
                expected[UiTheme.Dark] = strings.settingsThemeDark
                expected[UiTheme.Light] = strings.settingsThemeLight
                expected[UiTheme.Default] = strings.systemDefault
                expected[null] = strings.systemDefault

                actual[UiTheme.Black] = UiTheme.Black.toReadableName()
                actual[UiTheme.Dark] = UiTheme.Dark.toReadableName()
                actual[UiTheme.Light] = UiTheme.Light.toReadableName()
                actual[UiTheme.Default] = UiTheme.Default.toReadableName()
                actual[null] = (null as UiTheme?).toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given themes when toIcon then returns expected icons`() {
        val actual = mutableMapOf<UiTheme, ImageVector>()
        val expected = mutableMapOf<UiTheme, ImageVector>()

        composeTestRule.setContent {
            CompositionLocalProvider(LocalResources provides DefaultCoreResources()) {
                val resources = LocalResources.current
                expected[UiTheme.Black] = resources.darkModeFill
                expected[UiTheme.Dark] = resources.darkMode
                expected[UiTheme.Light] = resources.lightMode
                expected[UiTheme.Default] = resources.computer

                expected.keys.forEach { theme ->
                    actual[theme] = theme.toIcon()
                }
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
    }
}
