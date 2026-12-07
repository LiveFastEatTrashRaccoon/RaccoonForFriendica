package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

/**
 * Get the timestamp (in millis) for the current moment from the beginning of the epoch.
 */
expect fun epochMillis(): Long

/**
 * Convert from a timestamp (in milliseconds) to an ISO-8601 string date.
 */
expect fun Long.toIso8601Timestamp(withLocalTimezone: Boolean = true): String?

/**
 * Convert from an ISO-8601 string date to a timestamp (in milliseconds).
 */
expect fun String.toEpochMillis(): Long

/**
 * Updates the time part of a timestamp (in milliseconds).
 */
expect fun Long.concatDateWithTime(hours: Int, minutes: Int, seconds: Int): Long

/**
 * Extract the time (hours, minutes) from a timestamp (in milliseconds).
 */
expect fun Long.extractTimePart(): TimeComponents

/**
 * Extract the date (year, month) from a timestamp (in milliseconds).
 */
expect fun Long.extractDatePart(): DateComponents

/**
 * Determines whether the date represented in the ISO-8601 string belongs to the current day.
 */
expect fun isToday(iso8601Timestamp: String): Boolean
