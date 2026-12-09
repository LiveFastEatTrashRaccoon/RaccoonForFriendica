package com.livefast.eattrash.raccoonforfriendica.feature.circles.manage

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.conditionalCallback
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_manage_circles
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.CircleType
import com.livefast.eattrash.raccoonforfriendica.feature.circles.components.CircleItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.feature.circles.components.ManageCircleItem
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ManageUserCirclesScreen(userId: String, modifier: Modifier = Modifier) {
    val model: ManageUserCirclesMvi = assistedMetroViewModel<ManageUserCirclesViewModel>(
        extras = ManageUserCirclesViewModel.getExtras(userId = userId),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var confirmAddItemId by remember { mutableStateOf<String?>(null) }
    var confirmRemoveItemId by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val genericError = stringResource(CoreRes.string.message_generic_error)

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
                    ManageUserCirclesMvi.Effect.Error ->
                        snackbarHostState.showSnackbar(genericError)
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier,
        topBar =
        {
            TopAppBar(
                modifier = Modifier.clickableWithoutFocus { scope.launch { goBackToTop() } },
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = stringResource(CoreRes.string.action_manage_circles),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                navigationCoordinator.pop()
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.arrow_back),
                                contentDescription = stringResource(CoreRes.string.action_go_back),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost =
        {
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
            modifier = Modifier.padding(padding).fillMaxWidth(),
            isRefreshing = uiState.refreshing,
            onRefresh = {
                model.reduce(ManageUserCirclesMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                state = lazyListState,
            ) {
                if (uiState.initial) {
                    val placeholderCount = 20
                    items(placeholderCount) {
                        CircleItemPlaceholder(modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(Spacing.s))
                    }
                }
                items(
                    items = uiState.items,
                    key = { item -> "manage-user-circles-${item.circle.id}" },
                ) { item ->
                    ManageCircleItem(
                        modifier = Modifier.padding(bottom = Spacing.s),
                        circle = item.circle,
                        belonging = item.belonging,
                        pending = item.pending,
                        onToggleBelonging = conditionalCallback(
                            item.circle.type == CircleType.UserDefined,
                        ) { newValue ->
                            if (newValue) {
                                confirmAddItemId = item.circle.id
                            } else {
                                confirmRemoveItemId = item.circle.id
                            }
                        },
                    )
                }

                if (!uiState.initial &&
                    !uiState.refreshing &&
                    uiState.items.isEmpty()
                ) {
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

        if (confirmAddItemId != null) {
            CustomConfirmDialog(
                title = stringResource(CoreRes.string.action_add),
                onClose = { confirm ->
                    val itemId = confirmAddItemId
                    confirmAddItemId = null
                    if (confirm && itemId != null) {
                        model.reduce(ManageUserCirclesMvi.Intent.Add(circleId = itemId))
                    }
                },
            )
        }

        if (confirmRemoveItemId != null) {
            CustomConfirmDialog(
                title = stringResource(CoreRes.string.action_remove),
                onClose = { confirm ->
                    val itemId = confirmRemoveItemId
                    confirmRemoveItemId = null
                    if (confirm && itemId != null) {
                        model.reduce(ManageUserCirclesMvi.Intent.Remove(circleId = itemId))
                    }
                },
            )
        }
    }
}
