package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_section_all
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_section_media
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_section_pinned
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_section_posts
import org.jetbrains.compose.resources.stringResource

sealed interface UserSection {
    data object Posts : UserSection

    data object All : UserSection

    data object Pinned : UserSection

    data object Media : UserSection
}

@Composable
fun UserSection.toReadableName(): String = when (this) {
    UserSection.Posts -> stringResource(CoreRes.string.account_section_posts)
    UserSection.All -> stringResource(CoreRes.string.account_section_all)
    UserSection.Pinned -> stringResource(CoreRes.string.account_section_pinned)
    UserSection.Media -> stringResource(CoreRes.string.account_section_media)
}
