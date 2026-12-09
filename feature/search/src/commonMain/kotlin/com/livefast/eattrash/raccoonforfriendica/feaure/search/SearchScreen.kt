package com.livefast.eattrash.raccoonforfriendica.feaure.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.rememberMaxTopBarInset
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SearchField
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SectionSelector
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.ConfirmMuteUserBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.GenericPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.HashtagItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.Option
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PollVoteErrorDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PostDetailDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineDivider
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.conditionalCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_block
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_copy_to_clipboard
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete_follow_request
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_shortcut
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_translate_to
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_unfollow
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.experimental
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_are_you_sure_reblog
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_search_initial_empty
import com.livefast.eattrash.raccoonforfriendica.core.resources.search_placeholder
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.getAnimatedDots
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getDurationFromDateToNow
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.ExploreItemModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipStatusNextAction
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.isOldPost
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.nodeName
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.original
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.safeKey
import com.livefast.eattrash.raccoonforfriendica.domain.urlhandler.openExternally
import com.livefast.eattrash.raccoonforfriendica.feaure.search.data.SearchSection
import com.livefast.eattrash.raccoonforfriendica.feaure.search.data.toReadableName
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(modifier: Modifier = Modifier, model: SearchMvi = metroViewModel<SearchViewModel>()) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val searchTextFieldState = rememberTextFieldState(initialText = uiState.query)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val uriHandler = LocalUriHandler.current
    val mainRouter = LocalUiDeps.current.mainRouter
    val lazyListState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val shareHelper = LocalUiDeps.current.shareHelper
    val searchFieldFocusRequester = remember { FocusRequester() }
    val copyToClipboardSuccess = stringResource(CoreRes.string.action_copy_to_clipboard)
    val clipboardHelper = LocalUiDeps.current.getClipboardHelper(LocalClipboard.current)
    val isScrollInProgress = lazyListState.isScrollInProgress
    var firstOpening by rememberSaveable { mutableStateOf(true) }
    var confirmUnfollowDialogUserId by remember { mutableStateOf<String?>(null) }
    var confirmDeleteFollowRequestDialogUserId by remember { mutableStateOf<String?>(null) }
    var confirmDeletePostId by remember { mutableStateOf<String?>(null) }
    var confirmMutePost by remember { mutableStateOf<PostModel?>(null) }
    var confirmBlockPost by remember { mutableStateOf<PostModel?>(null) }
    var confirmReblogPost by remember { mutableStateOf<PostModel?>(null) }
    var pollErrorDialogOpened by remember { mutableStateOf(false) }
    var seeDetailsPost by remember { mutableStateOf<PostModel?>(null) }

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
                    SearchMvi.Effect.BackToTop -> goBackToTop()

                    SearchMvi.Effect.PollVoteFailure -> pollErrorDialogOpened = true

                    is SearchMvi.Effect.TriggerCopy -> {
                        clipboardHelper.setText(event.text)
                        snackbarHostState.showSnackbar(copyToClipboardSuccess)
                    }

                    is SearchMvi.Effect.OpenUrl -> uriHandler.openExternally(event.url)
                }
            }.launchIn(this)
    }
    LaunchedEffect(firstOpening) {
        if (firstOpening) {
            searchFieldFocusRequester.requestFocus()
            firstOpening = false
        }
    }
    LaunchedEffect(isScrollInProgress) {
        if (isScrollInProgress) {
            focusManager.clearFocus()
        }
    }
    LaunchedEffect(searchTextFieldState, model) {
        snapshotFlow { searchTextFieldState.text.toString() }.drop(1).collect {
            model.reduce(SearchMvi.Intent.SetSearch(it))
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    SearchField(
                        modifier = Modifier.focusRequester(searchFieldFocusRequester),
                        textFieldState = searchTextFieldState,
                        hint = stringResource(CoreRes.string.search_placeholder),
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
                model.reduce(SearchMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                state = lazyListState,
            ) {
                stickyHeader {
                    val titles =
                        listOf(
                            SearchSection.Posts,
                            SearchSection.Users,
                            SearchSection.Hashtags,
                            SearchSection.Groups,
                        )
                    val maxInset = rememberMaxTopBarInset()
                    SectionSelector(
                        modifier =
                        Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .padding(
                                top = maxInset * topAppBarState.collapsedFraction,
                                bottom = Spacing.s,
                            ),
                        titles = titles.map { t -> t.toReadableName() },
                        currentSection = titles.indexOf(uiState.section),
                        onSelectSection = { idx ->
                            model.reduce(
                                SearchMvi.Intent.ChangeSection(titles[idx]),
                            )
                        },
                    )
                }

                if (uiState.initial) {
                    val placeholderCount = 20
                    items(placeholderCount) { idx ->
                        val placeholderModifier = Modifier.fillMaxWidth()
                        when (uiState.section) {
                            SearchSection.Hashtags -> {
                                GenericPlaceholder(modifier = placeholderModifier)
                                Spacer(modifier = Modifier.height(Spacing.s))
                            }

                            SearchSection.Posts -> {
                                TimelineItemPlaceholder(modifier = placeholderModifier)
                                if (idx < placeholderCount - 1) {
                                    TimelineDivider(layout = uiState.layout)
                                }
                            }

                            SearchSection.Users, SearchSection.Groups -> {
                                UserItemPlaceholder(modifier = placeholderModifier)
                                Spacer(modifier = Modifier.height(Spacing.s))
                            }
                        }
                    }
                }

                val shouldShowEmptyMessage = uiState.run {
                    !initial && !refreshing && !loading && !earlyLoading && items.isEmpty()
                }
                if (shouldShowEmptyMessage) {
                    if (uiState.query.isEmpty()) {
                        item {
                            val animatingPart = getAnimatedDots()
                            Text(
                                modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = Spacing.m,
                                        start = Spacing.s,
                                    ),
                                text =
                                buildString {
                                    append("🔦")
                                    append(" ")
                                    append(stringResource(CoreRes.string.message_search_initial_empty))
                                    append(animatingPart)
                                },
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    } else {
                        item {
                            Text(
                                modifier = Modifier.fillMaxWidth().padding(top = Spacing.m),
                                text = stringResource(CoreRes.string.message_empty_list),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = uiState.items,
                    key = { _, item ->
                        when (item) {
                            is ExploreItemModel.Post -> "search-${item.post.safeKey}"
                            else -> "search-${item.id}"
                        }
                    },
                ) { idx, item ->
                    when (item) {
                        is ExploreItemModel.Post -> {
                            TimelineItem(
                                post = item.post,
                                layout = uiState.layout,
                                blurNsfw = uiState.blurNsfw,
                                autoloadImages = uiState.autoloadImages,
                                maxBodyLines = uiState.maxBodyLines,
                                onClick = { post ->
                                    mainRouter.openPostDetail(post)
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
                                },
                                onOpenImage = { urls, imageIdx, videoIndices ->
                                    mainRouter.openImageDetail(
                                        urls = urls,
                                        initialIndex = imageIdx,
                                        videoIndices = videoIndices,
                                    )
                                },
                                onReblog = conditionalCallback(
                                    item.post.original.actionPermissions.canReblog,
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
                                                SearchMvi.Intent.ToggleReblog(p),
                                            )
                                    }
                                },
                                onBookmark = conditionalCallback(
                                    item.post.original.actionPermissions.canBookmark,
                                ) { p ->
                                    model.reduce(SearchMvi.Intent.ToggleBookmark(p))
                                },
                                onFavorite = conditionalCallback(
                                    item.post.original.actionPermissions.canFavorite,
                                ) { p ->
                                    model.reduce(SearchMvi.Intent.ToggleFavorite(p))
                                },
                                onDislike = conditionalCallback(
                                    item.post.original.actionPermissions.canDislike,
                                ) { p ->
                                    model.reduce(SearchMvi.Intent.ToggleDislike(p))
                                },
                                onReply = conditionalCallback(item.post.original.actionPermissions.canReply) { p ->
                                    mainRouter.openComposer(
                                        inReplyTo = p,
                                        inReplyToUser = p.creator,
                                    )
                                },
                                onPollVote = uiState.currentUserId?.let {
                                    { post, choices ->
                                        model.reduce(
                                            SearchMvi.Intent.SubmitPollVote(
                                                post = post,
                                                choices = choices,
                                            ),
                                        )
                                    }
                                },
                                onShowOriginal = {
                                    model.reduce(
                                        SearchMvi.Intent.ToggleTranslation(
                                            post = item.post.original,
                                        ),
                                    )
                                },
                                onOpenQuote = { p ->
                                    mainRouter.openPostDetail(p)
                                },
                                options = buildList {
                                    val post = item.post
                                    if (post.original.actionPermissions.canShare) {
                                        this += OptionId.Share.toOption()
                                        this += OptionId.CopyUrl.toOption()
                                    }
                                    if (post.original.actionPermissions.canEdit) {
                                        this += OptionId.Edit.toOption()
                                    }
                                    if (post.original.actionPermissions.canDelete) {
                                        this += OptionId.Delete.toOption()
                                    }
                                    if (post.original.actionPermissions.canTogglePin) {
                                        if (post.pinned) {
                                            this += OptionId.Unpin.toOption()
                                        } else {
                                            this += OptionId.Pin.toOption()
                                        }
                                    }
                                    if (post.original.actionPermissions.canMute) {
                                        this += OptionId.Mute.toOption()
                                    }
                                    if (post.original.actionPermissions.canBlock) {
                                        this += OptionId.Block.toOption()
                                    }
                                    if (post.original.actionPermissions.canReport) {
                                        this += OptionId.ReportUser.toOption()
                                        this += OptionId.ReportPost.toOption()
                                    }
                                    if (post.original.actionPermissions.canQuote) {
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
                                            val urlString = item.post.url.orEmpty()
                                            shareHelper.share(urlString)
                                        }

                                        OptionId.CopyUrl -> {
                                            val urlString = item.post.url.orEmpty()
                                            scope.launch {
                                                clipboardHelper.setText(urlString)
                                                snackbarHostState.showSnackbar(copyToClipboardSuccess)
                                            }
                                        }

                                        OptionId.Edit -> {
                                            (
                                                item.post.reblog
                                                    ?: item.post
                                                ).also { toEdit ->
                                                mainRouter.openComposer(
                                                    inReplyTo = toEdit.inReplyTo,
                                                    inReplyToUser = toEdit.inReplyTo?.creator,
                                                    editedPostId = toEdit.id,
                                                )
                                            }
                                        }

                                        OptionId.Delete -> confirmDeletePostId = item.post.id

                                        OptionId.Mute -> confirmMutePost = item.post

                                        OptionId.Block -> confirmBlockPost = item.post

                                        OptionId.Pin, OptionId.Unpin ->
                                            model.reduce(
                                                SearchMvi.Intent.TogglePin(item.post),
                                            )

                                        OptionId.ReportUser ->
                                            item.post.original.creator?.also { userToReport ->
                                                mainRouter.openCreateReport(user = userToReport)
                                            }

                                        OptionId.ReportPost ->
                                            item.post.original.also { postToReport ->
                                                postToReport.creator?.also { userToReport ->
                                                    mainRouter.openCreateReport(
                                                        user = userToReport,
                                                        post = postToReport,
                                                    )
                                                }
                                            }

                                        OptionId.ViewDetails -> seeDetailsPost = item.post.original

                                        OptionId.Quote -> {
                                            item.post.original.also { toShare ->
                                                mainRouter.openComposer(
                                                    quoted = toShare,
                                                    urlToShare = toShare.url,
                                                )
                                            }
                                        }

                                        OptionId.CopyToClipboard ->
                                            model.reduce(
                                                SearchMvi.Intent.CopyToClipboard(
                                                    item.post.original,
                                                ),
                                            )

                                        OptionId.Translate ->
                                            model.reduce(
                                                SearchMvi.Intent.ToggleTranslation(
                                                    item.post.original,
                                                ),
                                            )

                                        OptionId.AddShortcut ->
                                            model.reduce(
                                                SearchMvi.Intent.AddInstanceShortcut(
                                                    item.post.nodeName,
                                                ),
                                            )

                                        OptionId.OpenInBrowser ->
                                            model.reduce(
                                                SearchMvi.Intent.OpenInBrowser(item.post),
                                            )

                                        else -> Unit
                                    }
                                },
                            )
                            if (idx < uiState.items.lastIndex) {
                                TimelineDivider(layout = uiState.layout)
                            }
                        }

                        is ExploreItemModel.HashTag -> {
                            HashtagItem(
                                hashtag = item.hashtag,
                                onOpen = {
                                    mainRouter.openHashtag(it)
                                },
                            )
                            Spacer(modifier = Modifier.height(Spacing.s))
                        }

                        is ExploreItemModel.User -> {
                            UserItem(
                                user = item.user,
                                autoloadImages = uiState.autoloadImages,
                                onClick = {
                                    mainRouter.openUserDetail(item.user)
                                },
                                onRelationshipClick = { nextAction: RelationshipStatusNextAction ->
                                    when (nextAction) {
                                        RelationshipStatusNextAction.AcceptRequest -> {
                                            mainRouter.openFollowRequests()
                                        }

                                        RelationshipStatusNextAction.ConfirmUnfollow -> {
                                            confirmUnfollowDialogUserId = item.user.id
                                        }

                                        RelationshipStatusNextAction.ConfirmDeleteFollowRequest -> {
                                            confirmDeleteFollowRequestDialogUserId =
                                                item.user.id
                                        }

                                        RelationshipStatusNextAction.Follow -> {
                                            model.reduce(SearchMvi.Intent.Follow(item.user.id))
                                        }

                                        RelationshipStatusNextAction.Unfollow -> {
                                            model.reduce(SearchMvi.Intent.Unfollow(item.user.id))
                                        }
                                    }
                                },
                            )
                            Spacer(modifier = Modifier.height(Spacing.s))
                        }

                        else -> Unit
                    }

                    val canFetchMore = uiState.run { !initial && !loading && canFetchMore }
                    val isNearTheEnd = idx.isNearTheEnd(uiState.items)
                    if (isNearTheEnd && canFetchMore) {
                        model.reduce(SearchMvi.Intent.LoadNextPage)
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

    if (confirmUnfollowDialogUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_unfollow),
            onClose = { confirm ->
                val userId = confirmUnfollowDialogUserId
                confirmUnfollowDialogUserId = null
                if (confirm && userId != null) {
                    model.reduce(SearchMvi.Intent.Unfollow(userId))
                }
            },
        )
    }

    if (confirmDeleteFollowRequestDialogUserId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete_follow_request),
            onClose = { confirm ->
                val userId = confirmUnfollowDialogUserId
                confirmUnfollowDialogUserId = null
                if (confirm && userId != null) {
                    model.reduce(SearchMvi.Intent.Unfollow(userId))
                }
            },
        )
    }

    if (confirmDeletePostId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete),
            onClose = { confirm ->
                val postId = confirmDeletePostId
                confirmDeletePostId = null
                if (confirm && postId != null) {
                    model.reduce(SearchMvi.Intent.Delete(postId))
                }
            },
        )
    }

    if (confirmMutePost != null) {
        (confirmMutePost?.reblog?.creator ?: confirmMutePost?.creator)?.also { user ->
            ConfirmMuteUserBottomSheet(
                userHandle = user.handle.orEmpty(),
                onClose = { result ->
                    val postId = confirmMutePost?.id
                    confirmMutePost = null
                    if (result != null) {
                        val (duration, disableNotifications) = result
                        if (postId != null) {
                            model.reduce(
                                SearchMvi.Intent.MuteUser(
                                    userId = user.id,
                                    postId = postId,
                                    duration = duration,
                                    disableNotifications = disableNotifications,
                                ),
                            )
                        }
                    }
                },
            )
        }
    }

    if (confirmBlockPost != null) {
        val creator = confirmBlockPost?.reblog?.creator ?: confirmBlockPost?.creator
        CustomConfirmDialog(
            title =
            buildString {
                append(stringResource(CoreRes.string.action_block))
                val handle = creator?.handle.orEmpty()
                if (handle.isNotEmpty()) {
                    append(" @$handle")
                }
            },
            onClose = { confirm ->
                val postId = confirmBlockPost?.id
                val creatorId = creator?.id
                confirmBlockPost = null
                if (confirm && postId != null && creatorId != null) {
                    model.reduce(
                        SearchMvi.Intent.BlockUser(
                            userId = creatorId,
                            postId = postId,
                        ),
                    )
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
                    model.reduce(SearchMvi.Intent.ToggleReblog(e))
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
