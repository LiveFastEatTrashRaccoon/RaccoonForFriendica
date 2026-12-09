package com.livefast.eattrash.raccoonforfriendica.feature.userdetail.classic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Dimensions
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SectionSelector
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.ConfirmMuteUserBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.GenericPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.Option
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PollVoteErrorDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PostDetailDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineDivider
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserFields
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserHeader
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserSection
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.conditionalCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toReadableName
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_age
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_block
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_cancel_edit_personal_note
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_change_rate_limit
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_copy_to_clipboard
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete_follow_request
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_edit_personal_note
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_manage_circles
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_mute_notifications
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_reply
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_shortcut
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_switch_to_forum_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_translate_to
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unfollow
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.experimental
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_selected
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_are_you_sure_reblog
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.core.resources.radio_button_checked
import com.livefast.eattrash.raccoonforfriendica.core.resources.reply
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_option_unlimited
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassEqualOrAbove
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getDurationFromDateToNow
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.prettifyDate
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.core.utils.nodeName
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.FieldModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationStatusNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatusNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.isOldPost
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.nodeName
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.original
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.safeKey
import com.livefast.eattrash.raccoonforfriendica.domain.urlhandler.openExternally
import com.livefast.eattrash.raccoonforfriendica.feature.userdetail.components.UserNoteField
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(id: String, modifier: Modifier = Modifier, otherInstance: String? = null) {
    val model: UserDetailMvi = assistedMetroViewModel<UserDetailViewModel>(
        extras = UserDetailViewModel.getExtras(id),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val mainRouter = LocalUiDeps.current.mainRouter
    val lazyListState = rememberLazyListState()
    val fabNestedScrollConnection = LocalUiDeps.current.fabNestedScrollConnection
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val shareHelper = LocalUiDeps.current.shareHelper
    val stickyHeaderTopOffset by animateDpAsState(
        if (lazyListState.firstVisibleItemIndex >= 2) {
            Dimensions.maxTopBarInset * topAppBarState.collapsedFraction
        } else {
            0.dp
        },
    )
    val copyToClipboardSuccess = stringResource(CoreRes.string.action_copy_to_clipboard)
    val clipboardHelper = LocalUiDeps.current.getClipboardHelper(LocalClipboard.current)
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val focusManager = LocalFocusManager.current
    var confirmUnfollowDialogOpen by remember { mutableStateOf(false) }
    var confirmDeleteFollowRequestDialogOpen by remember { mutableStateOf(false) }
    var confirmMuteNotificationsDialogOpen by remember { mutableStateOf(false) }
    var pollErrorDialogOpened by remember { mutableStateOf(false) }
    var confirmMuteUserDialogOpen by remember { mutableStateOf(false) }
    var confirmBlockUserDialogOpen by remember { mutableStateOf(false) }
    var confirmReblogPost by remember { mutableStateOf<PostModel?>(null) }
    var seeDetailsPost by remember { mutableStateOf<PostModel?>(null) }
    var changeRateLimitBottomSheetOpen by remember { mutableStateOf(false) }
    val isHomeInstance = otherInstance.isNullOrEmpty()

    val accountAgeLabel = stringResource(CoreRes.string.account_age)
    val creationDate = uiState.user?.created?.prettifyDate()
    val fields =
        remember(creationDate, uiState.user?.fields, accountAgeLabel) {
            buildList {
                if (creationDate != null) {
                    add(
                        FieldModel(
                            key = accountAgeLabel,
                            value = creationDate,
                        ),
                    )
                }
                addAll(uiState.user?.fields.orEmpty())
            }
        }

    suspend fun goBackToTop() {
        safeCallSuspend {
            if (lazyListState.firstVisibleItemIndex > 0) {
                if (uiState.posts.isEmpty()) {
                    lazyListState.scrollToItem(1)
                } else {
                    lazyListState.scrollToItem(2)
                }
            } else {
                lazyListState.scrollToItem(0)
                topAppBarState.heightOffset = 0f
                topAppBarState.contentOffset = 0f
            }
        }
    }

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    UserDetailMvi.Effect.BackToTop -> goBackToTop()

                    UserDetailMvi.Effect.PollVoteFailure -> pollErrorDialogOpened = true

                    UserDetailMvi.Effect.Failure ->
                        snackbarHostState.showSnackbar(genericError)

                    is UserDetailMvi.Effect.TriggerCopy -> {
                        clipboardHelper.setText(event.text)
                        snackbarHostState.showSnackbar(copyToClipboardSuccess)
                    }

                    is UserDetailMvi.Effect.OpenDetail -> {
                        mainRouter.openPostDetail(
                            post = event.post,
                            swipeNavigationEnabled = true,
                            otherInstance = otherInstance,
                        )
                    }

                    is UserDetailMvi.Effect.OpenUrl -> uriHandler.openExternally(event.url)
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier.safeImePadding(),
        topBar = {
            TopAppBar(
                modifier = Modifier.clickableWithoutFocus { scope.launch { goBackToTop() } },
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = uiState.user?.handle.orEmpty(),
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
                            uiState.user?.also { user ->
                                if (!user.url.isNullOrEmpty()) {
                                    this += OptionId.Share.toOption()
                                }
                                if (uiState.currentUserId != null && isHomeInstance) {
                                    if (user.muted) {
                                        this += OptionId.Unmute.toOption()
                                    } else {
                                        this += OptionId.Mute.toOption()
                                    }
                                    if (user.blocked) {
                                        this += OptionId.Unblock.toOption()
                                    } else {
                                        this += OptionId.Block.toOption()
                                    }
                                    this +=
                                        CustomOptions.ChangeRateLimit.toOption(
                                            label = stringResource(CoreRes.string.action_change_rate_limit),
                                        )

                                    this += OptionId.ReportUser.toOption()
                                    this +=
                                        Option(
                                            id = OptionId.Edit,
                                            label =
                                            if (uiState.personalNoteEditEnabled) {
                                                stringResource(CoreRes.string.action_cancel_edit_personal_note)
                                            } else {
                                                stringResource(CoreRes.string.action_edit_personal_note)
                                            },
                                        )

                                    this += CustomOptions.ManageCircles.toOption(
                                        label = stringResource(CoreRes.string.action_manage_circles),
                                    )
                                }
                                if (user.group) {
                                    this +=
                                        CustomOptions.SwitchToForumMode.toOption(
                                            label = stringResource(CoreRes.string.action_switch_to_forum_mode),
                                        )
                                }
                                val nodeName = user.handle.nodeName
                                if (nodeName != null && nodeName != uiState.currentNode) {
                                    this +=
                                        OptionId.AddShortcut.toOption(
                                            stringResource(CoreRes.string.action_shortcut, nodeName),
                                        )
                                }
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
                                    modifier = Modifier.size(IconSize.s),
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
                                                OptionId.Share ->
                                                    shareHelper.share(uiState.user?.url.orEmpty())

                                                OptionId.Mute ->
                                                    confirmMuteUserDialogOpen = true

                                                OptionId.Unmute ->
                                                    model.reduce(
                                                        UserDetailMvi.Intent.ToggleMute(
                                                            muted = false,
                                                        ),
                                                    )

                                                OptionId.Block ->
                                                    confirmBlockUserDialogOpen = true

                                                OptionId.Unblock ->
                                                    model.reduce(
                                                        UserDetailMvi.Intent.ToggleBlock(
                                                            blocked = false,
                                                        ),
                                                    )

                                                OptionId.Edit ->
                                                    model.reduce(
                                                        UserDetailMvi.Intent.TogglePersonalNoteEditMode,
                                                    )

                                                CustomOptions.ManageCircles ->
                                                    uiState.user?.also { user ->
                                                        mainRouter.openManageCircles(user)
                                                    }

                                                OptionId.ReportUser ->
                                                    uiState.user?.also { userToReport ->
                                                        mainRouter.openCreateReport(user = userToReport)
                                                    }

                                                CustomOptions.SwitchToForumMode -> {
                                                    uiState.user?.also { user ->
                                                        mainRouter.switchUserDetailToForumMode(
                                                            user = user,
                                                            otherInstance = otherInstance,
                                                        )
                                                    }
                                                }

                                                CustomOptions.ChangeRateLimit -> {
                                                    changeRateLimitBottomSheetOpen = true
                                                }

                                                OptionId.AddShortcut ->
                                                    model.reduce(
                                                        UserDetailMvi.Intent.AddInstanceShortcut(
                                                            uiState.user
                                                                ?.handle
                                                                ?.nodeName
                                                                .orEmpty(),
                                                        ),
                                                    )

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (isWidthSizeClassEqualOrAbove(WindowWidthSizeClass.Expanded) && uiState.currentUserId != null) {
                        IconButton(
                            shape = MaterialTheme.shapes.small,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(),
                            onClick = {
                                mainRouter.openComposer(
                                    inReplyToUser = uiState.user,
                                )
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.reply),
                                contentDescription = stringResource(CoreRes.string.action_reply),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (isWidthSizeClassBelow(WindowWidthSizeClass.Expanded) && uiState.currentUserId != null) {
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
                            mainRouter.openComposer(
                                inReplyToUser = uiState.user,
                            )
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.reply),
                            contentDescription = stringResource(CoreRes.string.action_reply),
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
                model.reduce(UserDetailMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                state = lazyListState,
            ) {
                if (uiState.user != null) {
                    item {
                        UserHeader(
                            user = uiState.user?.let { u ->
                                u.copy(relationshipStatus = u.relationshipStatus.takeIf { isHomeInstance })
                            },
                            autoloadImages = uiState.autoloadImages,
                            onOpenUrl = { url, allowOpenInternal ->
                                if (allowOpenInternal) {
                                    uriHandler.openUri(url)
                                } else {
                                    uriHandler.openExternally(url)
                                }
                            },
                            onOpenImage = { url ->
                                mainRouter.openImageDetail(url)
                            },
                            onRelationshipClick = conditionalCallback(isHomeInstance) { nextAction ->
                                when (nextAction) {
                                    RelationshipStatusNextAction.AcceptRequest -> {
                                        mainRouter.openFollowRequests()
                                    }

                                    RelationshipStatusNextAction.ConfirmUnfollow -> {
                                        confirmUnfollowDialogOpen = true
                                    }

                                    RelationshipStatusNextAction.ConfirmDeleteFollowRequest -> {
                                        confirmDeleteFollowRequestDialogOpen = true
                                    }

                                    RelationshipStatusNextAction.Follow -> {
                                        model.reduce(UserDetailMvi.Intent.Follow)
                                    }

                                    RelationshipStatusNextAction.Unfollow -> {
                                        model.reduce(UserDetailMvi.Intent.Unfollow)
                                    }
                                }
                            },
                            onNotificationsClick = { nextAction ->
                                when (nextAction) {
                                    NotificationStatusNextAction.Disable -> {
                                        confirmMuteNotificationsDialogOpen = true
                                    }

                                    NotificationStatusNextAction.Enable -> {
                                        model.reduce(UserDetailMvi.Intent.EnableNotifications)
                                    }
                                }
                            },
                            onOpenFollowers = {
                                uiState.user?.also { user ->
                                    mainRouter.openFollowers(user = user, otherInstance = otherInstance)
                                }
                            },
                            onOpenFollowing = {
                                uiState.user?.also { user ->
                                    mainRouter.openFollowing(user = user, otherInstance = otherInstance)
                                }
                            },
                        )
                    }
                } else {
                    item {
                        GenericPlaceholder(modifier = Modifier.fillMaxWidth().aspectRatio(16 / 9f))
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(Spacing.xs))
                }

                val note = uiState.personalNote.orEmpty()
                if (note.isNotEmpty() || uiState.personalNoteEditEnabled) {
                    item {
                        UserNoteField(
                            modifier =
                            Modifier.fillMaxWidth().padding(
                                top = Spacing.s,
                                bottom = Spacing.s,
                                start = Spacing.xs,
                                end = Spacing.xs,
                            ),
                            editEnabled = uiState.personalNoteEditEnabled,
                            note = note,
                            onChangeNote = {
                                model.reduce(UserDetailMvi.Intent.SetPersonalNote(it))
                            },
                            onSave = {
                                focusManager.clearFocus()
                                model.reduce(UserDetailMvi.Intent.SubmitPersonalNote)
                            },
                        )
                    }
                }

                if (fields.isNotEmpty()) {
                    item {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = Spacing.s),
                        )
                        UserFields(
                            fields = fields,
                            autoloadImages = uiState.autoloadImages,
                            onOpenUrl = { url, allowOpenInternal ->
                                if (allowOpenInternal) {
                                    uriHandler.openUri(url)
                                } else {
                                    uriHandler.openExternally(url)
                                }
                            },
                        )
                    }
                }

                stickyHeader {
                    val titles =
                        listOf(
                            UserSection.Posts,
                            UserSection.All,
                            UserSection.Pinned,
                            UserSection.Media,
                        )
                    SectionSelector(
                        modifier =
                        Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .padding(
                                top = stickyHeaderTopOffset,
                                bottom = Spacing.s,
                            ),
                        titles = titles.map { t -> t.toReadableName() },
                        scrollable = true,
                        currentSection = titles.indexOf(uiState.section),
                        onSelectSection = { idx ->
                            model.reduce(UserDetailMvi.Intent.ChangeSection(titles[idx]))
                        },
                    )
                }

                if (uiState.initial) {
                    val placeholderCount = 5
                    items(placeholderCount) { idx ->
                        TimelineItemPlaceholder(modifier = Modifier.fillMaxWidth())
                        if (idx < placeholderCount - 1) {
                            TimelineDivider(layout = uiState.layout)
                        }
                    }
                }

                itemsIndexed(
                    items = uiState.posts,
                    key = { _, post -> "user-detail-${post.safeKey}" },
                ) { idx, post ->
                    TimelineItem(
                        post = post,
                        layout = uiState.layout,
                        blurNsfw = uiState.blurNsfw,
                        autoloadImages = uiState.autoloadImages,
                        maxBodyLines = uiState.maxBodyLines,
                        pollEnabled = isHomeInstance,
                        onClick = { p ->
                            model.reduce(UserDetailMvi.Intent.WillOpenDetail(p))
                        },
                        onOpenUrl = { url, allowOpenInternal ->
                            if (allowOpenInternal) {
                                uriHandler.openUri(url)
                            } else {
                                uriHandler.openExternally(url)
                            }
                        },
                        onOpenUser = { user ->
                            if (user.id != uiState.user?.id) {
                                mainRouter.openUserDetail(user)
                            }
                        },
                        onOpenImage = { urls, imageIdx, videoIndices ->
                            mainRouter.openImageDetail(
                                urls = urls,
                                initialIndex = imageIdx,
                                videoIndices = videoIndices,
                            )
                        },
                        onReblog = conditionalCallback(
                            post.original.actionPermissions.canReblog && isHomeInstance,
                        ) { p ->
                            val timeSinceCreation =
                                p.created?.run {
                                    getDurationFromDateToNow(this)
                                } ?: Duration.ZERO
                            when {
                                !p.reblogged && timeSinceCreation.isOldPost ->
                                    confirmReblogPost = p

                                else ->
                                    model.reduce(
                                        UserDetailMvi.Intent.ToggleReblog(p),
                                    )
                            }
                        },
                        onBookmark = conditionalCallback(
                            post.original.actionPermissions.canBookmark && isHomeInstance,
                        ) { p ->
                            model.reduce(UserDetailMvi.Intent.ToggleBookmark(p))
                        },
                        onFavorite = conditionalCallback(
                            post.original.actionPermissions.canFavorite && isHomeInstance,
                        ) { p ->
                            model.reduce(UserDetailMvi.Intent.ToggleFavorite(p))
                        },
                        onDislike = conditionalCallback(
                            post.original.actionPermissions.canDislike && isHomeInstance,
                        ) { p ->
                            model.reduce(UserDetailMvi.Intent.ToggleDislike(p))
                        },
                        onReply = conditionalCallback(
                            post.original.actionPermissions.canReply && isHomeInstance,
                        ) { p ->
                            mainRouter.openComposer(
                                inReplyTo = p,
                                inReplyToUser = p.creator,
                            )
                        },
                        onPollVote = uiState.currentUserId?.let {
                            { p, choices ->
                                model.reduce(
                                    UserDetailMvi.Intent.SubmitPollVote(
                                        post = p,
                                        choices = choices,
                                    ),
                                )
                            }
                        },
                        onShowOriginal = {
                            model.reduce(
                                UserDetailMvi.Intent.ToggleTranslation(post.original),
                            )
                        },
                        onOpenQuote = { p ->
                            mainRouter.openPostDetail(p)
                        },
                        options = buildList {
                            if (post.original.actionPermissions.canShare && isHomeInstance) {
                                this += OptionId.Share.toOption()
                                this += OptionId.CopyUrl.toOption()
                            }
                            if (post.original.actionPermissions.canReport && isHomeInstance) {
                                this += OptionId.ReportPost.toOption()
                            }
                            if (post.original.actionPermissions.canQuote && isHomeInstance) {
                                this += OptionId.Quote.toOption()
                            }
                            this += OptionId.ViewDetails.toOption()
                            this += OptionId.CopyToClipboard.toOption()
                            val currentLang = uiState.lang.orEmpty()
                            if (currentLang.isNotEmpty() &&
                                post.lang != currentLang &&
                                !post.isShowingTranslation
                            ) {
                                this +=
                                    Option(
                                        id = OptionId.Translate,
                                        label =
                                        buildString {
                                            append(
                                                stringResource(CoreRes.string.action_translate_to, currentLang),
                                            )
                                            append(" (")
                                            append(stringResource(CoreRes.string.experimental))
                                            append(")")
                                        },
                                    )
                            }
                            val nodeName = post.nodeName
                            if (nodeName.isNotEmpty() && nodeName != uiState.currentNode) {
                                this +=
                                    OptionId.AddShortcut.toOption(
                                        stringResource(CoreRes.string.action_shortcut, nodeName),
                                    )
                            }
                            this += OptionId.OpenInBrowser.toOption()
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Share -> {
                                    val urlString = post.url.orEmpty()
                                    shareHelper.share(urlString)
                                }

                                OptionId.CopyUrl -> {
                                    val urlString = post.url.orEmpty()
                                    scope.launch {
                                        clipboardHelper.setText(urlString)
                                        snackbarHostState.showSnackbar(copyToClipboardSuccess)
                                    }
                                }

                                OptionId.ReportPost ->
                                    post.original.also { postToReport ->
                                        postToReport.creator?.also { userToReport ->
                                            mainRouter.openCreateReport(
                                                user = userToReport,
                                                post = postToReport,
                                            )
                                        }
                                    }

                                OptionId.ViewDetails -> seeDetailsPost = post.original

                                OptionId.Quote -> {
                                    post.original.also { toShare ->
                                        mainRouter.openComposer(
                                            quoted = toShare,
                                            urlToShare = toShare.url,
                                        )
                                    }
                                }

                                OptionId.CopyToClipboard ->
                                    model.reduce(UserDetailMvi.Intent.CopyToClipboard(post.original))

                                OptionId.Translate ->
                                    model.reduce(
                                        UserDetailMvi.Intent.ToggleTranslation(post.original),
                                    )

                                OptionId.AddShortcut ->
                                    model.reduce(
                                        UserDetailMvi.Intent.AddInstanceShortcut(post.nodeName),
                                    )

                                OptionId.OpenInBrowser ->
                                    model.reduce(
                                        UserDetailMvi.Intent.OpenInBrowser(post),
                                    )

                                else -> Unit
                            }
                        },
                    )
                    if (idx < uiState.posts.lastIndex) {
                        TimelineDivider(layout = uiState.layout)
                    }

                    val canFetchMore = uiState.run { !initial && !loading && canFetchMore }
                    val isNearTheEnd = idx.isNearTheEnd(uiState.posts)
                    if (isNearTheEnd && canFetchMore) {
                        model.reduce(UserDetailMvi.Intent.LoadNextPage)
                    }
                }

                val shouldShowEmptyMessage = uiState.run { !initial && !refreshing && !loading && posts.isEmpty() }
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

    if (confirmUnfollowDialogOpen) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_unfollow),
            onClose = { confirm ->
                confirmUnfollowDialogOpen = false
                if (confirm) {
                    model.reduce(UserDetailMvi.Intent.Unfollow)
                }
            },
        )
    }

    if (confirmDeleteFollowRequestDialogOpen) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete_follow_request),
            onClose = { confirm ->
                confirmDeleteFollowRequestDialogOpen = false
                if (confirm) {
                    model.reduce(UserDetailMvi.Intent.Unfollow)
                }
            },
        )
    }

    if (confirmMuteNotificationsDialogOpen) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_mute_notifications),
            onClose = { confirm ->
                confirmMuteNotificationsDialogOpen = false
                if (confirm) {
                    model.reduce(UserDetailMvi.Intent.DisableNotifications)
                }
            },
        )
    }

    if (confirmMuteUserDialogOpen) {
        ConfirmMuteUserBottomSheet(
            userHandle = uiState.user?.handle.orEmpty(),
            onClose = { result ->
                if (result != null) {
                    confirmMuteUserDialogOpen = false
                    val (duration, disableNotifications) = result
                    model.reduce(
                        UserDetailMvi.Intent.ToggleMute(
                            muted = true,
                            duration = duration,
                            disableNotifications = disableNotifications,
                        ),
                    )
                }
            },
        )
    }

    if (confirmBlockUserDialogOpen) {
        CustomConfirmDialog(
            title =
            buildString {
                append(stringResource(CoreRes.string.action_block))
                val handle = uiState.user?.handle.orEmpty()
                if (handle.isNotEmpty()) {
                    append(" @$handle")
                }
            },
            onClose = { confirm ->
                confirmBlockUserDialogOpen = false
                if (confirm) {
                    model.reduce(UserDetailMvi.Intent.ToggleBlock(blocked = true))
                }
            },
        )
    }

    if (pollErrorDialogOpened) {
        PollVoteErrorDialog(
            onDismissRequest = {
                pollErrorDialogOpened = false
            },
        )
    }

    if (confirmReblogPost != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.button_confirm),
            body = stringResource(CoreRes.string.message_are_you_sure_reblog),
            onClose = { confirm ->
                val e = confirmReblogPost
                confirmReblogPost = null
                if (confirm && e != null) {
                    model.reduce(UserDetailMvi.Intent.ToggleReblog(e))
                }
            },
        )
    }

    if (changeRateLimitBottomSheetOpen) {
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
                        val selected =
                            rate == uiState.rateLimit?.rate || (rate >= 1 && uiState.rateLimit == null)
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
                changeRateLimitBottomSheetOpen = false
                if (index != null) {
                    val newRate = availableRates[index]
                    model.reduce(UserDetailMvi.Intent.SetRateLimit(newRate))
                }
            },
        )
    }

    seeDetailsPost?.let { post ->
        PostDetailDialog(
            post = post,
            onClose = {
                seeDetailsPost = null
            },
        )
    }
}

private sealed interface CustomOptions : OptionId.Custom {
    data object SwitchToForumMode : CustomOptions

    data object ChangeRateLimit : CustomOptions

    data object ManageCircles : CustomOptions
}
