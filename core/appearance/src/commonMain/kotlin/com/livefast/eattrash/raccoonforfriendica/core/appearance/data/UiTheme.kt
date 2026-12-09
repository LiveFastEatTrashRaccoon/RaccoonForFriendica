package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.computer
import com.livefast.eattrash.raccoonforfriendica.core.resources.dark_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.dark_mode_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.light_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_theme_black
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_theme_dark
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_theme_light
import com.livefast.eattrash.raccoonforfriendica.core.resources.system_default
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface UiTheme {
    data object Light : UiTheme

    data object Dark : UiTheme

    data object Black : UiTheme

    data object Default : UiTheme
}

fun Int.toUiTheme(): UiTheme = when (this) {
    3 -> UiTheme.Black
    2 -> UiTheme.Dark
    1 -> UiTheme.Light
    else -> UiTheme.Default
}

fun UiTheme.toInt(): Int = when (this) {
    UiTheme.Black -> 3
    UiTheme.Dark -> 2
    UiTheme.Light -> 1
    else -> 0
}

@Composable
fun UiTheme?.toReadableName(): String = when (this) {
    UiTheme.Black -> stringResource(CoreRes.string.settings_theme_black)
    UiTheme.Dark -> stringResource(CoreRes.string.settings_theme_dark)
    UiTheme.Light -> stringResource(CoreRes.string.settings_theme_light)
    else -> stringResource(CoreRes.string.system_default)
}

@Composable
fun UiTheme.toIcon(): ImageVector = when (this) {
    UiTheme.Black -> vectorResource(CoreRes.drawable.dark_mode_fill)
    UiTheme.Dark -> vectorResource(CoreRes.drawable.dark_mode)
    UiTheme.Light -> vectorResource(CoreRes.drawable.light_mode)
    else -> vectorResource(CoreRes.drawable.computer)
}
