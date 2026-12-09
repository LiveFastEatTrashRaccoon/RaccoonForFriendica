package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.activitypub_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.bluesky_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.diaspora_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.flipboard_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.friendica_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.gnusocial_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.kbin_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.lemmy_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.mastodon_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.misskey_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.peertube_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.pixelfed_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.pleroma_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.wordpress_small
import org.jetbrains.compose.resources.painterResource

@Composable
fun String.toPlatformIcon(): Painter {
    val platformName = lowercase()
    return platformName.toPrimaryPlatformIcon()
        ?: platformName.toSecondaryPlatformIcon()
        ?: painterResource(CoreRes.drawable.activitypub_small)
}

@Composable
private fun String.toPrimaryPlatformIcon(): Painter? = when (this) {
    "bluesky" -> painterResource(CoreRes.drawable.bluesky_small)
    "diaspora" -> painterResource(CoreRes.drawable.diaspora_small)
    "flipboard" -> painterResource(CoreRes.drawable.flipboard_small)
    "friendica" -> painterResource(CoreRes.drawable.friendica_small)
    "gnusocial", "gotosocial" -> painterResource(CoreRes.drawable.gnusocial_small)
    "mastodon", "glitchsoc" -> painterResource(CoreRes.drawable.mastodon_small)
    "misskey", "sharkey" -> painterResource(CoreRes.drawable.misskey_small)
    else -> null
}

@Composable
private fun String.toSecondaryPlatformIcon(): Painter? = when (this) {
    "kbin", "mbin" -> painterResource(CoreRes.drawable.kbin_small)
    "lemmy" -> painterResource(CoreRes.drawable.lemmy_small)
    "peertube" -> painterResource(CoreRes.drawable.peertube_small)
    "pixelfed" -> painterResource(CoreRes.drawable.pixelfed_small)
    "pleroma", "akkoma" -> painterResource(CoreRes.drawable.pleroma_small)
    "wordpress" -> painterResource(CoreRes.drawable.wordpress_small)
    else -> null
}
