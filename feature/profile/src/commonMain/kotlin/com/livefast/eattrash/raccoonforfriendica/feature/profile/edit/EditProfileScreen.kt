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
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_circle_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete_account
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.core.resources.add_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.build_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_save
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_avatar
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_bio
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_bot
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_discoverable
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_display_name
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_header
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_hide_collections
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_locked
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_no_index
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_quote_policy
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_section_fields
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_section_flags
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_section_images
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_section_personal
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.image
import com.livefast.eattrash.raccoonforfriendica.core.resources.insert_emoji_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_are_you_sure_exit
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.core.resources.unsaved_changes_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.url_opening_mode_external
import com.livefast.eattrash.raccoonforfriendica.core.resources.view_agenda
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
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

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
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val messageSuccess = stringResource(CoreRes.string.message_success)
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
                        text = stringResource(CoreRes.string.edit_profile_title),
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
                                imageVector = vectorResource(CoreRes.drawable.arrow_back),
                                contentDescription = stringResource(CoreRes.string.action_go_back),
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
                                        label = stringResource(CoreRes.string.insert_emoji_title),
                                    )
                            }
                            this +=
                                CustomOptions.DeleteAccount.toOption(
                                    label =
                                    buildString {
                                        append(stringResource(CoreRes.string.action_delete_account))
                                        append(" (")
                                        append(stringResource(CoreRes.string.url_opening_mode_external))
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
                                    imageVector = vectorResource(CoreRes.drawable.more_vert),
                                    contentDescription = stringResource(CoreRes.string.action_open_options),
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
                        Text(text = stringResource(CoreRes.string.button_save))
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
                    icon = vectorResource(CoreRes.drawable.account_circle_fill),
                    title = stringResource(CoreRes.string.edit_profile_section_personal),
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
                        Text(text = stringResource(CoreRes.string.edit_profile_item_display_name))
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
                        Text(text = stringResource(CoreRes.string.edit_profile_item_bio))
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
                    icon = vectorResource(CoreRes.drawable.image),
                    title = stringResource(CoreRes.string.edit_profile_section_images),
                )
            }
            item {
                val avatarSize = IconSize.xxl
                SettingsImageInfo(
                    title = stringResource(CoreRes.string.edit_profile_item_avatar),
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
                    title = stringResource(CoreRes.string.edit_profile_item_header),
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
                    icon = vectorResource(CoreRes.drawable.view_agenda),
                    title = stringResource(CoreRes.string.edit_profile_section_fields),
                    rightButton = {
                        IconButton(
                            enabled = uiState.canAddFields,
                            onClick = {
                                model.reduce(EditProfileMvi.Intent.AddField)
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.add_circle),
                                contentDescription = stringResource(CoreRes.string.action_add_new),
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
                    icon = vectorResource(CoreRes.drawable.build_circle),
                    title = stringResource(CoreRes.string.edit_profile_section_flags),
                )
            }
            item {
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.edit_profile_item_bot),
                    value = uiState.bot,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeBot(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.edit_profile_item_locked),
                    value = uiState.locked,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeLocked(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.edit_profile_item_discoverable),
                    value = uiState.discoverable,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeDiscoverable(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.edit_profile_item_hide_collections),
                    value = uiState.hideCollections,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeHideCollections(it))
                    },
                )
            }
            item {
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.edit_profile_item_no_index),
                    value = uiState.noIndex,
                    onValueChange = {
                        model.reduce(EditProfileMvi.Intent.ChangeNoIndex(it))
                    },
                )
            }
            if (uiState.canSetQuotePolicy) {
                item {
                    SettingsRow(
                        title = stringResource(CoreRes.string.edit_profile_item_quote_policy),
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
            title = stringResource(CoreRes.string.unsaved_changes_title),
            body = stringResource(CoreRes.string.message_are_you_sure_exit),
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
            title = stringResource(CoreRes.string.edit_profile_item_quote_policy),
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
