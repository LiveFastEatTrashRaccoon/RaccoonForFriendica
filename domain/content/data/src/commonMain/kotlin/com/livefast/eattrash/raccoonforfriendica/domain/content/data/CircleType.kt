package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.circle_type_group
import com.livefast.eattrash.raccoonforfriendica.core.resources.circle_type_predefined
import com.livefast.eattrash.raccoonforfriendica.core.resources.circle_type_user_defined
import com.livefast.eattrash.raccoonforfriendica.core.resources.group
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_other
import com.livefast.eattrash.raccoonforfriendica.core.resources.lightbulb
import com.livefast.eattrash.raccoonforfriendica.core.resources.workspaces_fill
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface CircleType {
    data object UserDefined : CircleType

    data object Predefined : CircleType

    data object Group : CircleType

    data object Other : CircleType
}

@Composable
fun CircleType.toIcon(): ImageVector = when (this) {
    CircleType.Group -> vectorResource(CoreRes.drawable.group)
    CircleType.Predefined -> vectorResource(CoreRes.drawable.lightbulb)
    CircleType.UserDefined -> vectorResource(CoreRes.drawable.workspaces_fill)
    CircleType.Other -> vectorResource(CoreRes.drawable.circle)
}

@Composable
fun CircleType.toReadableName(): String = when (this) {
    CircleType.Group -> stringResource(CoreRes.string.circle_type_group)
    CircleType.Predefined -> stringResource(CoreRes.string.circle_type_predefined)
    CircleType.UserDefined -> stringResource(CoreRes.string.circle_type_user_defined)
    CircleType.Other -> stringResource(CoreRes.string.item_other)
}
