package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

import kotlin.time.Duration

/**
 * Converts a date (in the ISO-8601 format) to another given format.
 */
expect fun getFormattedDate(iso8601Timestamp: String, format: String, withLocalTimezone: Boolean = true): String

/**
 * Parses a date (as String) given its format to an ISO-8601 string date.
 */
expect fun parseDate(value: String, format: String, withLocalTimezone: Boolean = false): String

/**
 * Formats the amount of time elapsed from an ISO-8601 date until now using the provided [labels].
 */
internal expect fun getPrettyDate(
    iso8601Timestamp: String,
    labels: PrettyDateLabels,
    finePrecision: Boolean = true,
): String

/**
 * Gets the duration from now to a future ISO-8601 date.
 */
expect fun getDurationFromNowToDate(iso8601Timestamp: String): Duration?

/**
 * Gets the duration from a past ISO-8601 date to now.
 */
expect fun getDurationFromDateToNow(iso8601Timestamp: String): Duration?
