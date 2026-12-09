package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_larger
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_largest
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_normal
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_smaller
import com.livefast.eattrash.raccoonforfriendica.core.resources.font_scale_smallest
import org.jetbrains.compose.resources.stringResource

sealed interface UiFontScale {
    data object Largest : UiFontScale

    data object Larger : UiFontScale

    data object Normal : UiFontScale

    data object Smaller : UiFontScale

    data object Smallest : UiFontScale
}

fun UiFontScale.toScaleFactor(): Float = when (this) {
    UiFontScale.Largest -> 1.25f
    UiFontScale.Larger -> 1.2f
    UiFontScale.Normal -> 1.15f
    UiFontScale.Smaller -> 1.1f
    UiFontScale.Smallest -> 1f
}

fun UiFontScale.toInt(): Int = when (this) {
    UiFontScale.Normal -> 0
    UiFontScale.Largest -> 1
    UiFontScale.Larger -> 2
    UiFontScale.Smaller -> 3
    UiFontScale.Smallest -> 4
}

fun Int.toUiFontScale(): UiFontScale = when (this) {
    1 -> UiFontScale.Largest
    2 -> UiFontScale.Larger
    3 -> UiFontScale.Smaller
    4 -> UiFontScale.Smallest
    else -> UiFontScale.Normal
}

@Composable
fun UiFontScale.toReadableName(): String = when (this) {
    UiFontScale.Largest -> stringResource(CoreRes.string.font_scale_largest)
    UiFontScale.Larger -> stringResource(CoreRes.string.font_scale_larger)
    UiFontScale.Normal -> stringResource(CoreRes.string.font_scale_normal)
    UiFontScale.Smaller -> stringResource(CoreRes.string.font_scale_smaller)
    UiFontScale.Smallest -> stringResource(CoreRes.string.font_scale_smallest)
}
