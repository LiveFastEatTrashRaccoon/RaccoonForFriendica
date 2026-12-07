package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeColorTest {
    @Test
    fun `given theme colors when toColor then returns expected colors`() {
        val expected = mapOf(
            ThemeColor.Blue to Color(0xff034078),
            ThemeColor.LightBlue to Color(0xff3bceac),
            ThemeColor.Purple to Color(0xff540d6e),
            ThemeColor.Green to Color(0xff0ead69),
            ThemeColor.Red to Color(0xffd00000),
            ThemeColor.Orange to Color(0xfff85e00),
            ThemeColor.Yellow to Color(0xffffba08),
            ThemeColor.Pink to Color(0xffee4266),
            ThemeColor.Gray to Color(0xffadb6c4),
            ThemeColor.White to Color(0xFFD7D7D7),
        )

        expected.forEach { entry ->
            assertEquals(entry.value, entry.key.toColor())
        }
    }

    @Test
    fun `given theme colors when toEmoji then returns expected emojis`() {
        val expected = mapOf(
            ThemeColor.Blue to "\uD83D\uDC33",
            ThemeColor.LightBlue to "\uD83D\uDC2C",
            ThemeColor.Purple to "\uD83D\uDC19",
            ThemeColor.Green to "\uD83D\uDC38",
            ThemeColor.Red to "\uD83E\uDD80",
            ThemeColor.Orange to "\uD83E\uDD8A",
            ThemeColor.Yellow to "\uD83E\uDD94",
            ThemeColor.Gray to "\uD83E\uDD9D",
            ThemeColor.Pink to "\uD83E\uDD84",
            ThemeColor.White to "\uD83D\uDC3B\u200D❄\uFE0F",
        )

        expected.forEach { entry ->
            assertEquals(entry.value, entry.key.toEmoji())
        }
    }
}
