package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_blue
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_gray
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_green
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_light_blue
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_orange
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_pink
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_purple
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_red
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_white
import com.livefast.eattrash.raccoonforfriendica.core.resources.theme_color_yellow
import org.jetbrains.compose.resources.stringResource

sealed interface ThemeColor {
    data object Blue : ThemeColor

    data object LightBlue : ThemeColor

    data object Purple : ThemeColor

    data object Green : ThemeColor

    data object Red : ThemeColor

    data object Orange : ThemeColor

    data object Yellow : ThemeColor

    data object Pink : ThemeColor

    data object Gray : ThemeColor

    data object White : ThemeColor
}

fun ThemeColor.toColor(): Color = when (this) {
    ThemeColor.Blue -> Color(0xff034078)
    ThemeColor.LightBlue -> Color(0xff3bceac)
    ThemeColor.Purple -> Color(0xff540d6e)
    ThemeColor.Green -> Color(0xff0ead69)
    ThemeColor.Red -> Color(0xffd00000)
    ThemeColor.Orange -> Color(0xfff85e00)
    ThemeColor.Yellow -> Color(0xffffba08)
    ThemeColor.Pink -> Color(0xffee4266)
    ThemeColor.Gray -> Color(0xffadb6c4)
    ThemeColor.White -> Color(0xFFD7D7D7)
}

@Composable
fun ThemeColor.toReadableName(): String = when (this) {
    ThemeColor.Blue -> stringResource(CoreRes.string.theme_color_blue)
    ThemeColor.LightBlue -> stringResource(CoreRes.string.theme_color_light_blue)
    ThemeColor.Purple -> stringResource(CoreRes.string.theme_color_purple)
    ThemeColor.Green -> stringResource(CoreRes.string.theme_color_green)
    ThemeColor.Red -> stringResource(CoreRes.string.theme_color_red)
    ThemeColor.Orange -> stringResource(CoreRes.string.theme_color_orange)
    ThemeColor.Yellow -> stringResource(CoreRes.string.theme_color_yellow)
    ThemeColor.Gray -> stringResource(CoreRes.string.theme_color_gray)
    ThemeColor.Pink -> stringResource(CoreRes.string.theme_color_pink)
    ThemeColor.White -> stringResource(CoreRes.string.theme_color_white)
}

fun ThemeColor.toEmoji(): String = when (this) {
    ThemeColor.Blue -> "\uD83D\uDC33"
    ThemeColor.LightBlue -> "\uD83D\uDC2C"
    ThemeColor.Purple -> "\uD83D\uDC19"
    ThemeColor.Green -> "\uD83D\uDC38"
    ThemeColor.Red -> "\uD83E\uDD80"
    ThemeColor.Orange -> "\uD83E\uDD8A"
    ThemeColor.Yellow -> "\uD83E\uDD94"
    ThemeColor.Gray -> "\uD83E\uDD9D"
    ThemeColor.Pink -> "\uD83E\uDD84"
    ThemeColor.White -> "\uD83D\uDC3B\u200D❄\uFE0F"
}
