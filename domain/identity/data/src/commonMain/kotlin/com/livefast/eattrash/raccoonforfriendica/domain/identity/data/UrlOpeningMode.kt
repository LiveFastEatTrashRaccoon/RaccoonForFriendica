package com.livefast.eattrash.raccoonforfriendica.domain.identity.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.url_opening_mode_custom_tabs
import com.livefast.eattrash.raccoonforfriendica.core.resources.url_opening_mode_external
import com.livefast.eattrash.raccoonforfriendica.core.resources.url_opening_mode_internal
import org.jetbrains.compose.resources.stringResource

sealed interface UrlOpeningMode {
    data object Internal : UrlOpeningMode

    data object External : UrlOpeningMode

    data object CustomTabs : UrlOpeningMode
}

fun Int.toUrlOpeningMode(): UrlOpeningMode = when (this) {
    2 -> UrlOpeningMode.Internal
    1 -> UrlOpeningMode.CustomTabs
    else -> UrlOpeningMode.External
}

fun UrlOpeningMode.toInt(): Int = when (this) {
    UrlOpeningMode.Internal -> 2
    UrlOpeningMode.CustomTabs -> 1
    UrlOpeningMode.External -> 0
}

@Composable
fun UrlOpeningMode.toReadableName(): String = when (this) {
    UrlOpeningMode.Internal -> stringResource(CoreRes.string.url_opening_mode_internal)
    UrlOpeningMode.CustomTabs -> stringResource(CoreRes.string.url_opening_mode_custom_tabs)
    UrlOpeningMode.External -> stringResource(CoreRes.string.url_opening_mode_external)
}
