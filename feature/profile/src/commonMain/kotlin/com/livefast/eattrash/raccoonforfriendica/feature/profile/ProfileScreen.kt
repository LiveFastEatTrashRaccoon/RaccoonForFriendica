package com.livefast.eattrash.raccoonforfriendica.feature.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete_account
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_logout
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_side_menu
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_switch_account
import com.livefast.eattrash.raccoonforfriendica.core.resources.add_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.change_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.logout
import com.livefast.eattrash.raccoonforfriendica.core.resources.menu
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.resources.section_title_profile
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.AccountModel
import com.livefast.eattrash.raccoonforfriendica.feature.profile.delete.DeleteAccountMvi
import com.livefast.eattrash.raccoonforfriendica.feature.profile.delete.DeleteAccountViewModel
import com.livefast.eattrash.raccoonforfriendica.feature.profile.loginintro.LoginIntroScreen
import com.livefast.eattrash.raccoonforfriendica.feature.profile.myaccount.MyAccountMvi
import com.livefast.eattrash.raccoonforfriendica.feature.profile.myaccount.MyAccountScreen
import com.livefast.eattrash.raccoonforfriendica.feature.profile.switchaccount.SwitchAccountMvi
import com.livefast.eattrash.raccoonforfriendica.feature.profile.switchaccount.SwitchAccountViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    model: ProfileMvi,
    myAccountModel: MyAccountMvi,
    modifier: Modifier = Modifier,
    myAccountLazyListState: LazyListState = rememberLazyListState(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val scope = rememberCoroutineScope()
    val drawerCoordinator = LocalUiDeps.current.drawerCoordinator
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val successMessage = stringResource(CoreRes.string.message_success)
    var confirmLogoutDialogOpened by remember { mutableStateOf(false) }
    var manageAccountsDialogOpened by remember { mutableStateOf(false) }
    var confirmDeleteAccount by remember { mutableStateOf<AccountModel?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = stringResource(CoreRes.string.section_title_profile),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (isWidthSizeClassBelow(WindowWidthSizeClass.Expanded)) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerCoordinator.toggleDrawer()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.menu),
                                contentDescription = stringResource(CoreRes.string.action_open_side_menu),
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            manageAccountsDialogOpened = true
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.change_circle),
                            contentDescription = stringResource(CoreRes.string.action_switch_account),
                        )
                    }
                    if (uiState.currentUserId != null) {
                        IconButton(
                            onClick = {
                                confirmLogoutDialogOpened = true
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.logout),
                                contentDescription = stringResource(CoreRes.string.action_logout),
                            )
                        }
                    }
                },
            )
        },
        content = { padding ->
            Box(
                modifier =
                Modifier
                    .padding(padding)
                    .then(
                        if (uiState.hideNavigationBarWhileScrolling) {
                            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                if (uiState.currentUserId != null) {
                    MyAccountScreen(
                        model = myAccountModel,
                        lazyListState = myAccountLazyListState,
                        topAppBarState = topAppBarState,
                    )
                } else {
                    LoginIntroScreen()
                }
            }
        },
    )

    if (manageAccountsDialogOpened) {
        val viewModelStoreOwner = rememberViewModelStoreOwner()
        val switchAccountModel: SwitchAccountMvi = metroViewModel<SwitchAccountViewModel>(viewModelStoreOwner)
        val dialogUiState by switchAccountModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(switchAccountModel) {
            switchAccountModel.effects.onEach { effect ->
                when (effect) {
                    SwitchAccountMvi.Effect.AccountChangeSuccess -> {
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
            } +
                CustomModalBottomSheetItem(
                    label = stringResource(CoreRes.string.action_add_new),
                    leadingContent = {
                        IconButton(
                            onClick = {},
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.add_circle),
                                contentDescription = stringResource(CoreRes.string.action_add_new),
                            )
                        }
                    },
                )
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
                    } else {
                        switchAccountModel.reduce(SwitchAccountMvi.Intent.AddAccount)
                    }
                }
            },
            onLongPress = { index ->
                manageAccountsDialogOpened = false
                val selectedAccount = dialogUiState.availableAccounts[index]
                if (!selectedAccount.active) {
                    confirmDeleteAccount = selectedAccount
                }
            },
        )
    }

    if (confirmDeleteAccount != null) {
        val viewModelStoreOwner = rememberViewModelStoreOwner()
        val deleteAccountModel: DeleteAccountMvi = metroViewModel<DeleteAccountViewModel>(viewModelStoreOwner)
        LaunchedEffect(deleteAccountModel) {
            deleteAccountModel.effects.onEach { effect ->
                when (effect) {
                    DeleteAccountMvi.Effect.Success -> {
                        confirmDeleteAccount = null
                    }
                }
            }.launchIn(this)
        }
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_delete_account),
            onClose = { confirm ->
                val account = confirmDeleteAccount
                if (confirm && account != null) {
                    deleteAccountModel.reduce(DeleteAccountMvi.Intent.Submit(account))
                }
            },
        )
    }

    if (confirmLogoutDialogOpened) {
        CustomConfirmDialog(
            title = stringResource(CoreRes.string.action_logout),
            onClose = { confirm ->
                confirmLogoutDialogOpened = false
                if (confirm) {
                    model.reduce(ProfileMvi.Intent.Logout)
                }
            },
        )
    }

    if (uiState.loading) {
        ProgressHud()
    }
}
