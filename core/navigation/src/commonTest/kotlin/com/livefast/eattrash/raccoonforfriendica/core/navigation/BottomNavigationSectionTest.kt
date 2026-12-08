package com.livefast.eattrash.raccoonforfriendica.core.navigation

import androidx.compose.runtime.saveable.SaverScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class BottomNavigationSectionTest {

    private val allSections = listOf(
        BottomNavigationSection.Home,
        BottomNavigationSection.Explore,
        BottomNavigationSection.Inbox(),
        BottomNavigationSection.Inbox(unreadItems = 5),
        BottomNavigationSection.Profile,
    )

    @Test
    fun `given all sections when saved and restored with Saver then original values are returned`() {
        val saverScope = SaverScope { true }

        for (section in allSections) {
            with(BottomNavigationSection.Saver) {
                val saved = saverScope.save(section)
                assertNotNull(saved)
                val restored = restore(saved)
                assertEquals(section, restored)
            }
        }
    }

    @Test
    fun `given all sections when serialized with SavedStateConfiguration then original values are returned`() {
        val json = Json {
            serializersModule = BottomNavigationSection.SavedStateConfiguration.serializersModule
        }
        val serializer = PolymorphicSerializer(NavKey::class)

        for (section in allSections) {
            val encoded = json.encodeToString(serializer, section)
            val decoded = json.decodeFromString(serializer, encoded)
            assertEquals(section, decoded)
        }
    }
}
