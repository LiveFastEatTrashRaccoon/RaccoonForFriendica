package com.livefast.eattrash.raccoonforfriendica.core.utils.datetime

/**
 * Wall-clock time components extracted from a timestamp.
 */
data class TimeComponents(val hours: Int, val minutes: Int)

/**
 * Calendar date components (1-based [month] and [year]) extracted from a timestamp.
 */
data class DateComponents(val month: Int, val year: Int)

/**
 * Localized unit labels used when formatting elapsed durations into a human-readable string.
 */
internal data class PrettyDateLabels(
    val year: String,
    val month: String,
    val day: String,
    val hour: String,
    val minute: String,
    val second: String,
)

/**
 * Decomposed elapsed time between two instants, used to format relative dates across platforms.
 */
internal data class ElapsedTimeComponents(
    val years: Long,
    val months: Long,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
)
