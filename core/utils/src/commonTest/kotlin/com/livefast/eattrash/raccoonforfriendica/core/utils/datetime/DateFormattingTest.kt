package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

import kotlin.test.Test
import kotlin.test.assertEquals

class DateFormattingTest {
    private val labels = PrettyDateLabels(
        year = "y",
        month = "mo",
        day = "d",
        hour = "h",
        minute = "m",
        second = "s",
    )

    @Test
    fun `given years with finePrecision when formatPrettyDate then includes months and days`() {
        val elapsed = ElapsedTimeComponents(years = 2, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals("2y 3mo 4d", res)
    }

    @Test
    fun `given years without finePrecision when formatPrettyDate then includes only years`() {
        val elapsed = ElapsedTimeComponents(years = 2, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = false)

        assertEquals("2y", res)
    }

    @Test
    fun `given months with finePrecision when formatPrettyDate then includes days`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals("3mo 4d", res)
    }

    @Test
    fun `given months without finePrecision when formatPrettyDate then includes only months`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = false)

        assertEquals("3mo", res)
    }

    @Test
    fun `given days with finePrecision and hours when formatPrettyDate then includes hours`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 4, hours = 5, minutes = 0, seconds = 0)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals("4d 5h", res)
    }

    @Test
    fun `given days without finePrecision when formatPrettyDate then includes only days`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 4, hours = 5, minutes = 6, seconds = 0)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = false)

        assertEquals("4d", res)
    }

    @Test
    fun `given hours when formatPrettyDate then returns hours`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 0, hours = 5, minutes = 30, seconds = 0)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals(" 5h", res)
    }

    @Test
    fun `given minutes when formatPrettyDate then returns minutes`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 0, hours = 0, minutes = 12, seconds = 45)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals(" 12m", res)
    }

    @Test
    fun `given seconds when formatPrettyDate then returns seconds`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 0, hours = 0, minutes = 0, seconds = 42)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals(" 42s", res)
    }
}
