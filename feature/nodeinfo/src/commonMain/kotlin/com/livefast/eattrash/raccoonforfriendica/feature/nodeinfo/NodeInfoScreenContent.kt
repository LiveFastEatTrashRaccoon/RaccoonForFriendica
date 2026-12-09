package com.livefast.eattrash.raccoonforfriendica.feature.nodeinfo

import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.ContentBody
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.ContentTitle
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.GenericPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsHeader
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.TextWithCustomEmojis
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.UserItemPlaceholder
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_detail
import com.livefast.eattrash.raccoonforfriendica.core.resources.alternate_email
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.change_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.change_node_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.chevron_forward
import com.livefast.eattrash.raccoonforfriendica.core.resources.info
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_other
import com.livefast.eattrash.raccoonforfriendica.core.resources.node_info_section_contact
import com.livefast.eattrash.raccoonforfriendica.core.resources.node_info_section_rules
import com.livefast.eattrash.raccoonforfriendica.core.resources.node_info_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.sdk
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_app_version
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_header_general
import com.livefast.eattrash.raccoonforfriendica.core.resources.shield
import com.livefast.eattrash.raccoonforfriendica.core.resources.short_unavailable
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RuleModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
@VisibleForTesting
internal fun NodeInfoScreenContent(
    uiState: NodeInfoMvi.State,
    modifier: Modifier = Modifier,
    onOpenChangeInstance: (() -> Unit)? = null,
) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val mainRouter = LocalUiDeps.current.mainRouter
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    suspend fun goBackToTop() {
        safeCallSuspend {
            lazyListState.scrollToItem(0)
            topAppBarState.heightOffset = 0f
            topAppBarState.contentOffset = 0f
        }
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
                        text = stringResource(CoreRes.string.node_info_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                    if (!uiState.isLogged) {
                        IconButton(
                            onClick = {
                                onOpenChangeInstance?.invoke()
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.change_circle),
                                contentDescription = stringResource(CoreRes.string.change_node_dialog_title),
                            )
                        }
                    }
                },
            )
        },
        content = { padding ->
            LazyColumn(
                modifier =
                Modifier
                    .testTag(NodeInfoTestTags.COLUMN)
                    .padding(padding)
                    .fillMaxWidth()
                    .then(
                        if (uiState.hideNavigationBarWhileScrolling) {
                            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        } else {
                            Modifier.Companion
                        },
                    ),
                state = lazyListState,
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                val info = uiState.info
                if (info == null) {
                    item {
                        UserItemPlaceholder(
                            modifier = Modifier.padding(horizontal = Spacing.s).fillMaxWidth(),
                            withRelationshipButton = false,
                        )
                    }
                    item {
                        GenericPlaceholder(
                            height = 60.dp,
                            modifier = Modifier.padding(horizontal = Spacing.s).fillMaxWidth(),
                        )
                        GenericPlaceholder(
                            modifier = Modifier.padding(horizontal = Spacing.s).fillMaxWidth(),
                        )
                    }
                    item {
                        UserItemPlaceholder(
                            modifier = Modifier.padding(horizontal = Spacing.s).fillMaxWidth(),
                            withRelationshipButton = false,
                        )
                    }
                    items(5) {
                        GenericPlaceholder(
                            height = 60.dp,
                            modifier = Modifier.padding(horizontal = Spacing.s).fillMaxWidth(),
                        )
                    }
                } else {
                    item {
                        HeaderItem(
                            modifier = Modifier.padding(horizontal = Spacing.s),
                            thumbnail = info.thumbnail,
                            uri = info.uri,
                            autoloadImages = uiState.autoloadImages,
                        )
                    }

                    item {
                        SettingsHeader(
                            title = stringResource(CoreRes.string.settings_header_general),
                            icon = vectorResource(CoreRes.drawable.info),
                        )
                    }

                    val title = info.title
                    if (title != null) {
                        item {
                            ContentTitle(
                                modifier = Modifier.padding(horizontal = Spacing.m),
                                content = title,
                                autoloadImages = uiState.autoloadImages,
                                onOpenUrl = {
                                    uriHandler.openUri(it)
                                },
                            )
                        }
                    }

                    val description = info.description
                    if (description != null) {
                        item {
                            ContentBody(
                                modifier = Modifier.padding(horizontal = Spacing.m),
                                content = description,
                                autoloadImages = uiState.autoloadImages,
                                onOpenUrl = {
                                    uriHandler.openUri(it)
                                },
                            )
                        }
                    }

                    val contact = info.contact
                    if (contact != null) {
                        item {
                            SettingsHeader(
                                title = stringResource(CoreRes.string.node_info_section_contact),
                                icon = vectorResource(CoreRes.drawable.alternate_email),
                            )
                            ContactUserItem(
                                modifier =
                                Modifier.padding(
                                    top = Spacing.xs,
                                    start = Spacing.s,
                                    end = Spacing.s,
                                ),
                                user = contact,
                                autoloadImages = uiState.autoloadImages,
                                onClick = {
                                    mainRouter.openUserDetail(contact)
                                },
                            )
                        }
                    }

                    val rules = uiState.info.rules
                    if (rules.isNotEmpty()) {
                        item {
                            SettingsHeader(
                                title = stringResource(CoreRes.string.node_info_section_rules),
                                icon = vectorResource(CoreRes.drawable.shield),
                            )
                        }
                        items(rules) { rule ->
                            RuleItem(
                                modifier = Modifier.padding(horizontal = Spacing.m),
                                rule = rule,
                                onOpenUrl = {
                                    uriHandler.openUri(it)
                                },
                            )
                        }
                    }

                    item {
                        SettingsHeader(
                            title = stringResource(CoreRes.string.item_other),
                            icon = vectorResource(CoreRes.drawable.sdk),
                        )
                    }

                    item {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_about_app_version),
                            value =
                            uiState.info.version
                                ?: stringResource(CoreRes.string.short_unavailable),
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(Spacing.xxl))
                    }
                }
            }
        },
    )
}

