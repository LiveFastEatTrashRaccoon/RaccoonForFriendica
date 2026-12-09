package com.livefast.eattrash.raccoonforfriendica.feature.drawer

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.navigation.Destination
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_circle_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.announcements_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.bookmarks_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.bookmarks_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.calendar_month_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.calendar_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.campaign
import com.livefast.eattrash.raccoonforfriendica.core.resources.chatFill
import com.livefast.eattrash.raccoonforfriendica.core.resources.dashboard
import com.livefast.eattrash.raccoonforfriendica.core.resources.direct_messages_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.dns_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorite_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorites_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.flaky
import com.livefast.eattrash.raccoonforfriendica.core.resources.follow_requests_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.followed_hashtags_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.gallery_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.home_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.inbox_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_circles_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.menu
import com.livefast.eattrash.raccoonforfriendica.core.resources.node_info_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_explore
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_home
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_inbox
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_profile
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.shortcuts_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.stylus_fountain_pen_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.tag
import com.livefast.eattrash.raccoonforfriendica.core.resources.unpublished_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.workspaces_fill
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun PermanentDrawerContent(
    currentDestination: Destination,
    onSelectDestination: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    model: PermanentDrawerMvi = metroViewModel<PermanentDrawerViewModel>(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val destinations = buildList {
        add(Destination.Main)
        add(Destination.Explore)
        add(Destination.Inbox)
        add(Destination.Profile)
        if (uiState.isLogged) {
            add(Destination.Favorites)
            add(Destination.Bookmarks)
            add(Destination.FollowedHashtags)
            add(Destination.FollowRequests)
            add(Destination.Circles)
            if (uiState.hasAnnouncements) {
                add(Destination.Announcements)
            }
            if (uiState.hasDirectMessages) {
                add(Destination.ConversationList)
            }
            if (uiState.hasGallery) {
                add(Destination.Gallery)
            }
            add(Destination.Unpublished)
            if (uiState.hasCalendar) {
                add(Destination.Calendar)
            }
            add(Destination.ShortcutList)
        }
        add(Destination.NodeInfo)
        add(Destination.Settings)
    }
    val drawerWidth by animateDpAsState(if (uiState.isExpanded) 220.dp else 72.dp)

    Column(
        modifier = modifier
            .padding(Spacing.xs)
            .width(drawerWidth)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconButton(
            modifier = Modifier.align(Alignment.Start)
                .padding(
                    start = if (uiState.isExpanded) {
                        Spacing.xs
                    } else {
                        Spacing.s
                    },
                ),
            onClick = {
                model.reduce(PermanentDrawerMvi.Intent.ToggleExpanded)
            },
        ) {
            Icon(
                imageVector = vectorResource(CoreRes.drawable.menu),
                contentDescription = null,
            )
        }

        for (destination in destinations) {
            NavigationDrawerItem(
                modifier = Modifier
                    .then(
                        if (uiState.isExpanded) Modifier.fillMaxWidth() else Modifier,
                    ),
                selected = currentDestination == destination,
                label = {
                    if (uiState.isExpanded) {
                        Text(
                            text = destination.toReadableName(),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    }
                },
                icon = {
                    Icon(
                        modifier = Modifier
                            .then(
                                if (uiState.isExpanded) Modifier else Modifier.padding(start = Spacing.s),
                            ),
                        imageVector = destination.toIcon(),
                        contentDescription = null,
                    )
                },
                badge = {
                    if (destination == Destination.Inbox && uiState.unreadItems > 0 && uiState.isExpanded) {
                        Badge {
                            Text(
                                text = if (uiState.unreadItems <= 10) {
                                    "${uiState.unreadItems}"
                                } else {
                                    "10+"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            )
                        }
                    }
                },
                onClick = {
                    onSelectDestination(destination)
                },
            )
        }
    }
}

@Composable
private fun Destination.toIcon(): ImageVector = when (this) {
    Destination.Main -> vectorResource(CoreRes.drawable.home_fill)
    Destination.Explore -> vectorResource(CoreRes.drawable.explore_fill)
    Destination.Inbox -> vectorResource(CoreRes.drawable.inbox_fill)
    Destination.Favorites -> vectorResource(CoreRes.drawable.favorite_fill)
    Destination.Bookmarks -> vectorResource(CoreRes.drawable.bookmarks_fill)
    Destination.FollowedHashtags -> vectorResource(CoreRes.drawable.tag)
    Destination.FollowRequests -> vectorResource(CoreRes.drawable.flaky)
    Destination.Circles -> vectorResource(CoreRes.drawable.workspaces_fill)
    Destination.Announcements -> vectorResource(CoreRes.drawable.campaign)
    Destination.ConversationList -> vectorResource(CoreRes.drawable.chatFill)
    Destination.Gallery -> vectorResource(CoreRes.drawable.dashboard)
    Destination.Unpublished -> vectorResource(CoreRes.drawable.stylus_fountain_pen_fill)
    Destination.Calendar -> vectorResource(CoreRes.drawable.calendar_month_fill)
    Destination.ShortcutList -> vectorResource(CoreRes.drawable.explore_fill)
    Destination.Profile -> vectorResource(CoreRes.drawable.account_circle_fill)
    Destination.NodeInfo -> vectorResource(CoreRes.drawable.dns_fill)
    Destination.Settings -> vectorResource(CoreRes.drawable.settings_fill)
    else -> vectorResource(CoreRes.drawable.home_fill)
}

@Composable
private fun Destination.toReadableName(): String = when (this) {
    Destination.Main -> stringResource(CoreRes.string.section_title_home)
    Destination.Explore -> stringResource(CoreRes.string.section_title_explore)
    Destination.Inbox -> stringResource(CoreRes.string.section_title_inbox)
    Destination.Favorites -> stringResource(CoreRes.string.favorites_title)
    Destination.Bookmarks -> stringResource(CoreRes.string.bookmarks_title)
    Destination.FollowedHashtags -> stringResource(CoreRes.string.followed_hashtags_title)
    Destination.FollowRequests -> stringResource(CoreRes.string.follow_requests_title)
    Destination.Circles -> stringResource(CoreRes.string.manage_circles_title)
    Destination.Announcements -> stringResource(CoreRes.string.announcements_title)
    Destination.ConversationList -> stringResource(CoreRes.string.direct_messages_title)
    Destination.Gallery -> stringResource(CoreRes.string.gallery_title)
    Destination.Unpublished -> stringResource(CoreRes.string.unpublished_title)
    Destination.Calendar -> stringResource(CoreRes.string.calendar_title)
    Destination.ShortcutList -> stringResource(CoreRes.string.shortcuts_title)
    Destination.Profile -> stringResource(CoreRes.string.section_title_profile)
    Destination.NodeInfo -> stringResource(CoreRes.string.node_info_title)
    Destination.Settings -> stringResource(CoreRes.string.settings_title)
    else -> ""
}
