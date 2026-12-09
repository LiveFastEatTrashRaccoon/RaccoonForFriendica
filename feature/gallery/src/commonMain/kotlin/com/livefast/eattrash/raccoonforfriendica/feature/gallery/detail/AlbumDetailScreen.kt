package com.livefast.eattrash.raccoonforfriendica.feature.gallery.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.EditTextualInfoDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.AlbumImageItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.GenericPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_move
import com.livefast.eattrash.raccoonforfriendica.core.resources.add
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_album
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.picture_description_placeholder
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassEqualOrAbove
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(name: String, modifier: Modifier = Modifier) {
    val model: AlbumDetailMvi = assistedMetroViewModel<AlbumDetailViewModel>(
        extras = AlbumDetailViewModel.getExtras(name),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val lazyGridState = rememberLazyStaggeredGridState()
    val fabNestedScrollConnection = LocalUiDeps.current.fabNestedScrollConnection
    val mainRouter = LocalUiDeps.current.mainRouter
    val galleryHelper = LocalUiDeps.current.galleryHelper
    val isFabVisible by fabNestedScrollConnection.isFabVisible.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val genericError = stringResource(CoreRes.string.message_generic_error)
    var openImagePicker by remember { mutableStateOf(false) }
    if (openImagePicker) {
        galleryHelper.getImageFromGallery { bytes ->
            openImagePicker = false
            if (bytes.isNotEmpty()) {
                model.reduce(AlbumDetailMvi.Intent.Create(bytes))
            }
        }
    }
    var attachmentIdToDelete by remember { mutableStateOf<String?>(null) }
    var attachmentWithDescriptionBeingEdited by remember { mutableStateOf<AttachmentModel?>(null) }
    var attachmentToMove by remember { mutableStateOf<AttachmentModel?>(null) }

    suspend fun goBackToTop() {
        safeCallSuspend {
            lazyGridState.scrollToItem(0)
            topAppBarState.heightOffset = 0f
            topAppBarState.contentOffset = 0f
        }
    }

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    AlbumDetailMvi.Effect.BackToTop -> goBackToTop()

                    AlbumDetailMvi.Effect.Failure ->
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
                        text = name,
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
                    if (isWidthSizeClassEqualOrAbove(WindowWidthSizeClass.Expanded)) {
                        IconButton(
                            shape = MaterialTheme.shapes.small,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(),
                            onClick = {
                                openImagePicker = true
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
        floatingActionButton = {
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
                        openImagePicker = true
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.add),
                        contentDescription = stringResource(CoreRes.string.action_add_new),
                    )
                }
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
                model.reduce(AlbumDetailMvi.Intent.Refresh)
            },
        ) {
            LazyVerticalStaggeredGrid(
                modifier = Modifier.padding(horizontal = Spacing.s),
                state = lazyGridState,
                columns = StaggeredGridCells.Fixed(count = 2),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalItemSpacing = Spacing.s,
            ) {
                if (uiState.initial) {
                    val placeholderCount = 10
                    items(placeholderCount) {
                        GenericPlaceholder(
                            height = 180.dp,
                            modifier = Modifier.clip(RoundedCornerShape(CornerSize.xxl)),
                        )
                    }
                }

                val shouldShowEmptyMessage = uiState.run { !initial && !refreshing && !loading && items.isEmpty() }
                if (shouldShowEmptyMessage) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(top = Spacing.m),
                            text = stringResource(CoreRes.string.message_empty_album),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }

                itemsIndexed(
                    items = uiState.items,
                    key = { _, attachment -> "album-detail-${attachment.id}" },
                ) { idx, attachment ->
                    AlbumImageItem(
                        attachment = attachment,
                        autoload = uiState.autoloadImages,
                        onOpen = {
                            val url = attachment.thumbnail ?: attachment.url
                            if (url.isNotEmpty()) {
                                mainRouter.openImageDetail(url)
                            }
                        },
                        options =
                        buildList {
                            this += OptionId.Delete.toOption()
                            this += OptionId.Edit.toOption()
                            if (uiState.albums.isNotEmpty()) {
                                this +=
                                    CustomOptions.Move.toOption(
                                        label = stringResource(CoreRes.string.action_move),
                                    )
                            }
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Delete -> attachmentIdToDelete = attachment.id

                                OptionId.Edit ->
                                    attachmentWithDescriptionBeingEdited = attachment

                                CustomOptions.Move -> attachmentToMove = attachment

                                else -> Unit
                            }
                        },
                    )

                    val canFetchMore = uiState.run { !initial && !loading && canFetchMore }
                    val isNearTheEnd = idx.isNearTheEnd(uiState.items)
                    if (isNearTheEnd && canFetchMore) {
                        model.reduce(AlbumDetailMvi.Intent.LoadNextPage)
                    }
                }

                val shouldShowLoader = uiState.run { loading && !refreshing && canFetchMore }
                if (shouldShowLoader) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ListLoadingIndicator()
                        }
                    }
                }

                item(span = StaggeredGridItemSpan.FullLine) {
                    Spacer(modifier = Modifier.height(Spacing.xxxl))
                }
            }
        }
    }

    if (attachmentWithDescriptionBeingEdited != null) {
        EditTextualInfoDialog(
            label = stringResource(CoreRes.string.picture_description_placeholder),
            value = attachmentWithDescriptionBeingEdited?.description.orEmpty(),
            minLines = 3,
            onClose = { newValue ->
                val attachment = attachmentWithDescriptionBeingEdited
                if (attachment != null && newValue != null) {
                    model.reduce(
                        AlbumDetailMvi.Intent.EditDescription(
                            attachment = attachment,
                            description = newValue,
                        ),
                    )
                }
                attachmentWithDescriptionBeingEdited = null
            },
        )
    }

    if (attachmentToMove != null) {
        val items = uiState.albums.map { CustomModalBottomSheetItem(label = it.name) }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.action_move),
            items = items,
            onSelect = { idx ->
                val attachment = attachmentToMove
                attachmentToMove = null
                if (idx != null && attachment != null) {
                    val albumName = items[idx].label
                    model.reduce(
                        AlbumDetailMvi.Intent.Move(
                            attachment = attachment,
                            album = albumName,
                        ),
                    )
                }
            },
        )
    }

    if (attachmentIdToDelete != null) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete),
            onClose = { confirm ->
                val idToDelete = attachmentIdToDelete
                attachmentIdToDelete = null
                if (confirm && idToDelete != null) {
                    model.reduce(AlbumDetailMvi.Intent.Delete(idToDelete))
                }
            },
        )
    }
}

private sealed interface CustomOptions : OptionId.Custom {
    data object Move : CustomOptions
}
