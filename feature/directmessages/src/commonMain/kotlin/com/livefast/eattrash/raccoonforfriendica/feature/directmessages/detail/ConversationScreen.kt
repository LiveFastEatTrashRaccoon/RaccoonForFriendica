package com.livefast.eattrash.raccoonforfriendica.feature.directmessages.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TextWithCustomEmojis
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_submit
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.follow_required_message
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_conversation
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.send
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getDurationFromDateToNow
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.DirectMessageModel
import com.livefast.eattrash.raccoonforfriendica.feature.directmessages.components.MessageItem
import com.livefast.eattrash.raccoonforfriendica.feature.directmessages.components.MessageItemPlaceholder
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.math.abs

@Composable
fun ConversationScreen(otherUserId: String, parentUri: String, modifier: Modifier = Modifier) {
    val model: ConversationMvi = assistedMetroViewModel<ConversationViewModel>(
        extras = ConversationViewModel.getExtras(
            otherUserId = otherUserId,
            parentUri = parentUri,
        ),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val textFieldState = rememberTextFieldState()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val otherUserName = uiState.otherUser?.let { it.displayName ?: it.username }.orEmpty()
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val followRequiredMessage = stringResource(CoreRes.string.follow_required_message)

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
                    ConversationMvi.Effect.BackToTop -> goBackToTop()
                    ConversationMvi.Effect.Failure -> snackbarHostState.showSnackbar(genericError)
                    ConversationMvi.Effect.FollowUserRequired -> snackbarHostState.showSnackbar(followRequiredMessage)
                    ConversationMvi.Effect.Success -> textFieldState.clearText()
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier =
        modifier
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .safeImePadding(),
        topBar = {
            TopAppBar(
                modifier = Modifier.clickableWithoutFocus { scope.launch { goBackToTop() } },
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    ) {
                        val avatar = uiState.otherUser?.avatar.orEmpty()
                        val avatarSize = IconSize.l
                        if (avatar.isNotEmpty() && uiState.autoloadImages) {
                            CustomImage(
                                modifier =
                                Modifier
                                    .size(avatarSize)
                                    .clip(RoundedCornerShape(avatarSize / 2)),
                                url = avatar,
                                quality = FilterQuality.Low,
                                contentScale = ContentScale.FillBounds,
                            )
                        } else {
                            PlaceholderImage(
                                size = avatarSize,
                                title = otherUserName,
                            )
                        }
                        TextWithCustomEmojis(
                            text = otherUserName,
                            emojis = uiState.otherUser?.emojis.orEmpty(),
                            autoloadImages = uiState.autoloadImages,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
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
        bottomBar = {
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = Spacing.s,
                        end = Spacing.s,
                        start = Spacing.s,
                        bottom = Spacing.s,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                    ),
                    state = textFieldState,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 3),
                )
                FilledIconButton(
                    onClick = {
                        model.reduce(ConversationMvi.Intent.Submit(textFieldState.text.toString()))
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.send),
                        contentDescription = stringResource(CoreRes.string.action_submit),
                    )
                }
            }
        },
    ) { padding ->
        PullToRefreshBox(
            modifier =
            Modifier
                .padding(padding)
                .fillMaxSize(),
            isRefreshing = uiState.refreshing,
            onRefresh = {
                model.reduce(ConversationMvi.Intent.Refresh)
            },
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                if (uiState.initial) {
                    val placeholderCount = 10
                    items(placeholderCount) { idx ->
                        MessageItemPlaceholder(
                            isMyMessage = idx % 2 == 0,
                            height =
                            when (idx % 3) {
                                1 -> 80.dp
                                2 -> 100.dp
                                else -> 50.dp
                            },
                            isLastOfSequence = false,
                            isFirstOfSequence = false,
                        )
                    }
                }

                val shouldShowEmptyMessage = uiState.run {
                    !initial && !refreshing && !loading && items.isEmpty() && otherUserName.isNotEmpty()
                }
                if (shouldShowEmptyMessage) {
                    item {
                        Box(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = Spacing.m,
                                    start = Spacing.s,
                                    end = Spacing.s,
                                ).border(
                                    width = Dp.Hairline,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    shape = RoundedCornerShape(CornerSize.xl),
                                ).background(
                                    color =
                                    MaterialTheme.colorScheme.surfaceColorAtElevation(
                                        5.dp,
                                    ),
                                    shape = RoundedCornerShape(CornerSize.xl),
                                ).padding(Spacing.m),
                            contentAlignment = Alignment.Center,
                        ) {
                            TextWithCustomEmojis(
                                text =
                                buildString {
                                    append(stringResource(CoreRes.string.message_empty_conversation))
                                    append(" ")
                                    append(otherUserName)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                emojis = uiState.otherUser?.emojis.orEmpty(),
                                autoloadImages = uiState.autoloadImages,
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = uiState.items,
                    key = { _, msg -> "conversation-${msg.id}" },
                ) { idx, message ->
                    val moreThan5MinutesFromPrevious =
                        isTimeBetweenMessagesAboveThreshold(
                            current = message,
                            other = uiState.items.getOrNull(idx - 1),
                        )
                    val moreThan5MinutesFromNext =
                        isTimeBetweenMessagesAboveThreshold(
                            current = message,
                            other = uiState.items.getOrNull(idx + 1),
                        )
                    // these checks look inverted because the LazyColumn has reverseLayout = true
                    val isFirst =
                        idx >= uiState.items.lastIndex ||
                            uiState.items[idx + 1].sender?.id != message.sender?.id ||
                            moreThan5MinutesFromNext
                    val isLast =
                        idx == 0 ||
                            uiState.items[idx - 1].sender?.id != message.sender?.id ||
                            moreThan5MinutesFromPrevious

                    MessageItem(
                        message = message,
                        isMyMessage = message.sender?.id == uiState.currentUser?.id,
                        isLastOfSequence = isLast,
                        isFirstOfSequence = isFirst,
                        withDate = isLast,
                    )

                    val canFetchMore = uiState.run { !initial && !loading && canFetchMore }
                    val isNearTheEnd = idx.isNearTheEnd(uiState.items)
                    if (isNearTheEnd && canFetchMore) {
                        model.reduce(ConversationMvi.Intent.LoadNextPage)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(Spacing.xl))
                }
            }
        }
    }
}

private fun isTimeBetweenMessagesAboveThreshold(
    current: DirectMessageModel,
    other: DirectMessageModel?,
    thresholdSeconds: Long = 300,
): Boolean {
    val ref1 =
        current.created
            ?.let { getDurationFromDateToNow(it) }
            ?.inWholeSeconds ?: return false
    val ref2 =
        other
            ?.created
            ?.let { getDurationFromDateToNow(it) }
            ?.inWholeSeconds ?: return false
    return abs(ref1 - ref2) > thresholdSeconds
}
