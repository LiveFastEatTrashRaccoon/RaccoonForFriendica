package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_block
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_copy_to_clipboard
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_copy_url
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_edit
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_mute
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_in_browser
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_pin
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_quote
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_report_post
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_report_user
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_share
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unblock
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unmute
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unpin
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_view_details
import org.jetbrains.compose.resources.stringResource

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
    OptionId.Add -> stringResource(CoreRes.string.action_add_new)
    OptionId.Edit -> stringResource(CoreRes.string.action_edit)
    OptionId.Delete -> stringResource(CoreRes.string.action_delete)
    OptionId.Share -> stringResource(CoreRes.string.action_share)
    OptionId.CopyUrl -> stringResource(CoreRes.string.action_copy_url)
    OptionId.CopyToClipboard -> stringResource(CoreRes.string.action_copy_to_clipboard)
    OptionId.OpenInBrowser -> stringResource(CoreRes.string.action_open_in_browser)
    OptionId.ViewDetails -> stringResource(CoreRes.string.action_view_details)
    else -> null
}

@Composable
private fun OptionId.toModerationAndPostActionName(): String? = when (this) {
    OptionId.Mute -> stringResource(CoreRes.string.action_mute)
    OptionId.Unmute -> stringResource(CoreRes.string.action_unmute)
    OptionId.Block -> stringResource(CoreRes.string.action_block)
    OptionId.Unblock -> stringResource(CoreRes.string.action_unblock)
    OptionId.Pin -> stringResource(CoreRes.string.action_pin)
    OptionId.Unpin -> stringResource(CoreRes.string.action_unpin)
    OptionId.ReportUser -> stringResource(CoreRes.string.action_report_user)
    OptionId.ReportPost -> stringResource(CoreRes.string.action_report_post)
    OptionId.Quote -> stringResource(CoreRes.string.action_quote)
    OptionId.RevokeQuote -> stringResource(CoreRes.string.action_remove)
    else -> null
}

@Composable
fun OptionId.toOption() = Option(id = this, label = toReadableName())

fun OptionId.toOption(label: String) = Option(id = this, label = label)

data class Option(val id: OptionId, val label: String)
