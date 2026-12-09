package com.livefast.eattrash.raccoonforfriendica.core.utils.appicon

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.app_icon_classical
import com.livefast.eattrash.raccoonforfriendica.core.resources.app_icon_default
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.stringResource

sealed interface AppIconVariant {
    data object Default : AppIconVariant

    data object Alt : AppIconVariant
}

interface AppIconManager {
    val supportsMultipleIcons: Boolean
    val current: StateFlow<AppIconVariant>

    fun changeIcon(variant: AppIconVariant)
}

@Composable
fun AppIconVariant.toReadableName(): String = when (this) {
    AppIconVariant.Alt -> stringResource(CoreRes.string.app_icon_classical)
    AppIconVariant.Default -> stringResource(CoreRes.string.app_icon_default)
}

fun AppIconVariant.toInt(): Int = when (this) {
    AppIconVariant.Alt -> 1
    AppIconVariant.Default -> 0
}

fun Int.toAppIconVariant(): AppIconVariant = when (this) {
    1 -> AppIconVariant.Alt
    else -> AppIconVariant.Default
}
