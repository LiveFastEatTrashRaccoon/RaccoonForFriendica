package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAccessor
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

actual fun epochMillis(): Long = System.currentTimeMillis()

internal fun getDateTimeFormatter(pattern: String, withLocalTimezone: Boolean = false): DateTimeFormatter =
    DateTimeFormatter
        .ofPattern(pattern)
        .withLocale(Locale.US)
        .run {
            if (withLocalTimezone) {
                withZone(TimeZone.getDefault().toZoneId())
            } else {
                withZone(TimeZone.getTimeZone("UTC").toZoneId())
            }
        }

internal val defaultFormatter = getDateTimeFormatter("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'")
private val backupFormatter = getDateTimeFormatter("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")

private fun String.tryParse(): TemporalAccessor? {
    var res: TemporalAccessor? =
        safeCall { defaultFormatter.parse(this) }
    if (res == null) {
        res = safeCall { backupFormatter.parse(this) }
    }
    return res
}

actual fun Long.toIso8601Timestamp(withLocalTimezone: Boolean): String? {
    val offset =
        if (withLocalTimezone) {
            OffsetDateTime.now().offset
        } else {
            ZoneOffset.UTC
        }
    val date = LocalDateTime.ofEpochSecond(this / 1000, 0, offset)
    return defaultFormatter.format(date)
}

actual fun String.toEpochMillis(): Long {
    val accessor = tryParse() ?: return 0
    val instant = Instant.from(accessor)
    return Instant.EPOCH.until(instant, ChronoUnit.MILLIS)
}

actual fun Long.concatDateWithTime(hours: Int, minutes: Int, seconds: Int): Long {
    val calendar = GregorianCalendar.getInstance()
    calendar.timeInMillis = this
    calendar.set(Calendar.HOUR_OF_DAY, hours)
    calendar.set(Calendar.MINUTE, minutes)
    calendar.set(Calendar.SECOND, seconds)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

actual fun Long.extractTimePart(): TimeComponents {
    val calendar = GregorianCalendar.getInstance()
    calendar.timeInMillis = this
    val hours = calendar.get(Calendar.HOUR_OF_DAY)
    val minutes = calendar.get(Calendar.MINUTE)
    return TimeComponents(hours = hours, minutes = minutes)
}

actual fun Long.extractDatePart(): DateComponents {
    val calendar = GregorianCalendar.getInstance()
    calendar.timeInMillis = this
    val year = calendar.get(Calendar.YEAR)
    // months are starting from 0
    val month = calendar.get(Calendar.MONTH) + 1
    return DateComponents(year = year, month = month)
}

actual fun isToday(iso8601Timestamp: String): Boolean {
    val millis = iso8601Timestamp.toEpochMillis()
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    calendar.timeInMillis = epochMillis()
    val yearNow = calendar.get(Calendar.YEAR)
    val monthNow = calendar.get(Calendar.MONTH)
    val dayNow = calendar.get(Calendar.DAY_OF_MONTH)

    return year == yearNow && month == monthNow && day == dayNow
}
