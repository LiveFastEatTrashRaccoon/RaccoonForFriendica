package com.livefast.eattrash.raccoonforfriendica.core.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExtensionsTest {
    @Test
    fun `given small list when isNearTheEnd then returns true`() {
        val list = listOf(1, 2, 3, 4, 5)

        assertTrue(0.isNearTheEnd(list))
    }

    @Test
    fun `given large list when isNearTheEnd then respects threshold`() {
        val list = (1..20).toList()

        assertFalse(13.isNearTheEnd(list))
        assertTrue(14.isNearTheEnd(list))
        assertTrue(19.isNearTheEnd(list))
    }

    @Test
    fun `given handle when nodeName and detailName then extracts segments`() {
        assertEquals("example.org", "alice@example.org".nodeName)
        assertEquals("alice", "alice@example.org".detailName)
        assertNull("alice".nodeName)
        assertNull("alice".detailName)
    }

    @Test
    fun `given long string when ellipsize then truncates with ellipsis`() {
        assertEquals("abcd…", "abcdef".ellipsize(length = 5))
        assertEquals("abc", "abc".ellipsize(length = 5))
        assertEquals("", (null as String?).ellipsize(length = 5))
    }
}
