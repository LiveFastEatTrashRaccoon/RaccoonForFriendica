package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

/**
 * Returns a lambda taking [T] as input if [condition] evaluates to true, or null if [condition] is false.
 */
fun <T> conditionalCallback(condition: Boolean, block: (T) -> Unit): ((T) -> Unit)? = if (condition) block else null

/**
 * Returns a no-arg lambda if [condition] evaluates to true, or null if [condition] is false.
 */
fun conditionalCallback(condition: Boolean, block: () -> Unit): (() -> Unit)? = if (condition) block else null
