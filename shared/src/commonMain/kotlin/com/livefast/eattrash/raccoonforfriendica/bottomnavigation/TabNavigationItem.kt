package com.livefast.eattrash.raccoonforfriendica.bottomnavigation

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.livefast.eattrash.raccoonforfriendica.core.navigation.BottomNavigationSection
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_circle_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.home_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.inbox_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_explore
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_home
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_inbox
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_profile
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun RowScope.BottomNavigationItem(
    section: BottomNavigationSection,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    NavigationBarItem(
        onClick = onClick,
        selected = selected,
        interactionSource = interactionSource,
        icon = {
            BadgedBox(
                badge = {
                    val unreadCount = (section as? BottomNavigationSection.Inbox)?.unreadItems ?: 0
                    if (unreadCount > 0) {
                        Badge(
                            modifier = Modifier.align(Alignment.TopEnd),
                        ) {
                            Text(
                                text = if (unreadCount <= 10) "$unreadCount" else "10+",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            )
                        }
                    }
                },
            ) {
                Icon(
                    imageVector = section.toIcon(),
                    contentDescription = null,
                )
            }
        },
        label = {
            Text(
                modifier = Modifier,
                text = section.toReadableName(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Composable
private fun BottomNavigationSection.toIcon(): ImageVector = when (this) {
    BottomNavigationSection.Explore -> vectorResource(CoreRes.drawable.explore_fill)
    BottomNavigationSection.Home -> vectorResource(CoreRes.drawable.home_fill)
    is BottomNavigationSection.Inbox -> vectorResource(CoreRes.drawable.inbox_fill)
    BottomNavigationSection.Profile -> vectorResource(CoreRes.drawable.account_circle_fill)
}

@Composable
private fun BottomNavigationSection.toReadableName(): String = when (this) {
    BottomNavigationSection.Explore -> stringResource(CoreRes.string.section_title_explore)
    BottomNavigationSection.Home -> stringResource(CoreRes.string.section_title_home)
    is BottomNavigationSection.Inbox -> stringResource(CoreRes.string.section_title_inbox)
    BottomNavigationSection.Profile -> stringResource(CoreRes.string.section_title_profile)
}
