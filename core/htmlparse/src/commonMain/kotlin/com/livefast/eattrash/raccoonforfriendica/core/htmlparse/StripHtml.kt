package com.livefast.eattrash.raccoonforfriendica.core.htmlparse

import androidx.compose.ui.graphics.Color

fun String.stripHtml(): String = parseHtml(linkColor = Color.Unspecified, quoteColor = Color.Unspecified).toString()
