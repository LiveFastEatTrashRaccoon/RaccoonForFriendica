package com.livefast.eattrash.raccoonforfriendica.feature.profile.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.EditFieldItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.InsertEmojiBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsHeader
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsImageInfo
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsSwitchRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.l10n.LocalStrings
import com.livefast.eattrash.raccoonforfriendica.core.resources.LocalResources
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.clickableWithoutFocus
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuotePolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toReadableName
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(modifier: Modifier = Modifier, model: EditProfileMvi = metroViewModel<EditProfileViewModel>()) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val galleryHelper = LocalUiDeps.current.galleryHelper
    val uriHandler = LocalUriHandler.current
    val genericError = LocalStrings.current.messageGenericError
    val messageSuccess = LocalStrings.current.messageSuccess
    var confirmBackWithUnsavedChangesDialog by remember { mutableStateOf(false) }
    var openAvatarPicker by remember { mutableStateOf(false) }
    var openHeaderPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val displayNameState = rememberTextFieldState(initialText = uiState.displayName)
    val bioState = rememberTextFieldState(initialText = uiState.bio)
    var textFieldsInitialized by rememberSaveable { mutableStateOf(!uiState.initial) }
    var displayNameFocused by remember { mutableStateOf(false) }
    var insertEmojiModalOpen by remember { mutableStateOf(false) }
    var quotePolicyBottomSheetOpen by remember { mutableStateOf(false) }
    val navState = rememberNavigationEventState(NavigationEventInfo.None)

    LaunchedEffect(uiState.initial) {
        if (!uiState.initial && !textFieldsInitialized) {
            displayNameState.setTextAndPlaceCursorAtEnd(uiState.displayName)
            bioState.setTextAndPlaceCursorAtEnd(uiState.bio)
            textFieldsInitialized = true
        }
    }

    LaunchedEffect(model, displayNameState) {
        snapshotFlow { displayNameState.text.toString() }
            .drop(1)
            .collect { value ->
                model.reduce(EditProfileMvi.Intent.ChangeDisplayName(value))
            }
    }

    LaunchedEffect(model, bioState) {
        snapshotFlow { bioState.text.toString() }
            .drop(1)
            .collect { value ->
                model.reduce(EditProfileMvi.Intent.ChangeBio(value))
            }
    }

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
                    EditProfileMvi.Effect.Failure ->
                        snackbarHostState.showSnackbar(genericError)

                    EditProfileMvi.Effect.Success ->
                        snackbarHostState.showSnackbar(messageSuccess)

                    is EditProfileMvi.Effect.OpenUrl ->
                        uriHandler.openUri(event.url)
                }
            }.launchIn(this)
    }

    NavigationBackHandler(
        state = navState,
        isBackEnabled = uiState.hasUnsavedChanges,
        onBackCompleted = {
            scope.launch {
                confirmBackWithUnsavedChangesDialog = true
            }
        },
    )

    Scaffold(
        modifier = modifier.safeImePadding(),
        topBar = {
            TopAppBar(
                modifier = Modifier.clickableWithoutFocus { scope.launch { goBackToTop() } },
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = LocalStrings.current.editProfileTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                if (uiState.hasUnsavedChanges) {
                                    confirmBackWithUnsavedChangesDialog = true
                                } else {
                                    navigationCoordinator.pop()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = LocalResources.current.arrowBack,
                                contentDescription = LocalStrings.current.actionGoBack,
                            )
                        }
                    }
                },
                actions = {
                    val options =
                        buildList {
                            if (uiState.availableEmojis.isNotEmpty()) {
                                this +=
                                    CustomOptions.InsertCustomEmoji.toOption(
                                        label = LocalStrings.current.insertEmojiTitle,
                                    )
                            }
                            this +=
                                CustomOptions.DeleteAccount.toOption(
                                    label =
                                    buildString {
                                        append(LocalStrings.current.actionDeleteAccount)
                                        append(" (")
                                        append(LocalStrings.current.urlOpeningModeExternal)
                                        append(")")
                                    },
                                )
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
                                    imageVector = LocalResources.current.moreVert,
                                    contentDescription = LocalStrings.current.actionOpenOptions,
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
                                                CustomOptions.InsertCustomEmoji ->
                                                    insertEmojiModalOpen = true

                                                CustomOptions.DeleteAccount -> {
                                                    model.reduce(
                                                        EditProfileMvi.Intent.DeleteAccount,
                                                    )
                                                }

                                                else -> Unit
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        enabled = uiState.hasUnsavedChanges,
                        onClick = {
                            model.reduce(EditProfileMvi.Intent.Submit)
                        },
                    ) {
                        Text(text = LocalStrings.current.buttonSave)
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
        LazyColumn(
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
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            item {
                SettingsHeader(
                    icon = LocalResources.current.accountCircleFill,
                    title = LocalStrings.current.editProfileSectionPersonal,
                )
            }
            item {
                OutlinedTextField(
                    modifier =
                    Modifier
                        .padding(horizontal = Spacing.s)
                        .fillMaxWidth()
                        .onFocusChanged {
                            if (it.hasFocus) {
                                displayNameFocused = true
                            }
                        },
                    label = {
                        Text(text = LocalStrings.current.editProfileItemDisplayName)
                    },
                    state = displayNameState,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                    ),
                    onKeyboardAction = {
                        focusManager.moveFocus(FocusDirection.Down)
                    },
                )
            }
            item {
                OutlinedTextField(
                    modifier =
                    Modifier
                        .padding(horizontal = Spacing.s)
                        .fillMaxWidth()
                        .height(200.dp)
                        .onFocusChanged {
                            if (it.hasFocus) {
                                displayNameFocused = false
                            }
                        },
                    label = {
                        Text(text = LocalStrings.current.editProfileItemBio)
                    },
                    state = bioState,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                    ),
                    onKeyboardAction = {
                        focusManager.moveFocus(FocusDirection.Down)
                    },
                )
            }

            item {
                SettingsHeader(
                    icon = LocalResources.current.image,
                    title = LocalStrings.current.editProfileSectionImages,
                )
            }
            item {
                val avatarSize = IconSize.xxl
                SettingsImageInfo(
                    title = LocalStrings.current.editProfileItemAvatar,
                    imageModifier =
                    Modifier
                        .size(avatarSize)
                        .clip(RoundedCornerShape(avatarSize / 2)),
                    url = uiState.avatar,
                    autoloadImages = uiState.autoloadImages,
                    bytes = uiState.avatarBytes,
                    onEdit = {
                        openAvatarPicker = true
                    },
                )
            }
            item {
                SettingsImageInfo(
                    title = LocalStrings.current.editProfileItemHeader,
                    imageModifier = Modifier.fillMaxWidth().aspectRatio(3.5f),
                    contentScale = ContentScale.Crop,
                    url = uiState.header,
                    autoloadImages = uiState.autoloadImages,
                    bytes = uiState.headerBytes,
                    onEdit = {
                        openHeaderPicker = true
                    },
                )
            }

            item {
                SettingsHeader(
                    icon = LocalResources.current.viewAgenda,
                    title = LocalStrings.current.editProfileSectionFields,
                    rightButton = {
                        IconButton(
                            enabled = uiState.canAddFields,
                            onClick = {
                                model.reduce(EditProfileMvi.Intent.AddField)
                            },
                        ) {
                            Icon(
                                imageVector = LocalResources.current.addCircle,
                                contentDescription = LocalStrings.current.actionAddNew,
                            )
                        }
                    },
                )
            }
            items(
                items = uiState.fields,
                key = { it.id },
            ) { item ->
                EditFieldItem(
                    modifier = Modifier.padding(horizontal = Spacing.s),
                    field = item.field,
                    onValueChange = { key, value ->
                        model.reduce(
                            EditProfileMvi.Intent.EditField(
                                id = item.id,
                                key = key,
                                value = value,
                            ),
                        )
                    },
                    onDelete = {
                        model.reduce(EditProfileMvi.Intent.RemoveField(item.id))
                    },
                )
            }
            item {
                SettingsHeader(
                    icon = LocalResources.current.buildCircle,
                    title = LocalStrings.current.editProfileSectionFlags,
                )
            }
            item {
                SettingsSwitchRow(
                    title = LocalStrings.current.editProfileItemBot,
                    value = uiState.bot,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeBot(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = LocalStrings.current.editProfileItemLocked,
                    value = uiState.locked,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeLocked(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = LocalStrings.current.editProfileItemDiscoverable,
                    value = uiState.discoverable,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeDiscoverable(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = LocalStrings.current.editProfileItemHideCollections,
                    value = uiState.hideCollections,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeHideCollections(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = LocalStrings.current.editProfileItemNoIndex,
                    value = uiState.noIndex,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeNoIndex(it))
                    },
                )
            }
            if (uiState.canSetQuotePolicy) {
                item {
                    SettingsRow(
                        title = LocalStrings.current.editProfileItemQuotePolicy,
                        value = uiState.quotePolicy?.toReadableName().orEmpty(),
                        onTap = {
                            quotePolicyBottomSheetOpen = true
                        },
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(Spacing.xxxl))
            }
        }
    }

    if (uiState.loading) {
        ProgressHud()
    }

    if (openAvatarPicker) {
        galleryHelper.getImageFromGallery { bytes ->
            openAvatarPicker = false
            if (bytes.isNotEmpty()) {
                model.reduce(EditProfileMvi.Intent.AvatarSelected(bytes))
            }
        }
    }
    if (openHeaderPicker) {
        galleryHelper.getImageFromGallery { bytes ->
            openHeaderPicker = false
            if (bytes.isNotEmpty()) {
                model.reduce(EditProfileMvi.Intent.HeaderSelected(bytes))
            }
        }
    }

    if (insertEmojiModalOpen) {
        InsertEmojiBottomSheet(
            emojis = uiState.availableEmojis,
            onClose = {
                insertEmojiModalOpen = false
            },
            onInsert = { emoji ->
                val targetState = if (displayNameFocused) displayNameState else bioState
                val shortcode = ":${emoji.code}:"
                targetState.edit {
                    val start = selection.min
                    replace(start = start, end = selection.max, text = shortcode)
                    selection = TextRange(start + shortcode.length)
                }
            },
        )
    }

    if (confirmBackWithUnsavedChangesDialog) {
        CustomConfirmDialog(
            title = LocalStrings.current.unsavedChangesTitle,
            body = LocalStrings.current.messageAreYouSureExit,
            onClose = { confirm ->
                confirmBackWithUnsavedChangesDialog = false
                if (confirm) {
                    navigationCoordinator.pop()
                }
            },
        )
    }

    if (quotePolicyBottomSheetOpen) {
        val policies = listOf(QuotePolicy.Public, QuotePolicy.Followers, QuotePolicy.Nobody)
        val items = policies.map { CustomModalBottomSheetItem(label = it.toReadableName()) }
        CustomModalBottomSheet(
            title = LocalStrings.current.editProfileItemQuotePolicy,
            items = items,
            onSelect = { idx ->
                quotePolicyBottomSheetOpen = false
                if (idx != null) {
                    model.reduce(EditProfileMvi.Intent.ChangeQuotePolicy(policies[idx]))
                }
            },
        )
    }
}

private sealed interface CustomOptions : OptionId.Custom {
    data object InsertCustomEmoji : CustomOptions

    data object DeleteAccount : CustomOptions
}
