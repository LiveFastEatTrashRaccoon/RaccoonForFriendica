package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.date_day_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.date_month_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.date_year_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_hour_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_minute_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_second_short
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round
import kotlin.time.Duration

/**
 * Formats an ISO-8601 timestamp string as a localized relative time expression from now.
 */
@Composable
fun String.prettifyDate(): String {
    if (isEmpty()) {
        return ""
    }
    val normalizedTimestamp = if (endsWith("Z")) this else "${this}Z"
    val labels = PrettyDateLabels(
        year = stringResource(CoreRes.string.date_year_short),
        month = stringResource(CoreRes.string.date_month_short),
        day = stringResource(CoreRes.string.date_day_short),
        hour = stringResource(CoreRes.string.time_hour_short),
        minute = stringResource(CoreRes.string.time_minute_short),
        second = stringResource(CoreRes.string.time_second_short),
    )
    return getPrettyDate(
        iso8601Timestamp = normalizedTimestamp,
        labels = labels,
    )
}

/**
 * Formats decomposed [elapsed] time components into a human-readable relative string.
 */
internal fun formatPrettyDate(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String = when {
    elapsed.years >= 1 -> formatElapsedYears(elapsed, labels, finePrecision)
    elapsed.months >= 1 -> formatElapsedMonths(elapsed, labels, finePrecision)
    elapsed.days >= 1 -> formatElapsedDays(elapsed, labels, finePrecision)
    elapsed.hours >= 1 -> " ${elapsed.hours}${labels.hour}"
    elapsed.minutes >= 1 -> " ${elapsed.minutes}${labels.minute}"
    else -> " ${elapsed.seconds}${labels.second}"
}

private fun formatElapsedYears(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String = buildString {
    append("${elapsed.years}${labels.year}")
    if (finePrecision) {
        if (elapsed.months > 0) {
            append(" ${elapsed.months}${labels.month}")
        }
        if (elapsed.days > 0) {
            append(" ${elapsed.days}${labels.day}")
        }
    }
}

private fun formatElapsedMonths(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String = buildString {
    append("${elapsed.months}${labels.month}")
    if (finePrecision && elapsed.days > 0) {
        append(" ${elapsed.days}${labels.day}")
    }
}

private fun formatElapsedDays(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String = buildString {
    append("${elapsed.days}${labels.day}")
    if (finePrecision && (elapsed.hours > 0 || elapsed.minutes > 0)) {
        append(" ${elapsed.hours}${labels.hour}")
    }
}

/**
 * Formats this [Duration] as a human-readable string using the given localized unit labels.
 */
fun Duration.getPrettyDuration(
    secondsLabel: String,
    minutesLabel: String,
    hoursLabel: String,
    daysLabel: String,
    finePrecision: Boolean = true,
): String = when {
    inWholeDays > 0 ->
        buildString {
            append(inWholeDays)
            append(daysLabel)
            val remainderHours = inWholeHours % 24
            val remainderMinutes = inWholeMinutes % 60
            val remainderSeconds = inWholeSeconds % 60
            if (remainderHours > 0) {
                append(" ")
                append(remainderHours)
                append(hoursLabel)
            }
            if (finePrecision) {
                if (remainderMinutes > 0) {
                    append(" ")
                    append(remainderMinutes)
                    append(minutesLabel)
                }
                if (remainderSeconds > 0) {
                    append(" ")
                    append(remainderSeconds)
                    append(secondsLabel)
                }
            }
        }
    inWholeHours > 0 ->
        buildString {
            append(inWholeHours)
            append(hoursLabel)
            val remainderMinutes = inWholeMinutes % 60
            val remainderSeconds = inWholeSeconds % 60
            if (remainderMinutes > 0) {
                append(" ")
                append(remainderMinutes)
                append(minutesLabel)
            }
            if (finePrecision) {
                if (remainderSeconds > 0) {
                    append(" ")
                    append(remainderSeconds)
                    append(secondsLabel)
                }
            }
        }

    inWholeMinutes > 0 ->
        buildString {
            append(inWholeMinutes)
            append(minutesLabel)
            val remainderSeconds = inWholeSeconds % 60
            if (remainderSeconds > 0) {
                append(" ")
                append(remainderSeconds)
                append(secondsLabel)
            }
        }

    else ->
        buildString {
            val rounded = round((inWholeMilliseconds / 1000.0) * 10.0) / 10.0
            if (rounded % 1 <= 0) {
                append(rounded.toInt())
            } else {
                append(rounded)
            }
            append(secondsLabel)
        }
}
