package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.l10n.LocalStrings

sealed interface OptionId {
    data object Add : OptionId

    data object Edit : OptionId

    data object Delete : OptionId

    data object Share : OptionId

    data object CopyUrl : OptionId

    data object Mute : OptionId

    data object Unmute : OptionId

    data object Block : OptionId

    data object Unblock : OptionId

    data object Pin : OptionId

    data object Unpin : OptionId

    data object ReportUser : OptionId

    data object ReportPost : OptionId

    data object ViewDetails : OptionId

    data object Quote : OptionId

    data object CopyToClipboard : OptionId

    data object Translate : OptionId

    data object AddShortcut : OptionId

    data object OpenInBrowser : OptionId

    data object RevokeQuote : OptionId

    interface Custom : OptionId
}

@Composable
private fun OptionId.toReadableName(): String = toGeneralActionName() ?: toModerationAndPostActionName().orEmpty()

@Composable
private fun OptionId.toGeneralActionName(): String? = when (this) {
    OptionId.Add -> LocalStrings.current.actionAddNew
    OptionId.Edit -> LocalStrings.current.actionEdit
    OptionId.Delete -> LocalStrings.current.actionDelete
    OptionId.Share -> LocalStrings.current.actionShare
    OptionId.CopyUrl -> LocalStrings.current.actionCopyUrl
    OptionId.CopyToClipboard -> LocalStrings.current.actionCopyToClipboard
    OptionId.OpenInBrowser -> LocalStrings.current.actionOpenInBrowser
    OptionId.ViewDetails -> LocalStrings.current.actionViewDetails
    else -> null
}

@Composable
private fun OptionId.toModerationAndPostActionName(): String? = when (this) {
    OptionId.Mute -> LocalStrings.current.actionMute
    OptionId.Unmute -> LocalStrings.current.actionUnmute
    OptionId.Block -> LocalStrings.current.actionBlock
    OptionId.Unblock -> LocalStrings.current.actionUnblock
    OptionId.Pin -> LocalStrings.current.actionPin
    OptionId.Unpin -> LocalStrings.current.actionUnpin
    OptionId.ReportUser -> LocalStrings.current.actionReportUser
    OptionId.ReportPost -> LocalStrings.current.actionReportPost
    OptionId.Quote -> LocalStrings.current.actionQuote
    OptionId.RevokeQuote -> LocalStrings.current.actionRemove
    else -> null
}

@Composable
fun OptionId.toOption() = Option(id = this, label = toReadableName())

fun OptionId.toOption(label: String) = Option(id = this, label = label)

data class Option(val id: OptionId, val label: String)
