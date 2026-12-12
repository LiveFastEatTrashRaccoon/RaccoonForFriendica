package com.livefast.eattrash.raccoonforfriendica.navigation

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.livefast.eattrash.raccoonforfriendica.core.navigation.BottomNavigationSection
import com.livefast.eattrash.raccoonforfriendica.feature.explore.ExploreScreen
import com.livefast.eattrash.raccoonforfriendica.feature.inbox.InboxScreen
import com.livefast.eattrash.raccoonforfriendica.feature.profile.ProfileScreen
import com.livefast.eattrash.raccoonforfriendica.feature.timeline.TimelineScreen

internal fun bottomGetEntryProvider(params: BottomEntryProviderParams): (NavKey) -> NavEntry<NavKey> = entryProvider {
    entry<BottomNavigationSection.Home> {
        TimelineScreen(
            model = params.timelineViewModel,
            lazyListState = params.timelineLazyListState,
        )
    }
    entry<BottomNavigationSection.Explore> {
        ExploreScreen(
            model = params.exploreViewModel,
            lazyListState = params.exploreLazyListState,
        )
    }
    entry<BottomNavigationSection.Inbox> {
        InboxScreen(
            model = params.inboxViewModel,
            lazyListState = params.inboxLazyListState,
        )
    }
    entry<BottomNavigationSection.Profile> {
        ProfileScreen(
            model = params.profileViewModel,
            myAccountModel = params.myAccountViewModel,
            myAccountLazyListState = params.myAccountLazyListState,
        )
    }
}
