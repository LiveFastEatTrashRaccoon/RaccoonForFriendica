package com.livefast.eattrash.raccoonforfriendica.feature.manageblocks.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_blocks_section_blocked
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_blocks_section_limited
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_blocks_section_muted
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_blocks_section_stop_words
import org.jetbrains.compose.resources.stringResource

sealed interface ManageBlocksSection {
    data object Muted : ManageBlocksSection

    data object Blocked : ManageBlocksSection

    data object Limited : ManageBlocksSection

    data object StopWords : ManageBlocksSection
}

@Composable
fun ManageBlocksSection.toReadableName(): String = when (this) {
    ManageBlocksSection.Blocked -> stringResource(CoreRes.string.manage_blocks_section_blocked)
    ManageBlocksSection.Muted -> stringResource(CoreRes.string.manage_blocks_section_muted)
    ManageBlocksSection.Limited -> stringResource(CoreRes.string.manage_blocks_section_limited)
    ManageBlocksSection.StopWords -> stringResource(CoreRes.string.manage_blocks_section_stop_words)
}
