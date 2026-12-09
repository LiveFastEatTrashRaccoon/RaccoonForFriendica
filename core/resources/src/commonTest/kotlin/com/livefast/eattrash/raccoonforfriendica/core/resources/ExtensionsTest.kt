package com.livefast.eattrash.raccoonforfriendica.core.resources

import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ExtensionsTest {
    @Test
    fun `given supported locale when toLanguageFlag then returns expected flag`() {
        val expected = mapOf(
            Locales.EN to "🇬🇧",
            Locales.DE to "🇩🇪",
            Locales.ES to "🇪🇸",
            Locales.FI to "🇫🇮",
            Locales.FR to "🇫🇷",
            Locales.IT to "🇮🇹",
            Locales.PL to "🇵🇱",
            Locales.PT to "🇵🇹",
            Locales.PT_BR to "🇧🇷",
            Locales.RO to "🇷🇴",
            Locales.RU to "🇷🇺",
            Locales.TA to "🇮🇳",
            Locales.UK to "🇺🇦",
        )

        expected.forEach { entry ->
            assertEquals(entry.value, entry.key.toLanguageFlag())
        }
    }

    @Test
    fun `given all available languages when toLanguageFlag then returns non-null flag`() {
        Locales.AVAILABLE_LANGUAGES.forEach { locale ->
            assertNotNull(locale.toLanguageFlag())
        }
    }

    @Test
    fun `given unknown or null locale when toLanguageFlag then returns null`() {
        val nullLocale: String? = null

        assertNull(nullLocale.toLanguageFlag())
        assertNull("xx".toLanguageFlag())
    }

    @Test
    fun `given rtl locale when toLanguageDirection then returns Rtl`() {
        assertEquals(LayoutDirection.Rtl, "ar".toLanguageDirection())
    }

    @Test
    fun `given ltr locale when toLanguageDirection then returns Ltr`() {
        assertEquals(LayoutDirection.Ltr, Locales.EN.toLanguageDirection())
        assertEquals(LayoutDirection.Ltr, Locales.IT.toLanguageDirection())
        assertEquals(LayoutDirection.Ltr, "xx".toLanguageDirection())
    }
}
