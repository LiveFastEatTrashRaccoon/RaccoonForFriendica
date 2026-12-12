package com.livefast.eattrash.raccoonforfriendica.navigation

import androidx.compose.foundation.lazy.LazyListState
import com.livefast.eattrash.raccoonforfriendica.feature.explore.ExploreMvi
import com.livefast.eattrash.raccoonforfriendica.feature.inbox.InboxMvi
import com.livefast.eattrash.raccoonforfriendica.feature.profile.ProfileMvi
import com.livefast.eattrash.raccoonforfriendica.feature.profile.myaccount.MyAccountMvi
import com.livefast.eattrash.raccoonforfriendica.feature.timeline.TimelineMvi

internal data class BottomEntryProviderParams(
    val timelineViewModel: TimelineMvi,
    val timelineLazyListState: LazyListState,
    val exploreViewModel: ExploreMvi,
    val exploreLazyListState: LazyListState,
    val inboxViewModel: InboxMvi,
    val inboxLazyListState: LazyListState,
    val profileViewModel: ProfileMvi,
    val myAccountViewModel: MyAccountMvi,
    val myAccountLazyListState: LazyListState,
)
