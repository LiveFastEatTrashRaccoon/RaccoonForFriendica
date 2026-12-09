package com.livefast.eattrash.raccoonforfriendica.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_blue
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_green
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_rainbow
import com.livefast.eattrash.raccoonforfriendica.core.resources.comment_bar_theme_red
import org.jetbrains.compose.resources.stringResource

sealed interface CommentBarTheme {
    data object Red : CommentBarTheme

    data object Green : CommentBarTheme

    data object Blue : CommentBarTheme

    data object Rainbow : CommentBarTheme
}

fun Int?.toCommentBarTheme(): CommentBarTheme =
    when (this) {
        3 -> CommentBarTheme.Red
        2 -> CommentBarTheme.Green
        1 -> CommentBarTheme.Blue
        else -> CommentBarTheme.Rainbow
    }

fun CommentBarTheme.toInt(): Int =
    when (this) {
        CommentBarTheme.Red -> 3
        CommentBarTheme.Green -> 2
        CommentBarTheme.Blue -> 1
        CommentBarTheme.Rainbow -> 0
    }

@Composable
fun CommentBarTheme?.toReadableName() =
    when (this) {
        CommentBarTheme.Red -> stringResource(CoreRes.string.comment_bar_theme_red)
        CommentBarTheme.Green -> stringResource(CoreRes.string.comment_bar_theme_green)
        CommentBarTheme.Blue -> stringResource(CoreRes.string.comment_bar_theme_blue)
        else -> stringResource(CoreRes.string.comment_bar_theme_rainbow)
    }

fun CommentBarTheme?.toEmoji() =
    when (this) {
        CommentBarTheme.Red -> "\uD83E\uDD90"
        CommentBarTheme.Green -> "\uD83E\uDD8E"
        CommentBarTheme.Blue -> "\uD83D\uDC33"
        else -> "\uD83D\uDC0D"
    }
