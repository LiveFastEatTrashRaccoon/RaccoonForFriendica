package com.livefast.eattrash.raccoonforfriendica.feature.inbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.navigation.BottomNavigationSection
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete_follow_request
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_dismiss_all_notifications
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_filter
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_side_menu
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unfollow
import com.livefast.eattrash.raccoonforfriendica.core.resources.done_all
import com.livefast.eattrash.raccoonforfriendica.core.resources.filter_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.menu
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_are_you_sure
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_inbox
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_user_unlogged
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_inbox
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatusNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.original
import com.livefast.eattrash.raccoonforfriendica.domain.urlhandler.openExternally
import com.livefast.eattrash.raccoonforfriendica.feature.inbox.composable.ConfigureNotificationTypeDialog
import com.livefast.eattrash.raccoonforfriendica.feature.inbox.composable.NotificationItem
import com.livefast.eattrash.raccoonforfriendica.feature.inbox.composable.NotificationItemPlaceholder
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun InboxScreen(
    model: InboxMvi,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val drawerCoordinator = LocalUiDeps.current.drawerCoordinator
    val mainRouter = LocalUiDeps.current.mainRouter
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val connection = navigationCoordinator.getBottomBarScrollConnection()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var confirmUnfollowDialogUserId by remember { mutableStateOf<String?>(null) }
    var confirmDeleteFollowRequestDialogUserId by remember { mutableStateOf<String?>(null) }
    var confirmDismissAllDialogOpen by remember { mutableStateOf(false) }
    var configureSelectedTypesDialogOpen by remember { mutableStateOf(false) }
    val successMessage = stringResource(CoreRes.string.message_success)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)

    suspend fun goBackToTop() {
        safeCallSuspend {
            lazyListState.scrollToItem(0)
            topAppBarState.heightOffset = 0f
            topAppBarState.contentOffset = 0f
        }
    }

    LaunchedEffect(navigationCoordinator) {
        navigationCoordinator.onDoubleTabSelection
            .onEach { section ->
                if (section is BottomNavigationSection.Inbox) {
                    goBackToTop()
                }
            }.launchIn(this)
    }
    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    InboxMvi.Effect.BackToTop -> goBackToTop()
                    InboxMvi.Effect.Success -> snackbarHostState.showSnackbar(successMessage)
                    is InboxMvi.Effect.Failure -> snackbarHostState.showSnackbar(errorMessage)
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = stringResource(CoreRes.string.section_title_inbox),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (isWidthSizeClassBelow(WindowWidthSizeClass.Expanded)) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerCoordinator.toggleDrawer()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.menu),
                                contentDescription = stringResource(CoreRes.string.action_open_side_menu),
                            )
                        }
                    }
                },
                actions = {
                    if (uiState.currentUserId != null) {
                        IconButton(
                            onClick = {
                                configureSelectedTypesDialogOpen = true
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.filter_list),
                                contentDescription = stringResource(CoreRes.string.action_filter),
                            )
                        }
                        IconButton(
                            enabled = uiState.notifications.isNotEmpty(),
                            onClick = {
                                confirmDismissAllDialogOpen = true
                            },
                        ) {
                            if (uiState.markAllAsReadLoading) {
                                CustomProgressIndicator(
                                    modifier = Modifier.size(IconSize.s),
                                )
                            } else {
                                Icon(
                                    imageVector = vectorResource(CoreRes.drawable.done_all),
                                    contentDescription = stringResource(
                                        CoreRes.string.action_dismiss_all_notifications,
                                    ),
                                )
                            }
                        }
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
            ) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
    ) { padding ->
        PullToRefreshBox(
            modifier =
            Modifier
                .padding(padding)
                .fillMaxWidth()
                .then(
                    if (connection != null && uiState.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(connection)
                    } else {
                        Modifier
                    },
                ).then(
                    if (connection != null && uiState.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
            isRefreshing = uiState.refreshing,
            onRefresh = {
                model.reduce(InboxMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                state = lazyListState,
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                if (uiState.initial) {
                    val placeholderCount = 5
                    items(placeholderCount) {
                        NotificationItemPlaceholder(modifier = Modifier.fillMaxWidth())
                    }
                }

                itemsIndexed(
                    items = uiState.notifications,
                    key = { _, notification -> "inbox-${notification.type}-${notification.id}" },
                ) { idx, notification ->
                    NotificationItem(
                        notification = notification,
                        blurNsfw = uiState.blurNsfw,
                        autoloadImages = uiState.autoloadImages,
                        maxBodyLines = uiState.maxBodyLines,
                        onOpenPost = { post ->
                            mainRouter.openPostDetail(post.original)
                            model.reduce(InboxMvi.Intent.MarkAsRead(notification))
                        },
                        onOpenUrl = { url, allowOpenInternal ->
                            if (allowOpenInternal) {
                                uriHandler.openUri(url)
                            } else {
                                uriHandler.openExternally(url)
                            }
                        },
                        onOpenUser = {
                            mainRouter.openUserDetail(it)
                            model.reduce(InboxMvi.Intent.MarkAsRead(notification))
                        },
                        onClickUserRelationship = { userId, nextAction ->
                            model.reduce(InboxMvi.Intent.MarkAsRead(notification))
                            when (nextAction) {
                                RelationshipStatusNextAction.AcceptRequest -> {
                                    mainRouter.openFollowRequests()
                                }

                                RelationshipStatusNextAction.ConfirmUnfollow -> {
                                    confirmUnfollowDialogUserId = userId
                                }

                                RelationshipStatusNextAction.ConfirmDeleteFollowRequest -> {
                                    confirmDeleteFollowRequestDialogUserId = userId
                                }

                                RelationshipStatusNextAction.Follow -> {
                                    model.reduce(InboxMvi.Intent.Follow(userId))
                                }

                                RelationshipStatusNextAction.Unfollow -> {
                                    model.reduce(InboxMvi.Intent.Unfollow(userId))
                                }
                            }
                        },
                        onRevokeQuote = { post ->
                            model.reduce(InboxMvi.Intent.RevokeQuote(post))
                        },
                    )

                    val canFetchMore = uiState.run { !initial && !loading && canFetchMore }
                    val isNearTheEnd = idx.isNearTheEnd(uiState.notifications)
                    if (isNearTheEnd && canFetchMore) {
                        model.reduce(InboxMvi.Intent.LoadNextPage)
                    }
                }

                val shouldShowLoader = uiState.run { loading && !refreshing && canFetchMore }
                if (shouldShowLoader) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ListLoadingIndicator()
                        }
                    }
                }

                val shouldShowEmptyMessage = uiState.run {
                    !initial && !loading && !refreshing && notifications.isEmpty()
                }
                if (shouldShowEmptyMessage) {
                    item {
                        Text(
                            modifier =
                            Modifier.fillMaxWidth().padding(
                                top = Spacing.m,
                                start = Spacing.m,
                                end = Spacing.m,
                            ),
                            text =
                            if (uiState.currentUserId != null) {
                                stringResource(CoreRes.string.message_empty_inbox)
                            } else {
                                stringResource(CoreRes.string.message_user_unlogged)
                            },
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(Spacing.xxxl))
                }
            }
        }
    }

    if (confirmUnfollowDialogUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_unfollow),
            onClose = { confirm ->
                val userId = confirmUnfollowDialogUserId.orEmpty()
                confirmUnfollowDialogUserId = null
                if (confirm && userId.isNotEmpty()) {
                    model.reduce(InboxMvi.Intent.Unfollow(userId))
                }
            },
        )
    }

    if (confirmDeleteFollowRequestDialogUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete_follow_request),
            onClose = { confirm ->
                val userId = confirmUnfollowDialogUserId.orEmpty()
                confirmDeleteFollowRequestDialogUserId = null
                if (confirm && userId.isNotEmpty()) {
                    model.reduce(InboxMvi.Intent.Unfollow(userId))
                }
            },
        )
    }

    if (configureSelectedTypesDialogOpen) {
        ConfigureNotificationTypeDialog(
            initialSelection = uiState.selectedNotificationTypes,
            availableTypes = NotificationType.ALL,
            onClose = { values ->
                configureSelectedTypesDialogOpen = false
                if (values != null) {
                    model.reduce(InboxMvi.Intent.ChangeSelectedNotificationTypes(values))
                }
            },
        )
    }

    if (confirmDismissAllDialogOpen) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_dismiss_all_notifications),
            body = stringResource(CoreRes.string.message_are_you_sure),
            onClose = { confirm ->
                confirmDismissAllDialogOpen = false
                if (confirm) {
                    model.reduce(InboxMvi.Intent.DismissAll)
                }
            },
        )
    }
}
