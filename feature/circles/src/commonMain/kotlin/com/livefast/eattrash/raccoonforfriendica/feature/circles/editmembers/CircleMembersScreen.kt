package com.livefast.eattrash.raccoonforfriendica.feature.circles.editmembers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.add
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassEqualOrAbove
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.feature.circles.adduser.CircleAddUserDialog
import com.livefast.eattrash.raccoonforfriendica.feature.circles.adduser.CircleAddUserMvi
import com.livefast.eattrash.raccoonforfriendica.feature.circles.adduser.CircleAddUserViewModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun CircleMembersScreen(circleId: String, modifier: Modifier = Modifier, customBackAction: (() -> Unit)? = null) {
    val model: CircleMembersMvi = assistedMetroViewModel<CircleMembersViewModel>(
        extras = CircleMembersViewModel.getExtras(circleId),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val fabNestedScrollConnection = LocalUiDeps.current.fabNestedScrollConnection
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val mainRouter = LocalUiDeps.current.mainRouter
    val genericError = stringResource(CoreRes.string.message_generic_error)
    var confirmRemoveUserId by remember { mutableStateOf<String?>(null) }
    val customBackCallback by rememberUpdatedState(customBackAction)
    var addUsersDialogOpened by remember { mutableStateOf(false) }

    suspend fun goBackToTop() {
        safeCallSuspend {
            lazyListState.scrollToItem(0)
            topAppBarState.heightOffset = 0f
            topAppBarState.contentOffset = 0f
        }
    }

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    CircleMembersMvi.Effect.Failure ->
                        snackbarHostState.showSnackbar(genericError)
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                modifier = Modifier.clickableWithoutFocus { scope.launch { goBackToTop() } },
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = uiState.circle?.name.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                if (customBackCallback != null) {
                                    customBackCallback?.invoke()
                                } else {
                                    navigationCoordinator.pop()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.arrow_back),
                                contentDescription = stringResource(CoreRes.string.action_go_back),
                            )
                        }
                    }
                },
                actions = {
                    if (isWidthSizeClassEqualOrAbove(WindowWidthSizeClass.Expanded)) {
                        IconButton(
                            shape = MaterialTheme.shapes.small,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(),
                            onClick = {
                                addUsersDialogOpened = true
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.add),
                                contentDescription = stringResource(CoreRes.string.action_add_new),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (isWidthSizeClassBelow(WindowWidthSizeClass.Expanded)) {
                AnimatedVisibility(
                    visible = isFabVisible,
                    enter =
                    slideInVertically(
                        initialOffsetY = { it * 2 },
                    ),
                    exit =
                    slideOutVertically(
                        targetOffsetY = { it * 2 },
                    ),
                ) {
                    FloatingActionButton(
                        onClick = {
                            addUsersDialogOpened = true
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.add),
                            contentDescription = stringResource(CoreRes.string.action_add_new),
                        )
                    }
                }
            }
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
                .nestedScroll(fabNestedScrollConnection)
                .then(
                    if (uiState.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
            isRefreshing = uiState.refreshing,
            onRefresh = {
                model.reduce(CircleMembersMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                state = lazyListState,
            ) {
                if (uiState.initial) {
                    val placeholderCount = 20
                    items(placeholderCount) {
                        UserItemPlaceholder(
                            modifier = Modifier.fillMaxWidth(),
                            withRelationshipButton = false,
                        )
                        Spacer(modifier = Modifier.height(Spacing.s))
                    }
                }

                itemsIndexed(
                    items = uiState.users,
                    key = { _, user -> "circle-detail-${user.id}" },
                ) { _, user ->
                    UserItem(
                        user = user,
                        autoloadImages = uiState.autoloadImages,
                        onClick = {
                            mainRouter.openUserDetail(user)
                        },
                        options =
                        buildList {
                            this += OptionId.Delete.toOption()
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Delete -> confirmRemoveUserId = user.id
                                else -> Unit
                            }
                        },
                    )
                    Spacer(modifier = Modifier.height(Spacing.s))
                }

                val shouldShowLoader = uiState.run { loading && !refreshing }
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

                val shouldShowEmptyMessage = uiState.run { !initial && !refreshing && !loading && users.isEmpty() }
                if (shouldShowEmptyMessage) {
                    item {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(top = Spacing.m),
                            text = stringResource(CoreRes.string.message_empty_list),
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

    if (confirmRemoveUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete),
            onClose = { confirm ->
                val userId = confirmRemoveUserId
                confirmRemoveUserId = null
                if (confirm && userId != null) {
                    model.reduce(CircleMembersMvi.Intent.Remove(userId))
                }
            },
        )
    }

    if (addUsersDialogOpened) {
        val viewModelStoreOwner = rememberViewModelStoreOwner()
        val addUsersViewModel: CircleAddUserMvi = assistedMetroViewModel<CircleAddUserViewModel>(
            viewModelStoreOwner = viewModelStoreOwner,
            extras = CircleAddUserViewModel.getExtras(
                // exclude members of the current circle
                userIdsToExclude = uiState.users.map { user -> user.id },
            ),
        )
        val dialogUiState by addUsersViewModel.uiState.collectAsStateWithLifecycle()

        CircleAddUserDialog(
            users = dialogUiState.users,
            autoloadImages = uiState.autoloadImages,
            loading = dialogUiState.loading,
            canFetchMore = dialogUiState.canFetchMore,
            onLoadMore = {
                addUsersViewModel.reduce(CircleAddUserMvi.Intent.LoadNextPage)
            },
            onSearch = {
                addUsersViewModel.reduce(CircleAddUserMvi.Intent.SetQuery(text = it))
            },
            onClose = { values ->
                addUsersDialogOpened = false
                if (values != null) {
                    model.reduce(CircleMembersMvi.Intent.Add(values))
                }
            },
        )
    }
}
