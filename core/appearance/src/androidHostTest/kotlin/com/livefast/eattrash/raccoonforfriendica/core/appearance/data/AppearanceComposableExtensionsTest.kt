package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.bar_theme_opaque
import com.livefast.eattrash.raccoonforfriendica.core.resources.bar_theme_solid
import com.livefast.eattrash.raccoonforfriendica.core.resources.bar_theme_transparent
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_blue
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_green
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_rainbow
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_red
import com.livefast.eattrash.raccoonforfriendica.core.resources.computer
import com.livefast.eattrash.raccoonforfriendica.core.resources.dark_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.dark_mode_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_larger
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_largest
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_normal
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_smaller
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_smallest
import com.livefast.eattrash.raccoonforfriendica.core.resources.light_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_theme_black
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_theme_dark
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_theme_light
import com.livefast.eattrash.raccoonforfriendica.core.resources.system_default
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_blue
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_gray
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_green
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_light_blue
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_orange
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_pink
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_purple
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_red
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_white
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_yellow
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_card
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_compact
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_distraction_free
import com.livefast.eattrash.raccoonforfriendica.core.resources.timeline_layout_full
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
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
            expected[CommentBarTheme.Red] = stringResource(CoreRes.string.comment_bar_theme_red)
            expected[CommentBarTheme.Green] = stringResource(CoreRes.string.comment_bar_theme_green)
            expected[CommentBarTheme.Blue] = stringResource(CoreRes.string.comment_bar_theme_blue)
            expected[CommentBarTheme.Rainbow] = stringResource(CoreRes.string.comment_bar_theme_rainbow)
            expected[null] = stringResource(CoreRes.string.comment_bar_theme_rainbow)

            actual[CommentBarTheme.Red] = CommentBarTheme.Red.toReadableName()
            actual[CommentBarTheme.Green] = CommentBarTheme.Green.toReadableName()
            actual[CommentBarTheme.Blue] = CommentBarTheme.Blue.toReadableName()
            actual[CommentBarTheme.Rainbow] = CommentBarTheme.Rainbow.toReadableName()
            actual[null] = (null as CommentBarTheme?).toReadableName()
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
            expected[ThemeColor.Blue] = stringResource(CoreRes.string.theme_color_blue)
            expected[ThemeColor.LightBlue] = stringResource(CoreRes.string.theme_color_light_blue)
            expected[ThemeColor.Purple] = stringResource(CoreRes.string.theme_color_purple)
            expected[ThemeColor.Green] = stringResource(CoreRes.string.theme_color_green)
            expected[ThemeColor.Red] = stringResource(CoreRes.string.theme_color_red)
            expected[ThemeColor.Orange] = stringResource(CoreRes.string.theme_color_orange)
            expected[ThemeColor.Yellow] = stringResource(CoreRes.string.theme_color_yellow)
            expected[ThemeColor.Gray] = stringResource(CoreRes.string.theme_color_gray)
            expected[ThemeColor.Pink] = stringResource(CoreRes.string.theme_color_pink)
            expected[ThemeColor.White] = stringResource(CoreRes.string.theme_color_white)

            expected.keys.forEach { color ->
                actual[color] = color.toReadableName()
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
            expected[TimelineLayout.Full] = stringResource(CoreRes.string.timeline_layout_full)
            expected[TimelineLayout.DistractionFree] = stringResource(CoreRes.string.timeline_layout_distraction_free)
            expected[TimelineLayout.Compact] = stringResource(CoreRes.string.timeline_layout_compact)
            expected[TimelineLayout.Card] = stringResource(CoreRes.string.timeline_layout_card)

            TimelineLayout.entries.forEach { layout ->
                actual[layout] = layout.toReadableName()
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
            expected[UiBarTheme.Transparent] = stringResource(CoreRes.string.bar_theme_transparent)
            expected[UiBarTheme.Opaque] = stringResource(CoreRes.string.bar_theme_opaque)
            expected[UiBarTheme.Solid] = stringResource(CoreRes.string.bar_theme_solid)
            expected[null] = stringResource(CoreRes.string.bar_theme_solid)

            actual[UiBarTheme.Transparent] = UiBarTheme.Transparent.toReadableName()
            actual[UiBarTheme.Opaque] = UiBarTheme.Opaque.toReadableName()
            actual[UiBarTheme.Solid] = UiBarTheme.Solid.toReadableName()
            actual[null] = (null as UiBarTheme?).toReadableName()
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
            expectedDefault = stringResource(CoreRes.string.system_default)
            actual[UiFontFamily.AtkinsonHyperlegible] = UiFontFamily.AtkinsonHyperlegible.toReadableName()
            actual[UiFontFamily.Exo2] = UiFontFamily.Exo2.toReadableName()
            actual[UiFontFamily.NotoSans] = UiFontFamily.NotoSans.toReadableName()
            actual[UiFontFamily.Default] = UiFontFamily.Default.toReadableName()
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
            expected[UiFontScale.Largest] = stringResource(CoreRes.string.font_scale_largest)
            expected[UiFontScale.Larger] = stringResource(CoreRes.string.font_scale_larger)
            expected[UiFontScale.Normal] = stringResource(CoreRes.string.font_scale_normal)
            expected[UiFontScale.Smaller] = stringResource(CoreRes.string.font_scale_smaller)
            expected[UiFontScale.Smallest] = stringResource(CoreRes.string.font_scale_smallest)

            expected.keys.forEach { scale ->
                actual[scale] = scale.toReadableName()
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
            expected[UiTheme.Black] = stringResource(CoreRes.string.settings_theme_black)
            expected[UiTheme.Dark] = stringResource(CoreRes.string.settings_theme_dark)
            expected[UiTheme.Light] = stringResource(CoreRes.string.settings_theme_light)
            expected[UiTheme.Default] = stringResource(CoreRes.string.system_default)
            expected[null] = stringResource(CoreRes.string.system_default)

            actual[UiTheme.Black] = UiTheme.Black.toReadableName()
            actual[UiTheme.Dark] = UiTheme.Dark.toReadableName()
            actual[UiTheme.Light] = UiTheme.Light.toReadableName()
            actual[UiTheme.Default] = UiTheme.Default.toReadableName()
            actual[null] = (null as UiTheme?).toReadableName()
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
            expected[UiTheme.Black] = vectorResource(CoreRes.drawable.dark_mode_fill)
            expected[UiTheme.Dark] = vectorResource(CoreRes.drawable.dark_mode)
            expected[UiTheme.Light] = vectorResource(CoreRes.drawable.light_mode)
            expected[UiTheme.Default] = vectorResource(CoreRes.drawable.computer)

            expected.keys.forEach { theme ->
                actual[theme] = theme.toIcon()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
    }
}
