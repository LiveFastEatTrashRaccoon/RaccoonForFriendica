package com.livefast.eattrash.raccoonforfriendica.feature.manageblocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.DpOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Dimensions
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.EditTextualInfoDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SectionSelector
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.GenericListItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_change_rate_limit
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unblock
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unmute
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_selected
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_blocks_section_stop_words
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.core.resources.radio_button_checked
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_blocked_and_muted
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_option_unlimited
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.feature.manageblocks.data.ManageBlocksItem
import com.livefast.eattrash.raccoonforfriendica.feature.manageblocks.data.ManageBlocksSection
import com.livefast.eattrash.raccoonforfriendica.feature.manageblocks.data.safeKey
import com.livefast.eattrash.raccoonforfriendica.feature.manageblocks.data.toReadableName
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageBlocksScreen(
    modifier: Modifier = Modifier,
    model: ManageBlocksMvi = metroViewModel<ManageBlocksViewModel>(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val mainRouter = LocalUiDeps.current.mainRouter
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmUnmuteUserId by remember { mutableStateOf<String?>(null) }
    var confirmUnblockUserId by remember { mutableStateOf<String?>(null) }
    var changeRateLimitUser by remember { mutableStateOf<UserModel?>(null) }
    var addStopWordDialogOpen by remember { mutableStateOf(false) }
    var confirmDeleteStopWord by remember { mutableStateOf<String?>(null) }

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
                    ManageBlocksMvi.Effect.BackToTop -> goBackToTop()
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
                        text = stringResource(CoreRes.string.settings_item_blocked_and_muted),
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
                    if (uiState.section == ManageBlocksSection.StopWords) {
                        val options =
                            buildList {
                                this += OptionId.Add.toOption()
                            }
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
                                                OptionId.Add -> addStopWordDialogOpen = true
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
                model.reduce(ManageBlocksMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                state = lazyListState,
            ) {
                stickyHeader {
                    val sections =
                        listOf(
                            ManageBlocksSection.Muted,
                            ManageBlocksSection.Blocked,
                            ManageBlocksSection.Limited,
                            ManageBlocksSection.StopWords,
                        )
                    SectionSelector(
                        modifier =
                        Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .padding(
                                top = Dimensions.maxTopBarInset * topAppBarState.collapsedFraction,
                                bottom = Spacing.s,
                            ),
                        titles = sections.map { t -> t.toReadableName() },
                        currentSection = sections.indexOf(uiState.section),
                        onSelectSection = { idx ->
                            model.reduce(ManageBlocksMvi.Intent.ChangeSection(sections[idx]))
                        },
                    )
                }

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

                itemsIndexed(
                    items = uiState.items,
                    key = { _, item -> "manage-blocks-${item.safeKey}" },
                ) { idx, item ->
                    when (item) {
                        is ManageBlocksItem.StopWord ->
                            GenericListItem(
                                title = item.word,
                                options =
                                buildList {
                                    this += OptionId.Delete.toOption()
                                },
                                onSelectOption = { optionId ->
                                    when (optionId) {
                                        OptionId.Delete -> confirmDeleteStopWord = item.word
                                        else -> Unit
                                    }
                                },
                            )

                        is ManageBlocksItem.User ->
                            UserItem(
                                user = item.user,
                                autoloadImages = uiState.autoloadImages,
                                withSubtitle = uiState.section != ManageBlocksSection.Limited,
                                onClick = {
                                    mainRouter.openUserDetail(item.user)
                                },
                                options =
                                buildList {
                                    when (uiState.section) {
                                        ManageBlocksSection.Muted -> {
                                            this += OptionId.Unmute.toOption()
                                        }

                                        ManageBlocksSection.Blocked -> {
                                            this += OptionId.Unblock.toOption()
                                        }

                                        ManageBlocksSection.Limited -> {
                                            this += OptionId.Edit.toOption()
                                        }

                                        else -> Unit
                                    }
                                },
                                onSelectOption = { optionId ->
                                    when (optionId) {
                                        OptionId.Unmute -> confirmUnmuteUserId = item.user.id
                                        OptionId.Unblock -> confirmUnblockUserId = item.user.id
                                        OptionId.Edit -> changeRateLimitUser = item.user
                                        else -> Unit
                                    }
                                },
                            )
                    }

                    val canFetchMore = uiState.run { !initial && !loading && canFetchMore }
                    val isNearTheEnd = idx.isNearTheEnd(uiState.items)
                    if (isNearTheEnd && canFetchMore) {
                        model.reduce(ManageBlocksMvi.Intent.LoadNextPage)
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

    if (confirmUnmuteUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_unmute),
            onClose = { confirm ->
                val userId = confirmUnmuteUserId
                confirmUnmuteUserId = null
                if (confirm && userId != null) {
                    model.reduce(ManageBlocksMvi.Intent.ToggleMute(userId))
                }
            },
        )
    }

    if (confirmUnblockUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_unblock),
            onClose = { confirm ->
                val userId = confirmUnblockUserId
                confirmUnblockUserId = null
                if (confirm && userId != null) {
                    model.reduce(ManageBlocksMvi.Intent.ToggleBlock(userId))
                }
            },
        )
    }

    if (changeRateLimitUser != null) {
        val availableRates =
            listOf(
                0.1,
                0.25,
                0.5,
                1.0,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.action_change_rate_limit),
            items =
            availableRates.map { rate ->
                CustomModalBottomSheetItem(
                    label =
                    if (rate < 1.0) {
                        "${rate * 100} %"
                    } else {
                        stringResource(CoreRes.string.settings_option_unlimited)
                    },
                    trailingContent = {
                        val selected = rate == changeRateLimitUser?.username?.toDoubleOrNull()
                        if (selected) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.radio_button_checked),
                                contentDescription = stringResource(CoreRes.string.item_selected),
                            )
                        }
                    },
                )
            },
            onSelect = { index ->
                val user = changeRateLimitUser
                changeRateLimitUser = null
                if (user != null && index != null) {
                    val newRate = availableRates[index]
                    model.reduce(
                        ManageBlocksMvi.Intent.SetRateLimit(
                            handle = user.handle.orEmpty(),
                            rate = newRate,
                        ),
                    )
                }
            },
        )
    }

    if (addStopWordDialogOpen) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.action_add_new),
            label = stringResource(CoreRes.string.manage_blocks_section_stop_words),
            value = "",
            singleLine = true,
            onClose = { newValue ->
                if (newValue != null) {
                    model.reduce(
                        ManageBlocksMvi.Intent.AddStopWord(newValue),
                    )
                }
                addStopWordDialogOpen = false
            },
        )
    }

    if (confirmDeleteStopWord != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete),
            onClose = { confirm ->
                val word = confirmDeleteStopWord
                confirmDeleteStopWord = null
                if (confirm && word != null) {
                    model.reduce(ManageBlocksMvi.Intent.RemoveStopWord(word))
                }
            },
        )
    }
}
