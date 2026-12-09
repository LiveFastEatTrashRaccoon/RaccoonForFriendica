package com.livefast.eattrash.raccoonforfriendica.feature.imagedetail

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.VideoPlayer
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ZoomableImage
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_download
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_share
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.aspect_ratio
import com.livefast.eattrash.raccoonforfriendica.core.resources.content_scale_fill_height
import com.livefast.eattrash.raccoonforfriendica.core.resources.content_scale_fill_width
import com.livefast.eattrash.raccoonforfriendica.core.resources.content_scale_fit
import com.livefast.eattrash.raccoonforfriendica.core.resources.content_scale_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.download
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.resources.share
import com.livefast.eattrash.raccoonforfriendica.core.resources.share_as_file
import com.livefast.eattrash.raccoonforfriendica.core.resources.share_as_url
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageDetailScreen(
    urls: List<String>,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0,
    videoIndices: List<Int> = emptyList(),
) {
    val model: ImageDetailMvi = assistedMetroViewModel<ImageDetailViewModel>(
        extras = ImageDetailViewModel.getExtras(
            urls = urls,
            initialIndex = initialIndex,
        ),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val drawerCoordinator = LocalUiDeps.current.drawerCoordinator
    val sharedTransitionScope = LocalUiDeps.current.navigationCoordinator.getSharedTransitionScope()
    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
    val pagerState =
        rememberPagerState(
            initialPage = initialIndex,
            pageCount = { urls.size },
        )
    var shareModeBottomSheetOpened by remember { mutableStateOf(false) }
    var scaleModeBottomSheetOpened by remember { mutableStateOf(false) }
    val successMessage = stringResource(CoreRes.string.message_success)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    val isVideo = videoIndices.contains(uiState.currentIndex)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .onEach {
                model.reduce(ImageDetailMvi.Intent.ChangeIndex(it))
            }.launchIn(this)
    }

    LaunchedEffect(model) {
        model.effects
            .onEach {
                when (it) {
                    ImageDetailMvi.Effect.ShareSuccess ->
                        snackbarHostState.showSnackbar(successMessage)

                    ImageDetailMvi.Effect.ShareFailure ->
                        snackbarHostState.showSnackbar(errorMessage)
                }
            }.launchIn(this)
    }
    DisposableEffect(drawerCoordinator) {
        drawerCoordinator.setGesturesEnabled(false)
        onDispose {
            drawerCoordinator.setGesturesEnabled(true)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar =
        {
            TopAppBar(
                windowInsets = TopAppBarDefaults.windowInsets.optimizedForLargeScreens(),
                title = {
                    Text(
                        text =
                        buildString {
                            if (urls.size > 1) {
                                append(uiState.currentIndex + 1)
                                append("/")
                                append(urls.size)
                            }
                        },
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
                    IconButton(
                        onClick = {
                            model.reduce(ImageDetailMvi.Intent.SaveToGallery)
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.download),
                            contentDescription = stringResource(CoreRes.string.action_download),
                        )
                    }
                    IconButton(
                        onClick = {
                            shareModeBottomSheetOpened = true
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.share),
                            contentDescription = stringResource(CoreRes.string.action_share),
                        )
                    }
                    if (!isVideo) {
                        IconButton(
                            onClick = {
                                scaleModeBottomSheetOpened = true
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.aspect_ratio),
                                contentDescription = stringResource(CoreRes.string.content_scale_title),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost =
        {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
    ) { padding ->
        Box(
            modifier =
            Modifier
                .padding(top = padding.calculateTopPadding())
                .fillMaxSize()
                .background(Color.Black),
        ) {
            HorizontalPager(
                modifier = Modifier.fillMaxSize(),
                state = pagerState,
                beyondViewportPageCount = 1,
            ) { index ->
                val url = urls.getOrNull(index)
                Box {
                    if (!url.isNullOrEmpty()) {
                        if (isVideo) {
                            VideoPlayer(
                                url = url,
                                muted = false,
                            )
                        } else {
                            with(sharedTransitionScope) {
                                ZoomableImage(
                                    modifier = Modifier.then(
                                        if (urls.size == 1) {
                                            Modifier.sharedBounds(
                                                sharedContentState = rememberSharedContentState(key = urls.first()),
                                                animatedVisibilityScope = animatedVisibilityScope,
                                                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                                    url = url,
                                    contentScale = uiState.contentScale,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.loading) {
            ProgressHud()
        }

        if (scaleModeBottomSheetOpened) {
            CustomModalBottomSheet(
                title = stringResource(CoreRes.string.content_scale_title),
                items =
                listOf(
                    CustomModalBottomSheetItem(
                        label = stringResource(CoreRes.string.content_scale_fit),
                    ),
                    CustomModalBottomSheetItem(
                        label = stringResource(CoreRes.string.content_scale_fill_width),
                    ),
                    CustomModalBottomSheetItem(
                        label = stringResource(CoreRes.string.content_scale_fill_height),
                    ),
                ),
                onSelect = { index ->
                    scaleModeBottomSheetOpened = false
                    if (index != null) {
                        model.reduce(
                            ImageDetailMvi.Intent.ChangeContentScale(
                                when (index) {
                                    1 -> ContentScale.FillWidth
                                    2 -> ContentScale.FillHeight
                                    else -> ContentScale.Fit
                                },
                            ),
                        )
                    }
                },
            )
        }

        if (shareModeBottomSheetOpened) {
            CustomModalBottomSheet(
                title = stringResource(CoreRes.string.action_share),
                items =
                listOf(
                    CustomModalBottomSheetItem(
                        label = stringResource(CoreRes.string.share_as_url),
                    ),
                    CustomModalBottomSheetItem(
                        label = stringResource(CoreRes.string.share_as_file),
                    ),
                ),
                onSelect = { index ->
                    shareModeBottomSheetOpened = false
                    if (index != null) {
                        model.reduce(
                            when (index) {
                                1 -> ImageDetailMvi.Intent.ShareAsFile
                                else -> ImageDetailMvi.Intent.ShareAsUrl
                            },
                        )
                    }
                },
            )
        }
    }
}
