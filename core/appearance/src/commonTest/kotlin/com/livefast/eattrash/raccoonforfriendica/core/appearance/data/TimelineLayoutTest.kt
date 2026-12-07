package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class TimelineLayoutTest {
    @Test
    fun `given timeline layouts when toInt then returns expected int values`() {
        assertEquals(0, TimelineLayout.Full.toInt())
        assertEquals(1, TimelineLayout.DistractionFree.toInt())
        assertEquals(2, TimelineLayout.Compact.toInt())
        assertEquals(3, TimelineLayout.Card.toInt())
    }

    @Test
    fun `given known int values when toTimelineLayout then returns expected layout`() {
        assertEquals(TimelineLayout.Full, 0.toTimelineLayout())
        assertEquals(TimelineLayout.DistractionFree, 1.toTimelineLayout())
        assertEquals(TimelineLayout.Compact, 2.toTimelineLayout())
        assertEquals(TimelineLayout.Card, 3.toTimelineLayout())
    }

    @Test
    fun `given unknown int when toTimelineLayout then returns Full`() {
        assertEquals(TimelineLayout.Full, (-1).toTimelineLayout())
        assertEquals(TimelineLayout.Full, 42.toTimelineLayout())
    }

    @Test
    fun `given all timeline layouts when round-tripped through int then returns original layout`() {
        TimelineLayout.entries.forEach { layout ->
            assertEquals(layout, layout.toInt().toTimelineLayout())
        }
    }
}
