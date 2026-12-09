package com.livefast.eattrash.raccoonforfriendica.feature.drawer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.AboutDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.ChangeInstanceDialog
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.navigation.BottomNavigationSection
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_switch_account
import com.livefast.eattrash.raccoonforfriendica.core.resources.announcements_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.bookmarks_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.bookmarks_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.calendar_month_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.calendar_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.campaign
import com.livefast.eattrash.raccoonforfriendica.core.resources.chatFill
import com.livefast.eattrash.raccoonforfriendica.core.resources.dashboard
import com.livefast.eattrash.raccoonforfriendica.core.resources.direct_messages_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.dns_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorite_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.favorites_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.flaky
import com.livefast.eattrash.raccoonforfriendica.core.resources.follow_requests_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.followed_hashtags_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.gallery_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.manage_circles_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.resources.node_info_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.shortcuts_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.sidebar_anonymous_message
import com.livefast.eattrash.raccoonforfriendica.core.resources.stylus_fountain_pen_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.support
import com.livefast.eattrash.raccoonforfriendica.core.resources.tag
import com.livefast.eattrash.raccoonforfriendica.core.resources.unpublished_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.workspaces_fill
import com.livefast.eattrash.raccoonforfriendica.feature.drawer.components.DrawerHeader
import com.livefast.eattrash.raccoonforfriendica.feature.drawer.components.DrawerShortcut
import com.livefast.eattrash.raccoonforfriendica.feature.drawer.switchaccount.SwitchAccountMvi
import com.livefast.eattrash.raccoonforfriendica.feature.drawer.switchaccount.SwitchAccountViewModel
import com.livefast.eattrash.raccoonforfriendica.feature.drawer.switchinstance.SwitchInstanceMvi
import com.livefast.eattrash.raccoonforfriendica.feature.drawer.switchinstance.SwitchInstanceViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerContent(modifier: Modifier = Modifier, model: DrawerMvi = metroViewModel<DrawerViewModel>()) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val drawerCoordinator = LocalUiDeps.current.drawerCoordinator
    val mainRouter = LocalUiDeps.current.mainRouter
    val scope = rememberCoroutineScope()
    var manageAccountsDialogOpened by remember { mutableStateOf(false) }
    var changeInstanceDialogOpened by remember { mutableStateOf(false) }
    var aboutDialogOpened by remember { mutableStateOf(false) }
    val successMessage = stringResource(CoreRes.string.message_success)

    fun handleAction(action: suspend () -> Unit) {
        scope.launch {
            navigationCoordinator.popUntilRoot()
            drawerCoordinator.toggleDrawer()
            delay(DELAY_EVENT)
            action()
        }
    }

    ModalDrawerSheet(modifier = modifier) {
        DrawerHeader(
            user = uiState.user,
            autoloadImages = uiState.autoloadImages,
            node = uiState.node,
            canSwitchAccount = uiState.canSwitchAccount,
            onOpenChangeInstance = {
                changeInstanceDialogOpened = true
            },
            onOpenProfile = {
                scope.launch {
                    drawerCoordinator.toggleDrawer()
                    navigationCoordinator.setCurrentSection(BottomNavigationSection.Profile)
                }
            },
            onOpenSwitchAccount = {
                manageAccountsDialogOpened = true
            },
        )

        HorizontalDivider()

        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
        ) {
            if (uiState.user == null) {
                Text(
                    modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.s),
                    text = stringResource(CoreRes.string.sidebar_anonymous_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                DrawerShortcut(
                    title = stringResource(CoreRes.string.favorites_title),
                    icon = vectorResource(CoreRes.drawable.favorite_fill),
                    onSelect = {
                        handleAction { mainRouter.openFavorites() }
                    },
                )
                DrawerShortcut(
                    title = stringResource(CoreRes.string.bookmarks_title),
                    icon = vectorResource(CoreRes.drawable.bookmarks_fill),
                    onSelect = {
                        handleAction { mainRouter.openBookmarks() }
                    },
                )
                DrawerShortcut(
                    title = stringResource(CoreRes.string.followed_hashtags_title),
                    icon = vectorResource(CoreRes.drawable.tag),
                    onSelect = {
                        handleAction { mainRouter.openFollowedHashtags() }
                    },
                )
                DrawerShortcut(
                    title = stringResource(CoreRes.string.follow_requests_title),
                    icon = vectorResource(CoreRes.drawable.flaky),
                    onSelect = {
                        handleAction { mainRouter.openFollowRequests() }
                    },
                )
                DrawerShortcut(
                    title = stringResource(CoreRes.string.manage_circles_title),
                    icon = vectorResource(CoreRes.drawable.workspaces_fill),
                    onSelect = {
                        handleAction { mainRouter.openCircles() }
                    },
                )
                if (uiState.hasAnnouncements) {
                    DrawerShortcut(
                        title = stringResource(CoreRes.string.announcements_title),
                        icon = vectorResource(CoreRes.drawable.campaign),
                        onSelect = {
                            handleAction { mainRouter.openAnnouncements() }
                        },
                    )
                }
                if (uiState.hasDirectMessages) {
                    DrawerShortcut(
                        title = stringResource(CoreRes.string.direct_messages_title),
                        icon = vectorResource(CoreRes.drawable.chatFill),
                        onSelect = {
                            handleAction { mainRouter.openDirectMessages() }
                        },
                    )
                }
                if (uiState.hasGallery) {
                    DrawerShortcut(
                        title = stringResource(CoreRes.string.gallery_title),
                        icon = vectorResource(CoreRes.drawable.dashboard),
                        onSelect = {
                            handleAction { mainRouter.openGallery() }
                        },
                    )
                }
                DrawerShortcut(
                    title = stringResource(CoreRes.string.unpublished_title),
                    icon = vectorResource(CoreRes.drawable.stylus_fountain_pen_fill),
                    onSelect = {
                        handleAction { mainRouter.openUnpublished() }
                    },
                )
                if (uiState.hasCalendar) {
                    DrawerShortcut(
                        title = stringResource(CoreRes.string.calendar_title),
                        icon = vectorResource(CoreRes.drawable.calendar_month_fill),
                        onSelect = {
                            handleAction { mainRouter.openCalendar() }
                        },
                    )
                }
                DrawerShortcut(
                    title = stringResource(CoreRes.string.shortcuts_title),
                    icon = vectorResource(CoreRes.drawable.explore_fill),
                    onSelect = {
                        handleAction { mainRouter.openShortcuts() }
                    },
                )
            }

            DrawerShortcut(
                title = stringResource(CoreRes.string.node_info_title),
                icon = vectorResource(CoreRes.drawable.dns_fill),
                onSelect = {
                    handleAction { mainRouter.openNodeInfo() }
                },
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.xs))

            DrawerShortcut(
                title = stringResource(CoreRes.string.settings_about),
                icon = vectorResource(CoreRes.drawable.support),
                onSelect = {
                    scope.launch {
                        drawerCoordinator.closeDrawer()
                    }
                    aboutDialogOpened = true
                },
            )

            DrawerShortcut(
                title = stringResource(CoreRes.string.settings_title),
                icon = vectorResource(CoreRes.drawable.settings_fill),
                onSelect = {
                    handleAction { mainRouter.openSettings() }
                },
            )
        }

        if (manageAccountsDialogOpened) {
            val viewModelStoreOwner = rememberViewModelStoreOwner()
            val switchAccountModel: SwitchAccountMvi = metroViewModel<SwitchAccountViewModel>(viewModelStoreOwner)
            val dialogUiState by switchAccountModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(switchAccountModel) {
                switchAccountModel.effects
                    .onEach { event ->
                        when (event) {
                            SwitchAccountMvi.Effect.AccountChangeSuccess -> {
                                drawerCoordinator.closeDrawer()
                                navigationCoordinator.showGlobalMessage(successMessage)
                            }
                        }
                    }.launchIn(this)
            }

            val sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
            )
            val items =
                dialogUiState.availableAccounts.map { account ->
                    CustomModalBottomSheetItem(
                        label = account.displayName.orEmpty(),
                        subtitle = account.handle,
                        leadingContent = {
                            val avatar = account.avatar.orEmpty()
                            val avatarSize = IconSize.xl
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
                                    title = account.displayName ?: account.handle,
                                )
                            }
                        },
                        trailingContent = {
                            RadioButton(
                                selected = account.active,
                                onClick = {},
                            )
                        },
                    )
                }
            CustomModalBottomSheet(
                title = stringResource(CoreRes.string.action_switch_account),
                sheetState = sheetState,
                items = items,
                onSelect = { index ->
                    manageAccountsDialogOpened = false
                    if (index != null) {
                        val accounts = dialogUiState.availableAccounts
                        if (index in accounts.indices) {
                            val selectedAccount = accounts[index]
                            switchAccountModel.reduce(SwitchAccountMvi.Intent.SwitchAccount(selectedAccount))
                        }
                    }
                },
            )
        }

        if (changeInstanceDialogOpened) {
            val viewModelStoreOwner = rememberViewModelStoreOwner()
            val switchInstanceModel: SwitchInstanceMvi =
                metroViewModel<SwitchInstanceViewModel>(viewModelStoreOwner)
            val dialogUiState by switchInstanceModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(switchInstanceModel) {
                switchInstanceModel.effects.onEach { effect ->
                    when (effect) {
                        SwitchInstanceMvi.Effect.ChangeInstanceSuccess -> {
                            changeInstanceDialogOpened = false
                            drawerCoordinator.closeDrawer()
                            navigationCoordinator.showGlobalMessage(successMessage)
                        }
                    }
                }.launchIn(this)
            }

            ChangeInstanceDialog(
                validationInProgress = dialogUiState.validationInProgress,
                validationError = dialogUiState.nodeError,
                onClose = {
                    switchInstanceModel.reduce(SwitchInstanceMvi.Intent.Reset)
                    changeInstanceDialogOpened = false
                },
                onSubmit = { value ->
                    switchInstanceModel.reduce(SwitchInstanceMvi.Intent.Submit(value))
                },
            )
        }

        if (aboutDialogOpened) {
            AboutDialog(
                onClose = {
                    aboutDialogOpened = false
                },
            )
        }
    }
}

private val DELAY_EVENT = 300.milliseconds
