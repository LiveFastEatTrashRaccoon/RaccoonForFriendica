package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.bar_theme_opaque
import com.livefast.eattrash.raccoonforfriendica.core.resources.bar_theme_solid
import com.livefast.eattrash.raccoonforfriendica.core.resources.bar_theme_transparent
import org.jetbrains.compose.resources.stringResource

sealed interface UiBarTheme {
    data object Solid : UiBarTheme

    data object Transparent : UiBarTheme

    data object Opaque : UiBarTheme
}

fun UiBarTheme?.toInt(): Int = when (this) {
    UiBarTheme.Solid -> 1
    UiBarTheme.Opaque -> 2
    else -> 0
}

fun Int.toUIBarTheme(): UiBarTheme = when (this) {
    1 -> UiBarTheme.Solid
    2 -> UiBarTheme.Opaque
    else -> UiBarTheme.Transparent
}

@Composable
fun UiBarTheme?.toReadableName(): String = when (this) {
    UiBarTheme.Transparent -> stringResource(CoreRes.string.bar_theme_transparent)
    UiBarTheme.Opaque -> stringResource(CoreRes.string.bar_theme_opaque)
    else -> stringResource(CoreRes.string.bar_theme_solid)
}
