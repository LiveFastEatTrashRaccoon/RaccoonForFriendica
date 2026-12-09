package com.livefast.eattrash.raccoonforfriendica.feature.licences.models

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.palette
import com.livefast.eattrash.raccoonforfriendica.core.resources.sdk
import org.jetbrains.compose.resources.vectorResource

sealed interface LicenceItemType {
    data object Library : LicenceItemType

    data object Resource : LicenceItemType
}

@Composable
internal fun LicenceItemType.toIcon(): ImageVector = when (this) {
    LicenceItemType.Library -> vectorResource(CoreRes.drawable.sdk)
    LicenceItemType.Resource -> vectorResource(CoreRes.drawable.palette)
}
