package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.unpublished_section_drafts
import com.livefast.eattrash.raccoonforfriendica.core.resources.unpublished_section_scheduled
import org.jetbrains.compose.resources.stringResource

sealed interface UnpublishedType {
    data object Scheduled : UnpublishedType

    data object Drafts : UnpublishedType
}

@Composable
fun UnpublishedType.toReadableName(): String = when (this) {
    UnpublishedType.Drafts -> stringResource(CoreRes.string.unpublished_section_drafts)
    UnpublishedType.Scheduled -> stringResource(CoreRes.string.unpublished_section_scheduled)
}
