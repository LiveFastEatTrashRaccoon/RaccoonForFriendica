package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.livefast.eattrash.raccoonforfriendica.core.resources.LocalResources

@Composable
fun String.toPlatformIcon(): Painter {
    val platformName = lowercase()
    return platformName.toPrimaryPlatformIcon()
        ?: platformName.toSecondaryPlatformIcon()
        ?: LocalResources.current.activityPubSmallLogo
}

@Composable
private fun String.toPrimaryPlatformIcon(): Painter? = when (this) {
    "bluesky" -> LocalResources.current.blueskySmallLogo
    "diaspora" -> LocalResources.current.diasporaSmallLogo
    "flipboard" -> LocalResources.current.flipboardSmallLogo
    "friendica" -> LocalResources.current.friendicaSmallLogo
    "gnusocial", "gotosocial" -> LocalResources.current.gnuSocialSmallLogo
    "mastodon", "glitchsoc" -> LocalResources.current.mastodonSmallLogo
    "misskey", "sharkey" -> LocalResources.current.misskeySmallLogo
    else -> null
}

@Composable
private fun String.toSecondaryPlatformIcon(): Painter? = when (this) {
    "kbin", "mbin" -> LocalResources.current.kbinSmallLogo
    "lemmy" -> LocalResources.current.lemmySmallLogo
    "peertube" -> LocalResources.current.peerTubeSmallLogo
    "pixelfed" -> LocalResources.current.pixelfedSmallLogo
    "pleroma", "akkoma" -> LocalResources.current.pleromaSmallLogo
    "wordpress" -> LocalResources.current.wordPressSmallLogo
    else -> null
}
