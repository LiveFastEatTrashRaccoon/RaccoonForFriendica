package com.livefast.eattrash.raccoonforfriendica.main

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.livefast.eattrash.raccoonforfriendica.bottomnavigation.BottomNavigationItem
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.navigation.BottomNavigationSection
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_confirm_exit
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.feature.explore.ExploreMvi
import com.livefast.eattrash.raccoonforfriendica.feature.explore.ExploreScreen
import com.livefast.eattrash.raccoonforfriendica.feature.inbox.InboxMvi
import com.livefast.eattrash.raccoonforfriendica.feature.inbox.InboxScreen
import com.livefast.eattrash.raccoonforfriendica.feature.profile.ProfileMvi
import com.livefast.eattrash.raccoonforfriendica.feature.profile.ProfileScreen
import com.livefast.eattrash.raccoonforfriendica.feature.profile.myaccount.MyAccountMvi
import com.livefast.eattrash.raccoonforfriendica.feature.timeline.TimelineMvi
import com.livefast.eattrash.raccoonforfriendica.feature.timeline.TimelineScreen
import com.livefast.eattrash.raccoonforfriendica.navigation.BottomEntryProviderParams
import com.livefast.eattrash.raccoonforfriendica.navigation.bottomGetEntryProvider
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun MainScreen(
    timelineViewModel: TimelineMvi,
    exploreViewModel: ExploreMvi,
    inboxViewModel: InboxMvi,
    profileViewModel: ProfileMvi,
    myAccountViewModel: MyAccountMvi,
    timelineLazyListState: LazyListState,
    exploreLazyListState: LazyListState,
    inboxLazyListState: LazyListState,
    myAccountLazyListState: LazyListState,
    modifier: Modifier = Modifier,
    lockedSection: BottomNavigationSection = BottomNavigationSection.Home,
) {
    val model: MainMvi = metroViewModel<MainViewModel>()
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val currentSection by navigationCoordinator.currentBottomNavSection.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var bottomBarHeightPx by remember { mutableFloatStateOf(0f) }
    val bottomNavigationInsetPx = WindowInsets.navigationBars.getBottom(LocalDensity.current)
    val scrollConnection =
        remember {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    val delta = available.y
                    val newOffset =
                        (uiState.bottomBarOffsetHeightPx + delta).coerceIn(
                            // bottomNavigationInsetPx 2 times:
                            // - once for the actual offset due to the translation amount
                            // - once for the bottom inset artificially applied to NavigationBar
                            -(bottomBarHeightPx + (bottomNavigationInsetPx * 2)),
                            0f,
                        )
                    model.reduce(MainMvi.Intent.SetBottomBarOffsetHeightPx(newOffset))
                    return Offset.Zero
                }
            }
        }
    navigationCoordinator.setBottomBarScrollConnection(scrollConnection)
    val exitMessage = stringResource(CoreRes.string.message_confirm_exit)
    val backStack = rememberNavBackStack(
        configuration = BottomNavigationSection.SavedStateConfiguration,
        BottomNavigationSection.Home
    )

    val hasBottomNavigation = isWidthSizeClassBelow(WindowWidthSizeClass.Expanded)
    LaunchedEffect(navigationCoordinator, hasBottomNavigation, backStack) {
        if (hasBottomNavigation) {
            navigationCoordinator.setupBottomNavigationAdapter(backStack)
        }
    }
    LaunchedEffect(navigationCoordinator, hasBottomNavigation) {
        navigationCoordinator.exitMessageVisible
            .onEach { visible ->
                if (visible) {
                    snackbarHostState.showSnackbar(message = exitMessage)
                    navigationCoordinator.setExitMessageVisible(false)
                }
            }.launchIn(this)
        navigationCoordinator.globalMessage
            .onEach { message ->
                snackbarHostState.showSnackbar(message = message)
            }.launchIn(this)

        if (hasBottomNavigation) {
            navigationCoordinator.currentBottomNavSection.onEach {
                // when the current tab changes, reset the bottom bar offset to the default value
                model.reduce(MainMvi.Intent.SetBottomBarOffsetHeightPx(0f))
            }.launchIn(this)
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
            ) { data ->
                Snackbar(
                    modifier =
                        Modifier
                            .graphicsLayer {
                                translationY =
                                    (-uiState.bottomBarOffsetHeightPx)
                                        .coerceAtMost(bottomBarHeightPx - bottomNavigationInsetPx)
                            },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
        bottomBar = {
            if (hasBottomNavigation) {
                NavigationBar(
                    modifier =
                        Modifier
                            .onGloballyPositioned {
                                val height = it.size.height.toFloat()
                                // wait for the first non-null height
                                if (height > 0f && bottomBarHeightPx != height) {
                                    bottomBarHeightPx = height
                                }
                            }.offset {
                                IntOffset(
                                    x = 0,
                                    y = -uiState.bottomBarOffsetHeightPx.roundToInt(),
                                )
                            },
                    windowInsets =
                        WindowInsets(
                            left = 0,
                            top = 0,
                            right = 0,
                            bottom = bottomNavigationInsetPx,
                        ),
                    tonalElevation = 0.dp,
                ) {
                    for (section in uiState.bottomNavigationSections) {
                        BottomNavigationItem(
                            section = section,
                            selected = section == currentSection,
                            onClick = {
                                navigationCoordinator.setCurrentSection(section)
                            },
                        )
                    }
                }
            }
        },
    ) {
        if (hasBottomNavigation) {
            val entryProvider = remember(
                timelineViewModel,
                timelineLazyListState,
                exploreViewModel,
                exploreLazyListState,
                inboxViewModel,
                inboxLazyListState,
                profileViewModel,
                myAccountViewModel,
                myAccountLazyListState,
            ) {
                bottomGetEntryProvider(
                    BottomEntryProviderParams(
                        timelineViewModel = timelineViewModel,
                        timelineLazyListState = timelineLazyListState,
                        exploreViewModel = exploreViewModel,
                        exploreLazyListState = exploreLazyListState,
                        inboxViewModel = inboxViewModel,
                        inboxLazyListState = inboxLazyListState,
                        profileViewModel = profileViewModel,
                        myAccountViewModel = myAccountViewModel,
                        myAccountLazyListState = myAccountLazyListState,
                    ),
                )
            }
            NavDisplay(
                backStack = backStack,
                onBack = { navigationCoordinator.pop() },
                entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                entryProvider = entryProvider,
            )
        } else {
            when(lockedSection) {
                BottomNavigationSection.Home -> {
                    TimelineScreen(
                        model = timelineViewModel,
                        lazyListState = timelineLazyListState,
                    )
                }
                BottomNavigationSection.Explore -> {
                    ExploreScreen(
                        model = exploreViewModel,
                        lazyListState = exploreLazyListState,
                    )
                }
                is BottomNavigationSection.Inbox -> {
                    InboxScreen(
                        model = inboxViewModel,
                        lazyListState = inboxLazyListState,
                    )
                }
                BottomNavigationSection.Profile -> {
                    ProfileScreen(
                        model = profileViewModel,
                        myAccountModel = myAccountViewModel,
                        myAccountLazyListState = myAccountLazyListState,
                    )
                }
            }
        }
    }
}
