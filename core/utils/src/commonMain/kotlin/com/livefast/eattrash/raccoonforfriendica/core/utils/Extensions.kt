package com.livefast.eattrash.raccoonforfriendica.core.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString

private const val NEAR_THE_END_THRESHOLD = 5

/**
 * Truncates this string to at most [length] characters, appending [ellipsis] when truncated.
 */
fun String?.ellipsize(length: Int = 100, ellipsis: String = "…"): String {
    if (isNullOrEmpty()) {
        return ""
    }
    if (this.length < length) {
        return this
    }
    return take(length - 1) + ellipsis
}

/**
 * Extracts the host/instance segment after `@` from a handle, or `null` if absent or empty.
 */
val String?.nodeName: String?
    get() =
        orEmpty()
            .let {
                if (it.contains('@')) {
                    it.substringAfter('@')
                } else {
                    ""
                }
            }.takeIf { it.isNotEmpty() }

/**
 * Extracts the local username segment before `@` from a handle, or `null` if absent or empty.
 */
val String?.detailName: String?
    get() =
        orEmpty()
            .let {
                if (it.contains('@')) {
                    it.substringBefore('@')
                } else {
                    ""
                }
            }.takeIf { it.isNotEmpty() }

/**
 * Returns `true` when this index is within the pagination threshold from the end of [list].
 */
fun Int.isNearTheEnd(list: List<*>): Boolean =
    this >= list.lastIndex - NEAR_THE_END_THRESHOLD || list.size <= NEAR_THE_END_THRESHOLD

/**
 * Replaces every match of this [Regex] in [original] using [onMatchResult] to append replacement text.
 */
fun Regex.substituteAllOccurrences(original: String, onMatchResult: StringBuilder.(MatchResult) -> Unit): String =
    buildString {
        val matches = findAll(original).toList()
        var index = 0
        for (match in matches) {
            val range = match.range
            append(original.subSequence(index, range.first))
            onMatchResult(match)
            index = range.last + 1
        }
        if (index < original.length) {
            append(original.subSequence(index, original.length))
        }
    }

/**
 * Replaces every match of this [Regex] in [original] using [onMatchResult] to build an [AnnotatedString].
 */
fun Regex.substituteAllOccurrences(
    original: AnnotatedString,
    onMatchResult: AnnotatedString.Builder.(MatchResult) -> Unit,
): AnnotatedString = buildAnnotatedString {
    val matches = findAll(original).toList()
    var index = 0
    for (match in matches) {
        val range = match.range
        append(original.subSequence(index, range.first))
        onMatchResult(match)
        index = range.last + 1
    }
    if (index < original.length) {
        append(original.subSequence(index, original.length))
    }
}
