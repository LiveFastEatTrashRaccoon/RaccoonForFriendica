package com.livefast.eattrash.raccoonforfriendica.feature.circles.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_edit_members
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.add
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_circles_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassEqualOrAbove
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.canBeEdited
import com.livefast.eattrash.raccoonforfriendica.feature.circles.components.CircleHeader
import com.livefast.eattrash.raccoonforfriendica.feature.circles.components.CircleItem
import com.livefast.eattrash.raccoonforfriendica.feature.circles.components.CircleItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.feature.circles.edit.CircleEditorData
import com.livefast.eattrash.raccoonforfriendica.feature.circles.edit.CircleEditorDialog
import com.livefast.eattrash.raccoonforfriendica.feature.circles.edit.CircleEditorMvi
import com.livefast.eattrash.raccoonforfriendica.feature.circles.edit.CircleEditorViewModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun CirclesScreen(model: CirclesMvi, modifier: Modifier = Modifier, customOpenAction: ((String) -> Unit)? = null) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val fabNestedScrollConnection = LocalUiDeps.current.fabNestedScrollConnection
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val mainRouter = LocalUiDeps.current.mainRouter
    var confirmDeleteItemId by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val customOpenCallback by rememberUpdatedState(customOpenAction)
    var editorData by remember { mutableStateOf<CircleEditorData?>(null) }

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
                    CirclesMvi.Effect.Failure ->
                        snackbarHostState.showSnackbar(genericError)

                    is CirclesMvi.Effect.OpenUser ->
                        mainRouter.openUserDetail(event.user)

                    is CirclesMvi.Effect.OpenCircle ->
                        mainRouter.openCircleTimeline(event.circle)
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
                        text = stringResource(CoreRes.string.manage_circles_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState && isWidthSizeClassBelow(WindowWidthSizeClass.Expanded)) {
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
                actions = {
                    if (isWidthSizeClassEqualOrAbove(WindowWidthSizeClass.Expanded)) {
                        IconButton(
                            shape = MaterialTheme.shapes.small,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(),
                            onClick = {
                                editorData = CircleEditorData()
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
        floatingActionButton =
        {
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
                            editorData = CircleEditorData()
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
                model.reduce(CirclesMvi.Intent.Refresh)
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
                    key = { item ->
                        when (item) {
                            is CircleListItem.Circle -> "circles-${item.circle.id}"
                            is CircleListItem.Header -> "circles-${item.type}"
                        }
                    },
                ) { item ->
                    when (item) {
                        is CircleListItem.Header ->
                            CircleHeader(
                                modifier = Modifier.padding(bottom = Spacing.xs),
                                type = item.type,
                            )

                        is CircleListItem.Circle -> {
                            CircleItem(
                                modifier = Modifier.padding(bottom = Spacing.s),
                                circle = item.circle,
                                onClick = {
                                    model.reduce(CirclesMvi.Intent.OpenDetail(item.circle))
                                },
                                options =
                                buildList {
                                    if (item.circle.canBeEdited) {
                                        this += OptionId.Edit.toOption()
                                        this += OptionId.Delete.toOption()
                                        this +=
                                            CustomOptions.EditMembers.toOption(
                                                label = stringResource(CoreRes.string.action_edit_members),
                                            )
                                    }
                                },
                                onSelectOption = { optionId ->
                                    when (optionId) {
                                        OptionId.Edit -> {
                                            editorData = CircleEditorData(
                                                id = item.circle.id,
                                                title = item.circle.name,
                                                replyPolicy = item.circle.replyPolicy,
                                                exclusive = item.circle.exclusive,
                                            )
                                        }

                                        CustomOptions.EditMembers -> {
                                            if (customOpenCallback != null) {
                                                customOpenCallback?.invoke(item.circle.id)
                                            } else {
                                                mainRouter.openCircleEditMembers(item.circle.id)
                                            }
                                        }

                                        OptionId.Delete -> confirmDeleteItemId = item.circle.id

                                        else -> Unit
                                    }
                                },
                            )
                        }
                    }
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

                val shouldShowEmptyMessage = uiState.run { !initial && !refreshing && !loading && items.isEmpty() }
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

    if (uiState.operationInProgress) {
        ProgressHud()
    }

    if (confirmDeleteItemId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete),
            onClose = { confirm ->
                val itemId = confirmDeleteItemId
                confirmDeleteItemId = null
                if (confirm && itemId != null) {
                    model.reduce(CirclesMvi.Intent.Delete(itemId))
                }
            },
        )
    }

    if (editorData != null) {
        val viewModelStoreOwner = rememberViewModelStoreOwner()
        val editorModel: CircleEditorMvi = assistedMetroViewModel<CircleEditorViewModel>(
            viewModelStoreOwner = viewModelStoreOwner,
            extras = CircleEditorViewModel.getExtras(
                data = editorData as CircleEditorData,
            ),
        )
        val dialogUiState by editorModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(editorModel) {
            editorModel.effects.onEach { effect ->
                when (effect) {
                    is CircleEditorMvi.Effect.Success -> {
                        editorData = null
                        model.reduce(CirclesMvi.Intent.Upsert(effect.circle))
                    }

                    CircleEditorMvi.Effect.Failure -> {
                        snackbarHostState.showSnackbar(genericError)
                    }
                }
            }.launchIn(this)
        }

        CircleEditorDialog(
            data = dialogUiState.data,
            onDataChange = { newData ->
                editorModel.reduce(CircleEditorMvi.Intent.UpdateData(newData))
            },
            onClose = { success ->
                if (success) {
                    editorModel.reduce(CircleEditorMvi.Intent.Submit)
                } else {
                    editorData = null
                }
            },
        )
    }
}

sealed interface CustomOptions : OptionId.Custom {
    data object EditMembers : CustomOptions
}
