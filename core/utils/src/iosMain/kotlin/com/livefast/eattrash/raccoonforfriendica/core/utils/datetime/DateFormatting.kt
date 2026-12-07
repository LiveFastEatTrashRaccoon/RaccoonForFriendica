package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitSecond
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSISO8601DateFormatter
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone
import platform.Foundation.timeIntervalSinceDate
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

private fun getDateFromIso8601Timestamp(string: String): NSDate? = NSISO8601DateFormatter().dateFromString(string)

actual fun getFormattedDate(iso8601Timestamp: String, format: String, withLocalTimezone: Boolean): String {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp) ?: return ""
    val dateFormatter =
        getDateFormatter(format).run {
            if (withLocalTimezone) {
                timeZone = NSTimeZone.localTimeZone
            }
            this
        }
    return dateFormatter.stringFromDate(date)
}

actual fun parseDate(value: String, format: String, withLocalTimezone: Boolean): String {
    val dateFormatter = getDateFormatter(
        format = format,
        withLocalTimezone = withLocalTimezone,
    )
    return safeCall {
        val date = dateFormatter.dateFromString(value) ?: return ""
        NSISO8601DateFormatter().stringFromDate(date)
    }.orEmpty()
}

internal actual fun getPrettyDate(
    iso8601Timestamp: String,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp) ?: return ""
    val now = NSDate()
    val calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    val delta =
        calendar.components(
            unitFlags =
            NSCalendarUnitSecond
                .or(NSCalendarUnitMinute)
                .or(NSCalendarUnitHour)
                .or(NSCalendarUnitDay)
                .or(NSCalendarUnitMonth)
                .or(NSCalendarUnitYear),
            fromDate = date,
            toDate = now,
            options = 0u,
        )
    val elapsed = ElapsedTimeComponents(
        years = delta.year,
        months = delta.month,
        days = delta.day,
        hours = delta.hour,
        minutes = delta.minute,
        seconds = delta.second,
    )
    return formatPrettyDate(
        elapsed = elapsed,
        labels = labels,
        finePrecision = finePrecision,
    )
}

actual fun getDurationFromNowToDate(iso8601Timestamp: String): Duration? {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp) ?: return null
    val interval = date.timeIntervalSinceDate(NSDate())
    return interval.toDuration(DurationUnit.SECONDS)
}

actual fun getDurationFromDateToNow(iso8601Timestamp: String): Duration? {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp) ?: return null
    val interval = NSDate().timeIntervalSinceDate(date)
    return interval.toDuration(DurationUnit.SECONDS)
}
