package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import java.time.Period
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration
import kotlin.time.toKotlinDuration
import java.time.Duration as JavaDuration

private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60
private const val SECONDS_PER_MINUTE = 60

private fun getDateFromIso8601Timestamp(string: String): ZonedDateTime = ZonedDateTime.parse(string)

actual fun getFormattedDate(iso8601Timestamp: String, format: String, withLocalTimezone: Boolean): String {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp)
    val formatter =
        DateTimeFormatter.ofPattern(format).run {
            if (withLocalTimezone) {
                withZone(ZoneOffset.systemDefault())
            } else {
                this
            }
        }
    return date.format(formatter)
}

actual fun parseDate(value: String, format: String, withLocalTimezone: Boolean): String {
    val formatter = getDateTimeFormatter(
        pattern = format,
        withLocalTimezone = withLocalTimezone,
    )
    return safeCall {
        val date = formatter.parse(value)
        defaultFormatter.format(date)
    }.orEmpty()
}

internal actual fun getPrettyDate(
    iso8601Timestamp: String,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String {
    val now = ZonedDateTime.now()
    val date = getDateFromIso8601Timestamp(iso8601Timestamp)
    val period = Period.between(date.toLocalDate(), now.toLocalDate())
    val duration = JavaDuration.between(date.toInstant(), now.toInstant()).toKotlinDuration()
    val elapsed = ElapsedTimeComponents(
        years = period.years.toLong(),
        months = period.months.toLong(),
        days = period.days.toLong(),
        hours = duration.inWholeHours % HOURS_PER_DAY,
        minutes = duration.inWholeMinutes % MINUTES_PER_HOUR,
        seconds = duration.inWholeSeconds % SECONDS_PER_MINUTE,
    )
    return formatPrettyDate(
        elapsed = elapsed,
        labels = labels,
        finePrecision = finePrecision,
    )
}

actual fun getDurationFromNowToDate(iso8601Timestamp: String): Duration? = safeCall {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp).toOffsetDateTime()
    val now = ZonedDateTime.now()
    val duration = JavaDuration.between(now, date)
    duration.toKotlinDuration()
}

actual fun getDurationFromDateToNow(iso8601Timestamp: String): Duration? = safeCall {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp).toOffsetDateTime()
    val now = ZonedDateTime.now()
    val duration = JavaDuration.between(date, now)
    duration.toKotlinDuration()
}