@Composable
private fun HeaderItem(
    thumbnail: String?,
    uri: String?,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
) {
    val thumbnailSize = IconSize.xl
    val fullColor = MaterialTheme.colorScheme.onBackground

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!thumbnail.isNullOrEmpty() && autoloadImages) {
            CustomImage(
                modifier =
                Modifier
                    .size(thumbnailSize)
                    .clip(RoundedCornerShape(thumbnailSize / 2)),
                url = thumbnail,
                quality = FilterQuality.Low,
                contentScale = ContentScale.FillBounds,
            )
        } else {
            PlaceholderImage(
                size = thumbnailSize,
                title = uri ?: "?",
            )
        }

        Text(
            text = uri.orEmpty().uppercase(),
            style = MaterialTheme.typography.bodyLarge,
            color = fullColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ContactUserItem(
    user: UserModel,
    modifier: Modifier = Modifier,
    autoloadImages: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val avatar = user.avatar.orEmpty()
    val avatarSize = IconSize.m
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(CornerSize.xl),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
    ) {
        Row(
            modifier =
            Modifier.then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier)
                .padding(
                    start = Spacing.m,
                    end = Spacing.s,
                    top = Spacing.s,
                    bottom = Spacing.s,
                ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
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
                modifier = Modifier.weight(1f).padding(vertical = Spacing.s),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                val title = (user.displayName ?: user.username).orEmpty()
                val subtitle = user.handle.orEmpty()
                if (title.isNotBlank()) {
                    TextWithCustomEmojis(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        emojis = user.emojis,
                        color = fullColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoloadImages = autoloadImages,
                    )
                }
                if (subtitle.isNotBlank()) {
                    Text(
                        text = user.handle.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ancillaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Icon(
                modifier = Modifier.size(IconSize.s),
                imageVector = vectorResource(CoreRes.drawable.chevron_forward),
                contentDescription = stringResource(CoreRes.string.action_open_detail),
            )
        }
    }
}

@Composable
private fun RuleItem(rule: RuleModel, modifier: Modifier = Modifier, onOpenUrl: ((String) -> Unit)? = null) {
    ContentBody(
        modifier = modifier,
        content = rule.text,
        onOpenUrl = onOpenUrl,
    )
}

internal object NodeInfoTestTags {
    const val COLUMN = "column"
}
