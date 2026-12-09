package com.livefast.eattrash.raccoonforfriendica.feature.thread

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.TimelineLayout
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.ConfirmMuteUserBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.Option
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PollVoteErrorDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PostCard
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.PostDetailDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineDivider
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TimelineReplyItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.conditionalCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_block
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_copy_to_clipboard
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_reply
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_shortcut
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_translate_to
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_load_more_replies
import com.livefast.eattrash.raccoonforfriendica.core.resources.experimental
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_are_you_sure_reblog
import com.livefast.eattrash.raccoonforfriendica.core.resources.reply
import com.livefast.eattrash.raccoonforfriendica.core.resources.thread_title
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassEqualOrAbove
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getDurationFromDateToNow
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.isOldPost
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.nodeName
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.original
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.safeKey
import com.livefast.eattrash.raccoonforfriendica.domain.urlhandler.openExternally
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(
    postId: String,
    swipeNavigationEnabled: Boolean,
    modifier: Modifier = Modifier,
    otherInstance: String? = null,
) {
    val model: ThreadMvi = assistedMetroViewModel<ThreadViewModel>(
        extras = ThreadViewModel.getExtras(
            postId = postId,
            swipeNavigationEnabled = swipeNavigationEnabled,
        ),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val mainRouter = LocalUiDeps.current.mainRouter
    val scope = rememberCoroutineScope()
    val fabNestedScrollConnection = LocalUiDeps.current.fabNestedScrollConnection
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val shareHelper = LocalUiDeps.current.shareHelper
    val copyToClipboardSuccess = stringResource(CoreRes.string.action_copy_to_clipboard)
    val clipboardHelper = LocalUiDeps.current.getClipboardHelper(LocalClipboard.current)
    var confirmDeletePostId by remember { mutableStateOf<String?>(null) }
    var confirmMutePost by remember { mutableStateOf<PostModel?>(null) }
    var confirmBlockPost by remember { mutableStateOf<PostModel?>(null) }
    var confirmReblogPost by remember { mutableStateOf<PostModel?>(null) }
    var pollErrorDialogOpened by remember { mutableStateOf(false) }
    var seeDetailsPost by remember { mutableStateOf<PostModel?>(null) }
    var lazyListState = rememberLazyListState()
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
                    ThreadMvi.Effect.PollVoteFailure -> pollErrorDialogOpened = true

                    is ThreadMvi.Effect.TriggerCopy -> {
                        clipboardHelper.setText(event.text)
                        snackbarHostState.showSnackbar(copyToClipboardSuccess)
                    }

                    is ThreadMvi.Effect.OpenUrl -> uriHandler.openExternally(event.url)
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
                        text = stringResource(CoreRes.string.thread_title),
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
                    if (isWidthSizeClassEqualOrAbove(WindowWidthSizeClass.Expanded) && uiState.currentUserId != null) {
                        IconButton(
                            shape = MaterialTheme.shapes.small,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(),
                            onClick = {
                                val mainPost = uiState.mainPosts.getOrNull(uiState.currentIndex)
                                if (mainPost != null) {
                                    mainRouter.openComposer(
                                        inReplyTo = mainPost,
                                        inReplyToUser = mainPost.creator,
                                    )
                                }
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
                            val mainPost = uiState.mainPosts.getOrNull(uiState.currentIndex)
                            if (mainPost != null) {
                                mainRouter.openComposer(
                                    inReplyTo = mainPost,
                                    inReplyToUser = mainPost.creator,
                                )
                            }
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
        val pageCount = uiState.mainPosts.size
        val pagerState =
            remember(pageCount) {
                PagerState(
                    currentPage = uiState.currentIndex,
                    currentPageOffsetFraction = 0f,
                    pageCount = { pageCount },
                )
            }

        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.currentPage }
                .onEach {
                    model.reduce(ThreadMvi.Intent.ChangeNavigationIndex(it))
                    goBackToTop()
                }.launchIn(this)
        }
        HorizontalPager(
            modifier =
            Modifier
                .padding(padding)
                .fillMaxSize(),
            state = pagerState,
            beyondViewportPageCount = 1,
        ) { index ->
            val mainPost = uiState.mainPosts.getOrNull(index)
            val replies = uiState.replies.getOrNull(index).orEmpty()
            lazyListState = rememberLazyListState()
            PullToRefreshBox(
                modifier =
                Modifier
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
                    model.reduce(ThreadMvi.Intent.Refresh)
                },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = lazyListState,
                ) {
                    // original post
                    mainPost?.also { mp ->
                        item {
                            @Composable
                            fun MainPostContent() {
                                TimelineItem(
                                    post = mp,
                                    layout = TimelineLayout.Full,
                                    reshareAndReplyVisible = false,
                                    followedHashtagsVisible = false,
                                    extendedSocialInfoEnabled = true,
                                    blurNsfw = uiState.blurNsfw,
                                    autoloadImages = uiState.autoloadImages,
                                    pollEnabled = isHomeInstance,
                                    onOpenUrl = { url, allowOpenInternal ->
                                        if (allowOpenInternal) {
                                            uriHandler.openUri(url)
                                        } else {
                                            uriHandler.openExternally(url)
                                        }
                                    },
                                    onOpenUser = { user ->
                                        mainRouter.openUserDetail(user = user, otherInstance = otherInstance)
                                    },
                                    onOpenImage = { urls, imageIdx, videoIndices ->
                                        mainRouter.openImageDetail(
                                            urls = urls,
                                            initialIndex = imageIdx,
                                            videoIndices = videoIndices,
                                        )
                                    },
                                    onBookmark = conditionalCallback(
                                        mp.original.actionPermissions.canBookmark && isHomeInstance,
                                    ) { p ->
                                        model.reduce(ThreadMvi.Intent.ToggleBookmark(p))
                                    },
                                    onFavorite = conditionalCallback(
                                        mp.original.actionPermissions.canFavorite && isHomeInstance,
                                    ) { p ->
                                        model.reduce(ThreadMvi.Intent.ToggleFavorite(p))
                                    },
                                    onDislike = conditionalCallback(
                                        mp.original.actionPermissions.canDislike && isHomeInstance,
                                    ) { p ->
                                        model.reduce(ThreadMvi.Intent.ToggleDislike(p))
                                    },
                                    onOpenUsersFavorite = { p ->
                                        mainRouter.openPostUsersFavorite(
                                            postId = p.id,
                                            count = p.favoriteCount,
                                            otherInstance = otherInstance,
                                        )
                                    },
                                    onOpenUsersReblog = { p ->
                                        mainRouter.openPostUsersReblog(
                                            postId = p.id,
                                            count = p.reblogCount,
                                            otherInstance = otherInstance,
                                        )
                                    },
                                    onPollVote = uiState.currentUserId?.let {
                                        { p, choices ->
                                            model.reduce(
                                                ThreadMvi.Intent.SubmitPollVote(
                                                    post = p,
                                                    choices = choices,
                                                ),
                                            )
                                        }
                                    },
                                    onShowOriginal = {
                                        model.reduce(
                                            ThreadMvi.Intent.ToggleTranslation(mp.original),
                                        )
                                    },

                                    options = buildList {
                                        if (mp.original.actionPermissions.canShare) {
                                            this += OptionId.Share.toOption()
                                            this += OptionId.CopyUrl.toOption()
                                        }
                                        if (mp.original.actionPermissions.canQuote) {
                                            this += OptionId.Quote.toOption()
                                        }
                                        this += OptionId.ViewDetails.toOption()
                                        this += OptionId.CopyToClipboard.toOption()
                                        val currentLang = uiState.lang.orEmpty()
                                        if (currentLang.isNotEmpty() &&
                                            mp.lang != currentLang &&
                                            !mp.isShowingTranslation
                                        ) {
                                            this +=
                                                Option(
                                                    id = OptionId.Translate,
                                                    label =
                                                    buildString {
                                                        append(
                                                            stringResource(
                                                                CoreRes.string.action_translate_to,
                                                                currentLang,
                                                            ),
                                                        )
                                                        append(" (")
                                                        append(stringResource(CoreRes.string.experimental))
                                                        append(")")
                                                    },
                                                )
                                        }
                                        val nodeName = mp.nodeName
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
                                                val urlString = mp.url.orEmpty()
                                                shareHelper.share(urlString)
                                            }

                                            OptionId.CopyUrl -> {
                                                val urlString = mp.url.orEmpty()
                                                scope.launch {
                                                    clipboardHelper.setText(urlString)
                                                    snackbarHostState.showSnackbar(copyToClipboardSuccess)
                                                }
                                            }

                                            OptionId.ViewDetails ->
                                                seeDetailsPost =
                                                    mp.original

                                            OptionId.Quote -> {
                                                mp.original.also { toShare ->
                                                    mainRouter.openComposer(
                                                        quoted = toShare,
                                                        urlToShare = toShare.url,
                                                    )
                                                }
                                            }

                                            OptionId.CopyToClipboard ->
                                                mp.original.also { p ->
                                                    model.reduce(ThreadMvi.Intent.CopyToClipboard(p))
                                                }

                                            OptionId.Translate ->
                                                mp.original.also { p ->
                                                    model.reduce(ThreadMvi.Intent.ToggleTranslation(p))
                                                }

                                            OptionId.AddShortcut ->
                                                model.reduce(
                                                    ThreadMvi.Intent.AddInstanceShortcut(mp.nodeName),
                                                )

                                            OptionId.OpenInBrowser ->
                                                model.reduce(
                                                    ThreadMvi.Intent.OpenInBrowser(mp),
                                                )

                                            else -> Unit
                                        }
                                    },
                                )
                            }

                            if (uiState.layout == TimelineLayout.Card) {
                                PostCard {
                                    MainPostContent()
                                }
                            } else {
                                MainPostContent()
                            }
                            Spacer(modifier = Modifier.height(Spacing.s))
                        }
                    }

                    // here to show the initial post from cache at startup
                    if (uiState.initial) {
                        val placeholderCount = 5
                        items(placeholderCount) { idx ->
                            TimelineItemPlaceholder(modifier = Modifier.fillMaxWidth())
                            if (idx < placeholderCount - 1) {
                                TimelineDivider(layout = uiState.layout)
                            }
                        }
                    }

                    // replies
                    itemsIndexed(
                        items = replies,
                        key = { _, post -> "thread-${post.safeKey}" },
                    ) { idx, post ->
                        TimelineReplyItem(
                            post = post,
                            layout = uiState.layout,
                            autoloadImages = uiState.autoloadImages,
                            onOpenUrl = { url, allowOpenInternal ->
                                if (allowOpenInternal) {
                                    uriHandler.openUri(url)
                                } else {
                                    uriHandler.openExternally(url)
                                }
                            },
                            onOpenUser = { user ->
                                mainRouter.openUserDetail(user = user, otherInstance = otherInstance)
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
                                    p.created?.let {
                                        getDurationFromDateToNow(it)
                                    } ?: Duration.ZERO
                                when {
                                    !p.reblogged && timeSinceCreation.isOldPost -> confirmReblogPost = p
                                    else -> model.reduce(ThreadMvi.Intent.ToggleReblog(p))
                                }
                            },
                            onBookmark = conditionalCallback(
                                post.original.actionPermissions.canBookmark && isHomeInstance,
                            ) { p ->
                                model.reduce(ThreadMvi.Intent.ToggleBookmark(p))
                            },
                            onFavorite = conditionalCallback(
                                post.original.actionPermissions.canFavorite && isHomeInstance,
                            ) { p ->
                                model.reduce(ThreadMvi.Intent.ToggleFavorite(p))
                            },
                            onDislike = conditionalCallback(
                                post.original.actionPermissions.canDislike && isHomeInstance,
                            ) { p ->
                                model.reduce(ThreadMvi.Intent.ToggleDislike(p))
                            },
                            onReply = conditionalCallback(
                                post.original.actionPermissions.canReply && isHomeInstance,
                            ) { p ->
                                mainRouter.openComposer(
                                    inReplyTo = p,
                                    inReplyToUser = p.creator,
                                )
                            },
                            onShowOriginal = {
                                model.reduce(
                                    ThreadMvi.Intent.ToggleTranslation(post.original),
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
                                if (post.original.actionPermissions.canEdit && isHomeInstance) {
                                    this += OptionId.Edit.toOption()
                                }
                                if (post.original.actionPermissions.canDelete && isHomeInstance) {
                                    this += OptionId.Delete.toOption()
                                }
                                if (post.original.actionPermissions.canMute && isHomeInstance) {
                                    this += OptionId.Mute.toOption()
                                }
                                if (post.original.actionPermissions.canBlock && isHomeInstance) {
                                    this += OptionId.Block.toOption()
                                }
                                if (post.original.actionPermissions.canReport && isHomeInstance) {
                                    this += OptionId.ReportUser.toOption()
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

                                    OptionId.Edit -> {
                                        mainRouter.openComposer(
                                            inReplyToUser = post.creator,
                                            editedPostId = post.reblog?.id,
                                            inGroup = true,
                                        )
                                    }

                                    OptionId.Delete -> confirmDeletePostId = post.id

                                    OptionId.Mute -> confirmMutePost = post

                                    OptionId.Block -> confirmBlockPost = post

                                    OptionId.ReportUser ->
                                        post.original.creator?.also { toReport ->
                                            mainRouter.openCreateReport(user = toReport)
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
                                            )
                                        }
                                    }

                                    OptionId.CopyToClipboard ->
                                        model.reduce(ThreadMvi.Intent.CopyToClipboard(post.original))

                                    OptionId.Translate ->
                                        model.reduce(
                                            ThreadMvi.Intent.ToggleTranslation(post.original),
                                        )

                                    OptionId.AddShortcut ->
                                        model.reduce(
                                            ThreadMvi.Intent.AddInstanceShortcut(post.nodeName),
                                        )

                                    OptionId.OpenInBrowser ->
                                        model.reduce(
                                            ThreadMvi.Intent.OpenInBrowser(post),
                                        )

                                    else -> Unit
                                }
                            },
                        )

                        // load more button
                        if (post.loadMoreButtonVisible) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Button(
                                    onClick = {
                                        model.reduce(
                                            ThreadMvi.Intent.LoadMoreReplies(post),
                                        )
                                    },
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (post.loadMoreButtonLoading) {
                                            CustomProgressIndicator(
                                                modifier = Modifier.size(IconSize.s),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                            )
                                        }
                                        Text(
                                            text =
                                            buildString {
                                                append(stringResource(CoreRes.string.button_load_more_replies))
                                                post.replyCount
                                                    .takeIf { it > 0 }
                                                    ?.also { count ->
                                                        append(" (")
                                                        append(count)
                                                        append(")")
                                                    }
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                        if (idx < replies.lastIndex) {
                            TimelineDivider(layout = uiState.layout)
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(Spacing.xxxl))
                    }
                }
            }
        }
    }

    if (confirmDeletePostId != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete),
            onClose = { confirm ->
                val deletePostId = confirmDeletePostId
                confirmDeletePostId = null
                if (confirm && deletePostId != null) {
                    model.reduce(ThreadMvi.Intent.Delete(deletePostId))
                }
            },
        )
    }

    if (confirmMutePost != null) {
        (confirmMutePost?.reblog?.creator ?: confirmMutePost?.creator)?.also { user ->
            ConfirmMuteUserBottomSheet(
                userHandle = user.handle.orEmpty(),
                onClose = { result ->
                    val mutePostId = confirmMutePost?.id
                    confirmMutePost = null
                    if (result != null) {
                        val (duration, disableNotifications) = result
                        if (mutePostId != null) {
                            model.reduce(
                                ThreadMvi.Intent.MuteUser(
                                    userId = user.id,
                                    postId = mutePostId,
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
                val blockPostId = confirmBlockPost?.id
                val creatorId = creator?.id
                confirmBlockPost = null
                if (confirm && blockPostId != null && creatorId != null) {
                    model.reduce(
                        ThreadMvi.Intent.BlockUser(
                            userId = creatorId,
                            postId = blockPostId,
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
                    model.reduce(ThreadMvi.Intent.ToggleReblog(e))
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
