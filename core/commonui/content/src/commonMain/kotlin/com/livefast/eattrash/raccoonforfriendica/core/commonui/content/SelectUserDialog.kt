package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ListLoadingIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SearchField
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_search_initial_empty
import com.livefast.eattrash.raccoonforfriendica.core.resources.select_user_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.select_user_search_placeholder
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.getAnimatedDots
import com.livefast.eattrash.raccoonforfriendica.core.utils.isNearTheEnd
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@Composable
fun SelectUserDialog(
    modifier: Modifier = Modifier,
    users: List<UserModel> = emptyList(),
    loading: Boolean = false,
    canFetchMore: Boolean = false,
    autoloadImages: Boolean = true,
    onLoadMoreUsers: (() -> Unit)? = null,
    onSearch: ((String) -> Unit)? = null,
    onClose: ((UserModel?) -> Unit)? = null,
) {
    val searchTextFieldState = rememberTextFieldState()
    val currentOnSearch by rememberUpdatedState(onSearch)
    val noUsersDebounced by
        snapshotFlow { users }
            .drop(1)
            .map { it.isEmpty() }
            .debounce(250.milliseconds)
            .collectAsStateWithLifecycle(initialValue = false)

    LaunchedEffect(searchTextFieldState) {
        snapshotFlow { searchTextFieldState.text.toString() }.drop(1).collect {
            currentOnSearch?.invoke(it)
        }
    }

    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke(null)
        },
    ) {
        Column(
            modifier =
            Modifier
                .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
                .padding(Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                text = stringResource(CoreRes.string.select_user_dialog_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(Spacing.s))

            SearchField(
                backgroundColor = MaterialTheme.colorScheme.surfaceColorAtElevation(20.dp),
                hint = stringResource(CoreRes.string.select_user_search_placeholder),
                textFieldState = searchTextFieldState,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))

            SelectUserDialogList(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                users = users,
                isQueryEmpty = searchTextFieldState.text.isEmpty(),
                noUsersDebounced = noUsersDebounced,
                loading = loading,
                canFetchMore = canFetchMore,
                autoloadImages = autoloadImages,
                onSelectUser = { user -> onClose?.invoke(user) },
                onLoadMoreUsers = onLoadMoreUsers,
            )
        }
    }
}

@Composable
private fun SelectUserDialogList(
    users: List<UserModel>,
    isQueryEmpty: Boolean,
    noUsersDebounced: Boolean,
    loading: Boolean,
    canFetchMore: Boolean,
    autoloadImages: Boolean,
    onSelectUser: (UserModel) -> Unit,
    modifier: Modifier = Modifier,
    onLoadMoreUsers: (() -> Unit)? = null,
) {
    LazyColumn(modifier = modifier) {
        if (!loading && users.isEmpty()) {
            if (isQueryEmpty || noUsersDebounced) {
                item {
                    SelectUserEmptyState(isQueryEmpty = isQueryEmpty)
                }
            }
        }

        itemsIndexed(users) { idx, user ->
            UserResultItem(
                user = user,
                autoloadImages = autoloadImages,
                onClick = { onSelectUser(user) },
            )

            val isNearTheEnd = idx.isNearTheEnd(users)
            if (isNearTheEnd && !loading && canFetchMore) {
                onLoadMoreUsers?.invoke()
            }
        }

        if (loading && canFetchMore) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    ListLoadingIndicator()
                }
            }
        }
    }
}

@Composable
private fun SelectUserEmptyState(isQueryEmpty: Boolean, modifier: Modifier = Modifier) {
    if (isQueryEmpty) {
        val animatingPart = getAnimatedDots()
        Text(
            modifier =
            modifier
                .fillMaxWidth()
                .padding(top = Spacing.s, start = Spacing.s),
            text = "🔦 ${stringResource(CoreRes.string.message_search_initial_empty)}$animatingPart",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    } else {
        Text(
            modifier = modifier.fillMaxWidth().padding(top = Spacing.s),
            text = stringResource(CoreRes.string.message_empty_list),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun UserResultItem(
    user: UserModel,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val avatar = user.avatar.orEmpty()
    val avatarSize = IconSize.m
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Row(
        modifier =
        modifier
            .clip(
                shape = RoundedCornerShape(CornerSize.xxl),
            )
            .then(
                onClick?.let {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication =
                        ripple(
                            color = MaterialTheme.colorScheme.onBackground.copy(0.5f),
                        ),
                        onClick = it,
                    )
                } ?: Modifier,
            )
            .padding(Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (avatar.isNotEmpty() && autoloadImages) {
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
                title = user.displayName ?: user.handle ?: "?",
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            TextWithCustomEmojis(
                text = (user.displayName ?: user.username).orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = fullColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                emojis = user.emojis,
                autoloadImages = autoloadImages,
                onClick = onClick,
            )
            Text(
                text = user.handle.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = ancillaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
