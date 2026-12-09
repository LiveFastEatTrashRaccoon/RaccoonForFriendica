package com.livefast.eattrash.raccoonforfriendica.feature.userlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.conditionalCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete_follow_request
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_export
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unfollow
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.extended_social_info_favorites
import com.livefast.eattrash.raccoonforfriendica.core.resources.extended_social_info_reblogs
import com.livefast.eattrash.raccoonforfriendica.core.resources.follower_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.following_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatusNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserListType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toUserListType
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun UserListScreen(
    type: Int,
    modifier: Modifier = Modifier,
    userId: String? = null,
    postId: String? = null,
    infoCount: Int? = null,
    enableExport: Boolean = false,
    otherInstance: String? = null,
) {
    val model: UserListMvi = assistedMetroViewModel<UserListViewModel>(
        extras = UserListViewModel.getExtras(
            type = type.toUserListType(),
            userId = userId,
            postId = postId,
        ),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val mainRouter = LocalUiDeps.current.mainRouter
    val fileSystemManager = LocalUiDeps.current.fileSystemManager
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val successMessage = stringResource(CoreRes.string.message_success)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    var confirmUnfollowDialogUserId by remember { mutableStateOf<String?>(null) }
    var confirmDeleteFollowRequestDialogUserId by remember { mutableStateOf<String?>(null) }
    var listContent by remember { mutableStateOf<String?>(null) }
    val isHomeInstance = otherInstance.isNullOrEmpty()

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
                    UserListMvi.Effect.BackToTop -> goBackToTop()

                    is UserListMvi.Effect.SaveList -> {
                        if (event.content.isEmpty()) {
                            snackbarHostState.showSnackbar(errorMessage)
                        } else {
                            listContent = event.content
                        }
                    }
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
                        text =
                        buildString {
                            when (type.toUserListType()) {
                                is UserListType.Follower -> {
                                    append(stringResource(CoreRes.string.follower_title))
                                    val handle = uiState.user?.handle.orEmpty()
                                    if (handle.isNotEmpty()) {
                                        append(" (")
                                        append(uiState.user?.handle.orEmpty())
                                        append(")")
                                    }
                                }

                                is UserListType.Following -> {
                                    append(stringResource(CoreRes.string.following_title))
                                    val handle = uiState.user?.handle.orEmpty()
                                    if (handle.isNotEmpty()) {
                                        append(" (")
                                        append(handle)
                                        append(")")
                                    }
                                }

                                is UserListType.UsersFavorite -> {
                                    val count = infoCount ?: 0
                                    if (count > 0) {
                                        append(
                                            pluralStringResource(
                                                CoreRes.plurals.extended_social_info_favorites,
                                                count,
                                                count,
                                            ),
                                        )
                                    }
                                }

                                is UserListType.UsersReblog -> {
                                    val count = infoCount ?: 0
                                    if (count > 0) {
                                        append(
                                            pluralStringResource(
                                                CoreRes.plurals.extended_social_info_reblogs,
                                                count,
                                                count,
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                actions = {
                    val options =
                        buildList {
                            if (enableExport) {
                                this +=
                                    CustomOptions.Export.toOption(
                                        label = stringResource(CoreRes.string.action_export),
                                    )
                            }
                        }
                    if (options.isNotEmpty()) {
                        Box {
                            var optionsOffset by remember { mutableStateOf(Offset.Zero) }
                            var optionsMenuOpen by remember { mutableStateOf(false) }
                            IconButton(
                                modifier =
                                Modifier.onGloballyPositioned {
                                    optionsOffset = it.positionInParent()
                                },
                                onClick = {
                                    optionsMenuOpen = true
                                },
                            ) {
                                Icon(
                                    imageVector = vectorResource(CoreRes.drawable.more_vert),
                                    contentDescription = stringResource(CoreRes.string.action_open_options),
                                )
                            }

                            CustomDropDown(
                                expanded = optionsMenuOpen,
                                onDismiss = {
                                    optionsMenuOpen = false
                                },
                                offset =
                                with(LocalDensity.current) {
                                    DpOffset(
                                        x = optionsOffset.x.toDp(),
                                        y = optionsOffset.y.toDp(),
                                    )
                                },
                            ) {
                                for (option in options) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(option.label)
                                        },
                                        onClick = {
                                            optionsMenuOpen = false
                                            when (option.id) {
                                                CustomOptions.Export -> {
                                                    model.reduce(UserListMvi.Intent.Export)
                                                }

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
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
                    if (uiState.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
            isRefreshing = uiState.refreshing,
            onRefresh = {
                model.reduce(UserListMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                state = lazyListState,
            ) {
                if (uiState.initial) {
                    val placeholderCount = 20
                    items(placeholderCount) {
                        UserItemPlaceholder(modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(Spacing.s))
                    }
                }

                val shouldShowEmptyList = uiState.run { !initial && !refreshing && !loading && users.isEmpty() }
                if (shouldShowEmptyList) {
                    item {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(top = Spacing.m),
                            text = stringResource(CoreRes.string.message_empty_list),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }

                itemsIndexed(
                    items = uiState.users,
                    key = { _, user -> "user-list-${user.id}" },
                ) { idx, user ->
                    UserItem(
                        user = user.let { u ->
                            u.copy(relationshipStatus = u.relationshipStatus.takeIf { isHomeInstance })
                        },
                        autoloadImages = uiState.autoloadImages,
                        onClick = {
                            mainRouter.openUserDetail(user = user, otherInstance = otherInstance)
                        },
                        onRelationshipClick = conditionalCallback(isHomeInstance) { nextAction ->
                            when (nextAction) {
                                RelationshipStatusNextAction.AcceptRequest -> {
                                    mainRouter.openFollowRequests()
                                }

                                RelationshipStatusNextAction.ConfirmUnfollow -> {
                                    confirmUnfollowDialogUserId = user.id
                                }

                                RelationshipStatusNextAction.ConfirmDeleteFollowRequest -> {
                                    confirmDeleteFollowRequestDialogUserId = user.id
                                }

                                RelationshipStatusNextAction.Follow -> {
                                    model.reduce(UserListMvi.Intent.Follow(user.id))
                                }

                                RelationshipStatusNextAction.Unfollow -> {
                                    model.reduce(UserListMvi.Intent.Unfollow(user.id))
                                }
                            }
                        },
                    )
                    Spacer(modifier = Modifier.height(Spacing.s))

                    val isNearTheEnd = idx.isNearTheEnd(uiState.users)
                    val canFetchMore = uiState.run { !initial && !loading && canFetchMore }
                    if (isNearTheEnd && canFetchMore) {
                        model.reduce(UserListMvi.Intent.LoadNextPage)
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

                item {
                    Spacer(modifier = Modifier.height(Spacing.xxxl))
                }
            }
        }
    }

    if (uiState.operationInProgress) {
        ProgressHud()
    }

    if (confirmUnfollowDialogUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_unfollow),
            onClose = { confirm ->
                val unfollowUserId = confirmUnfollowDialogUserId
                confirmUnfollowDialogUserId = null
                if (confirm && unfollowUserId != null) {
                    model.reduce(UserListMvi.Intent.Unfollow(unfollowUserId))
                }
            },
        )
    }

    if (confirmDeleteFollowRequestDialogUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete_follow_request),
            onClose = { confirm ->
                val deleteUserId = confirmDeleteFollowRequestDialogUserId
                confirmDeleteFollowRequestDialogUserId = null
                if (confirm && deleteUserId != null) {
                    model.reduce(UserListMvi.Intent.Unfollow(deleteUserId))
                }
            },
        )
    }

    listContent?.also { content ->
        fileSystemManager.writeToFile(
            mimeType = EXPORT_LIST_MIME_TYPE,
            name = EXPORT_LIST_FILE_NAME,
            data = content,
        ) { success ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (success) {
                        successMessage
                    } else {
                        errorMessage
                    },
                )
            }
            listContent = null
        }
    }
}

private sealed interface CustomOptions : OptionId.Custom {
    data object Export : CustomOptions
}

private const val EXPORT_LIST_MIME_TYPE = "text/plain"
private const val EXPORT_LIST_FILE_NAME = "user_list.txt"
