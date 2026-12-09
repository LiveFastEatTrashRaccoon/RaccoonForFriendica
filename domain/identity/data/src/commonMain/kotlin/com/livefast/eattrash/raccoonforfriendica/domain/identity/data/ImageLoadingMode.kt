package com.livefast.eattrash.raccoonforfriendica.domain.identity.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.image_loading_mode_always
import com.livefast.eattrash.raccoonforfriendica.core.resources.image_loading_mode_on_demand
import com.livefast.eattrash.raccoonforfriendica.core.resources.image_loading_mode_on_wi_fi
import org.jetbrains.compose.resources.stringResource

sealed interface ImageLoadingMode {
    data object OnDemand : ImageLoadingMode

    data object Always : ImageLoadingMode

    data object OnWifi : ImageLoadingMode
}

@Composable
fun ImageLoadingMode.toReadableName(): String = when (this) {
    ImageLoadingMode.OnWifi -> stringResource(CoreRes.string.image_loading_mode_on_wi_fi)
    ImageLoadingMode.Always -> stringResource(CoreRes.string.image_loading_mode_always)
    ImageLoadingMode.OnDemand -> stringResource(CoreRes.string.image_loading_mode_on_demand)
}

fun ImageLoadingMode.toInt(): Int = when (this) {
    ImageLoadingMode.Always -> 1
    ImageLoadingMode.OnWifi -> 2
    else -> 0
}

fun Int.toImageLoadingMode(): ImageLoadingMode = when (this) {
    2 -> ImageLoadingMode.OnWifi
    1 -> ImageLoadingMode.Always
    else -> ImageLoadingMode.OnDemand
}
