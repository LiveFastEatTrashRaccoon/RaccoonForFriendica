package com.livefast.eattrash.raccoonforfriendica.feature.composer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.EditAttachmentDescriptionDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.InsertEmojiBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsSwitchRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SpoilerTextField
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_poll
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_spoiler
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_change_markup_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_insert_list
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_options
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_preview
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_publish_default
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove_poll
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove_spoiler
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_remove_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_save_draft
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_set_schedule_date
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_update_schedule_date
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_discard
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_publish_anyway
import com.livefast.eattrash.raccoonforfriendica.core.resources.confirm_change_markup_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_body_placeholder
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_spoiler_placeholder
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_post_title_placeholder
import com.livefast.eattrash.raccoonforfriendica.core.resources.dialog_error_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit_profile_item_quote_policy
import com.livefast.eattrash.raccoonforfriendica.core.resources.insert_emoji_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_alt_text_missing_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_are_you_sure_exit
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_character_limit_exceeded
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_invalid_poll_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_loading_hashtags
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_loading_users
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_post_empty_text
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_post_invalid_visibility
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_reply_visibility_greater_than_parent_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_schedule_date_in_the_past
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.core.resources.post_sensitive
import com.livefast.eattrash.raccoonforfriendica.core.resources.select_circle_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_markup_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.unsaved_changes_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.unsaved_draft_title
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.epochMillis
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.toEpochMillis
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuotePolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.Visibility
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toIcon
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toReadableName
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.toReadableName
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.AttachmentsGrid
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.CreateInGroupInfo
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.CreatePostHeader
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.CreatePostSubHeader
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.DateTimeSelectionFlow
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.GalleryPickerDialog
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.InReplyToInfo
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.InsertLinkDialog
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.PollForm
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.PostPreviewDialog
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.QuotedInfo
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.SuggestionsBar
import com.livefast.eattrash.raccoonforfriendica.feature.composer.components.UtilsBar
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.ComposerTokenType
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.TextFormat
import com.livefast.eattrash.raccoonforfriendica.feature.composer.gallerypicker.GalleryPickerMvi
import com.livefast.eattrash.raccoonforfriendica.feature.composer.gallerypicker.GalleryPickerViewModel
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.applyFormat
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.completeToken
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.insertAtCursor
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.insertCustomEmoji
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.insertInlineImage
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.insertLink
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.insertList
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.insertMention
import com.livefast.eattrash.raccoonforfriendica.feature.composer.utils.selectedTextOrNull
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposerScreen(
    modifier: Modifier = Modifier,
    inReplyToId: String? = null,
    quotedId: String? = null,
    inReplyToUsername: String? = null,
    inReplyToHandle: String? = null,
    groupUsername: String? = null,
    groupHandle: String? = null,
    editedPostId: String? = null,
    scheduledPostId: String? = null,
    draftId: String? = null,
    urlToShare: String? = null,
    initialText: String? = null,
    hasInitialAttachment: Boolean = false,
) {
    val model: ComposerMvi = assistedMetroViewModel<ComposerViewModel>(
        extras = ComposerViewModel.getExtras(
            inReplyToId = inReplyToId,
            quotedId = quotedId,
        ),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val galleryHelper = LocalUiDeps.current.galleryHelper
    val focusManager = LocalFocusManager.current
    val missingDataError = stringResource(CoreRes.string.message_post_empty_text)
    val invalidVisibilityError = stringResource(CoreRes.string.message_post_invalid_visibility)
    val characterLimitExceededError = stringResource(CoreRes.string.message_character_limit_exceeded)
    val pastScheduleDateError = stringResource(CoreRes.string.message_schedule_date_in_the_past)
    val invalidPollError = stringResource(CoreRes.string.message_invalid_poll_error)
    val genericError = stringResource(CoreRes.string.message_generic_error)
    var imagePickerRequest by remember { mutableStateOf<ImagePickerRequest?>(null) }
    if (imagePickerRequest != null) {
        galleryHelper.getImageFromGallery { bytes ->
            val originalRequest = imagePickerRequest
            imagePickerRequest = null
            if (bytes.isNotEmpty()) {
                when (originalRequest) {
                    ImagePickerRequest.Attachment ->
                        model.reduce(ComposerMvi.Intent.AddAttachment(bytes))

                    ImagePickerRequest.InlineImage ->
                        model.reduce(ComposerMvi.Intent.AddInlineImage(bytes))

                    else -> Unit
                }
            }
        }
    }
    var photoGalleryPickerOpen by remember { mutableStateOf(false) }
    var linkDialogOpen by remember { mutableStateOf(false) }
    var selectCircleDialogOpen by remember { mutableStateOf(false) }
    var attachmentBeingEdited by remember { mutableStateOf<AttachmentModel?>(null) }
    var inlineImageBeingEdited by remember { mutableStateOf<AttachmentModel?>(null) }
    var hasSpoilerFieldFocus by remember { mutableStateOf(false) }
    var hasTitleFocus by remember { mutableStateOf(false) }
    val spoilerState = rememberTextFieldState()
    val titleState = rememberTextFieldState()
    val bodyState = rememberTextFieldState()
    val activeTextFieldState: TextFieldState =
        when {
            hasTitleFocus -> titleState
            hasSpoilerFieldFocus -> spoilerState
            else -> bodyState
        }
    var suppressSuggestionsForText by remember { mutableStateOf<String?>(null) }
    var initialized by rememberSaveable { mutableStateOf(false) }
    val isBeingEdited = remember { scheduledPostId != null || editedPostId != null }
    var scheduleDateMillis by remember { mutableStateOf<Long?>(null) }
    var scheduleDatePickerOpen by remember { mutableStateOf(false) }
    var pollExpirationMillis by remember { mutableStateOf<Long?>(null) }
    var pollExpirationDatePickerOpen by remember { mutableStateOf(false) }
    var insertEmojiModalOpen by remember { mutableStateOf(false) }
    var previewPost by remember { mutableStateOf<PostModel?>(null) }
    var confirmBackWithUnsavedChangesDialogOpen by remember { mutableStateOf(false) }
    var publishWithoutAltTextCheckDialogOpen by remember { mutableStateOf(false) }
    val scheduleDate =
        when (val type = uiState.publicationType) {
            is PublicationType.Scheduled -> type.date
            else -> null
        }
    var confirmPublishWithVisibilityGreaterThanParentDialogOpened by remember {
        mutableStateOf(false)
    }
    var confirmChangeMarkupModeDialogOpen by remember { mutableStateOf(false) }
    var changeMarkupModeBottomSheetOpen by remember { mutableStateOf(false) }
    var quotePolicyBottomSheetOpen by remember { mutableStateOf(false) }
    val navState = rememberNavigationEventState(NavigationEventInfo.None)

    LaunchedEffect(titleState) {
        snapshotFlow { titleState.text.toString() }
            .distinctUntilChanged()
            .collect { value ->
                model.reduce(ComposerMvi.Intent.SetTitle(value))
            }
    }

    LaunchedEffect(spoilerState) {
        snapshotFlow { spoilerState.text.toString() }
            .distinctUntilChanged()
            .collect { value ->
                model.reduce(ComposerMvi.Intent.SetSpoiler(value))
            }
    }

    LaunchedEffect(bodyState) {
        snapshotFlow {
            val text = bodyState.text.toString()
            val cursorPosition = bodyState.selection.takeIf { it.collapsed }?.start
            text to cursorPosition
        }.distinctUntilChanged()
            .collect { pair ->
                val text = pair.first
                val cursorPosition = pair.second
                val effectiveCursorPosition =
                    if (text == suppressSuggestionsForText) {
                        null
                    } else {
                        suppressSuggestionsForText = null
                        cursorPosition
                    }
                model.reduce(
                    ComposerMvi.Intent.SetBody(
                        value = text,
                        cursorPosition = effectiveCursorPosition,
                    ),
                )
            }
    }

    LaunchedEffect(model) {
        launch(start = CoroutineStart.UNDISPATCHED) {
            model.effects.collect { event ->
                when (event) {
                    is ComposerMvi.Effect.Failure ->
                        snackbarHostState.showSnackbar(message = event.message ?: genericError)

                    ComposerMvi.Effect.ValidationError.TextOrImagesOrPollMandatory ->
                        snackbarHostState.showSnackbar(message = missingDataError)

                    ComposerMvi.Effect.ValidationError.InvalidVisibility ->
                        snackbarHostState.showSnackbar(message = invalidVisibilityError)

                    ComposerMvi.Effect.ValidationError.CharacterLimitExceeded ->
                        snackbarHostState.showSnackbar(message = characterLimitExceededError)

                    ComposerMvi.Effect.ValidationError.ScheduleDateInThePast ->
                        snackbarHostState.showSnackbar(message = pastScheduleDateError)

                    ComposerMvi.Effect.ValidationError.InvalidPoll ->
                        snackbarHostState.showSnackbar(message = invalidPollError)

                    ComposerMvi.Effect.ValidationError.AltTextMissing ->
                        publishWithoutAltTextCheckDialogOpen = true

                    ComposerMvi.Effect.ValidationError.VisibilityGreaterThanParent ->
                        confirmPublishWithVisibilityGreaterThanParentDialogOpened = true

                    ComposerMvi.Effect.Success -> navigationCoordinator.pop()

                    is ComposerMvi.Effect.OpenPreview -> previewPost = event.post

                    is ComposerMvi.Effect.TriggerAttachmentEdit ->
                        attachmentBeingEdited = event.attachment

                    is ComposerMvi.Effect.TriggerInlineImageEdit ->
                        inlineImageBeingEdited = event.attachment

                    is ComposerMvi.Effect.ReplaceFieldValues -> {
                        suppressSuggestionsForText = event.body
                        if (titleState.text.toString() != event.title) {
                            titleState.setTextAndPlaceCursorAtEnd(event.title)
                        }
                        if (spoilerState.text.toString() != event.spoiler) {
                            spoilerState.setTextAndPlaceCursorAtEnd(event.spoiler)
                        }
                        if (bodyState.text.toString() != event.body) {
                            bodyState.setTextAndPlaceCursorAtEnd(event.body)
                        }
                    }

                    is ComposerMvi.Effect.InsertInBody ->
                        bodyState.insertAtCursor(event.text)
                }
            }
        }
        if (!initialized) {
            initialized = true
            when {
                draftId != null ->
                    model.reduce(ComposerMvi.Intent.LoadDraft(draftId))

                scheduledPostId != null ->
                    model.reduce(ComposerMvi.Intent.LoadScheduled(scheduledPostId))

                editedPostId != null ->
                    model.reduce(ComposerMvi.Intent.LoadEditedPost(editedPostId))

                !groupHandle.isNullOrEmpty() ->
                    bodyState.insertMention(groupHandle)

                !urlToShare.isNullOrEmpty() ->
                    model.reduce(ComposerMvi.Intent.AddShareUrl(urlToShare))

                !initialText.isNullOrEmpty() -> {
                    suppressSuggestionsForText = initialText
                    bodyState.setTextAndPlaceCursorAtEnd(initialText)
                }

                hasInitialAttachment ->
                    model.reduce(ComposerMvi.Intent.AddInitialAttachment)

                inReplyToId != null ->
                    model.reduce(ComposerMvi.Intent.AddInitialMentions(initialHandle = inReplyToHandle))

                !inReplyToHandle.isNullOrEmpty() ->
                    bodyState.insertMention(inReplyToHandle)

                else -> Unit
            }
        }
    }

    NavigationBackHandler(
        state = navState,
        isBackEnabled = uiState.hasUnsavedChanges,
        onBackCompleted = {
            confirmBackWithUnsavedChangesDialogOpen = true
        },
    )

    Scaffold(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .navigationBarsPadding()
            .safeImePadding(),
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = stringResource(CoreRes.string.create_post_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                if (uiState.hasUnsavedChanges) {
                                    confirmBackWithUnsavedChangesDialogOpen = true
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
                            when (uiState.publicationType) {
                                is PublicationType.Scheduled -> {
                                    this +=
                                        CustomOptions.SaveDraft.toOption(
                                            label = stringResource(CoreRes.string.action_save_draft),
                                        )
                                    this +=
                                        CustomOptions.ChangeSchedule.toOption(
                                            label = stringResource(CoreRes.string.action_update_schedule_date),
                                        )
                                    if (!isBeingEdited) {
                                        this +=
                                            CustomOptions.PublishDefault.toOption(
                                                label = stringResource(CoreRes.string.action_publish_default),
                                            )
                                    }
                                }

                                PublicationType.Draft -> {
                                    this +=
                                        CustomOptions.SetSchedule.toOption(
                                            label = stringResource(CoreRes.string.action_set_schedule_date),
                                        )
                                    this +=
                                        CustomOptions.PublishDefault.toOption(
                                            label = stringResource(CoreRes.string.action_publish_default),
                                        )
                                }

                                PublicationType.Default -> {
                                    this +=
                                        CustomOptions.SaveDraft.toOption(
                                            label = stringResource(CoreRes.string.action_save_draft),
                                        )
                                    this +=
                                        CustomOptions.SetSchedule.toOption(
                                            label = stringResource(CoreRes.string.action_set_schedule_date),
                                        )
                                }
                            }

                            if (uiState.availableEmojis.isNotEmpty()) {
                                this +=
                                    CustomOptions.InsertCustomEmoji.toOption(
                                        label = stringResource(CoreRes.string.insert_emoji_title),
                                    )
                            }

                            if (uiState.supportsRichEditing) {
                                this +=
                                    CustomOptions.OpenPreview.toOption(
                                        label = stringResource(CoreRes.string.action_open_preview),
                                    )
                            }

                            this +=
                                CustomOptions.ToggleSpoiler.toOption(
                                    label =
                                    if (uiState.hasSpoiler) {
                                        stringResource(CoreRes.string.action_remove_spoiler)
                                    } else {
                                        stringResource(CoreRes.string.action_add_spoiler)
                                    },
                                )

                            if (uiState.titleFeatureSupported) {
                                this +=
                                    CustomOptions.ToggleTitle.toOption(
                                        label =
                                        if (uiState.hasTitle) {
                                            stringResource(CoreRes.string.action_remove_title)
                                        } else {
                                            stringResource(CoreRes.string.action_add_title)
                                        },
                                    )
                            }

                            if (uiState.pollFeatureSupported &&
                                uiState.attachments.isEmpty() &&
                                uiState.quoted == null
                            ) {
                                this +=
                                    CustomOptions.TogglePoll.toOption(
                                        label =
                                        if (uiState.poll != null) {
                                            stringResource(CoreRes.string.action_remove_poll)
                                        } else {
                                            stringResource(CoreRes.string.action_add_poll)
                                        },
                                    )
                            }

                            if (uiState.supportsRichEditing) {
                                this +=
                                    CustomOptions.InsertList.toOption(
                                        label = stringResource(CoreRes.string.action_insert_list),
                                    )
                            }

                            this +=
                                CustomOptions.ChangeMarkupMode.toOption(
                                    label = stringResource(CoreRes.string.action_change_markup_mode),
                                )

                            if (uiState.quotePoliciesSupported && uiState.publicationType != PublicationType.Draft) {
                                this +=
                                    CustomOptions.ChangeQuotePolicy.toOption(
                                        label = buildString {
                                            append(stringResource(CoreRes.string.edit_profile_item_quote_policy))
                                            append(" (")
                                            append(uiState.quotePolicy.toReadableName())
                                            append(")")
                                        },
                                    )
                            }
                        }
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
                                            CustomOptions.SetSchedule -> {
                                                scheduleDateMillis = epochMillis()
                                                scheduleDatePickerOpen = true
                                            }

                                            CustomOptions.ChangeSchedule -> {
                                                scheduleDateMillis =
                                                    (uiState.publicationType as? PublicationType.Scheduled)
                                                        ?.date
                                                        ?.toEpochMillis()
                                                scheduleDatePickerOpen = true
                                            }

                                            CustomOptions.PublishDefault ->
                                                model.reduce(
                                                    ComposerMvi.Intent.ChangePublicationType(
                                                        PublicationType.Default,
                                                    ),
                                                )

                                            CustomOptions.SaveDraft ->
                                                model.reduce(
                                                    ComposerMvi.Intent.ChangePublicationType(
                                                        PublicationType.Draft,
                                                    ),
                                                )

                                            CustomOptions.TogglePoll ->
                                                if (uiState.poll == null) {
                                                    model.reduce(ComposerMvi.Intent.AddPoll)
                                                } else {
                                                    model.reduce(ComposerMvi.Intent.RemovePoll)
                                                }

                                            CustomOptions.ToggleTitle ->
                                                model.reduce(ComposerMvi.Intent.ToggleHasTitle)

                                            CustomOptions.ToggleSpoiler ->
                                                model.reduce(ComposerMvi.Intent.ToggleHasSpoiler)

                                            CustomOptions.InsertCustomEmoji ->
                                                insertEmojiModalOpen = true

                                            CustomOptions.OpenPreview ->
                                                model.reduce(ComposerMvi.Intent.CreatePreview)

                                            CustomOptions.InsertList ->
                                                bodyState.insertList(uiState.markupMode)

                                            CustomOptions.ChangeMarkupMode ->
                                                confirmChangeMarkupModeDialogOpen = true

                                            CustomOptions.ChangeQuotePolicy ->
                                                quotePolicyBottomSheetOpen = true

                                            else -> Unit
                                        }
                                    },
                                )
                            }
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
            Column(
                modifier =
                Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(vertical = Spacing.xs),
            ) {
                if (uiState.shouldShowMentionSuggestions) {
                    val users = uiState.mentionSuggestions.filter { !it.handle.isNullOrBlank() }
                    SuggestionsBar(
                        suggestions = users.map { it.handle.orEmpty() },
                        loading = uiState.mentionSuggestionsLoading,
                        loadingMessage = stringResource(CoreRes.string.message_loading_users),
                        onSelect = { idx ->
                            users[idx].handle?.takeIf { it.isNotEmpty() }?.also { handle ->
                                bodyState.completeToken(ComposerTokenType.Mention, handle)
                                suppressSuggestionsForText = bodyState.text.toString()
                                model.reduce(ComposerMvi.Intent.DismissSuggestions)
                            }
                        },
                    )
                } else if (uiState.shouldShowHashtagSuggestions) {
                    val hashtags = uiState.hashtagSuggestions.filter { it.name.isNotEmpty() }
                    SuggestionsBar(
                        suggestions = hashtags.map { it.name },
                        loading = uiState.hashtagSuggestionsLoading,
                        loadingMessage = stringResource(CoreRes.string.message_loading_hashtags),
                        onSelect = { idx ->
                            hashtags[idx].name.also { name ->
                                bodyState.completeToken(ComposerTokenType.Hashtag, name)
                                suppressSuggestionsForText = bodyState.text.toString()
                                model.reduce(ComposerMvi.Intent.DismissSuggestions)
                            }
                        },
                    )
                }
                val attachmentsAllowed = listOf(
                    (!uiState.pollFeatureSupported || uiState.poll == null),
                    (!uiState.quotePoliciesSupported || uiState.quoted == null),
                ).all { it }
                UtilsBar(
                    modifier = Modifier.fillMaxWidth(),
                    supportsRichEditing = uiState.supportsRichEditing,
                    supportsInlineImages = uiState.inlineImagesSupported,
                    attachmentsEnabled = attachmentsAllowed,
                    publicationType = uiState.publicationType,
                    onClickLink = {
                        linkDialogOpen = true
                    },
                    onClickAttachment = {
                        val limit = uiState.attachmentLimit ?: Int.MAX_VALUE
                        if (uiState.attachments.size < limit) {
                            imagePickerRequest = ImagePickerRequest.Attachment
                        }
                    },
                    onClickInlineImage = {
                        imagePickerRequest = ImagePickerRequest.InlineImage
                    },
                    onClickBold = {
                        activeTextFieldState.applyFormat(TextFormat.Bold, uiState.markupMode)
                    },
                    onClickItalic = {
                        activeTextFieldState.applyFormat(TextFormat.Italic, uiState.markupMode)
                    },
                    onClickUnderline = {
                        activeTextFieldState.applyFormat(TextFormat.Underline, uiState.markupMode)
                    },
                    onClickStrikethrough = {
                        activeTextFieldState.applyFormat(TextFormat.Strikethrough, uiState.markupMode)
                    },
                    onClickCode = {
                        activeTextFieldState.applyFormat(TextFormat.Code, uiState.markupMode)
                    },
                    onSubmit = {
                        model.reduce(ComposerMvi.Intent.Submit())
                    },
                )
            }
        },
    ) { padding ->
        Column(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding(),
                ).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            if (inReplyToUsername != null && uiState.inReplyTo != null) {
                InReplyToInfo(
                    modifier =
                    Modifier.padding(
                        start = Spacing.s,
                        end = Spacing.s,
                        bottom = Spacing.m,
                    ),
                    username = inReplyToUsername,
                )
            } else if (!groupUsername.isNullOrBlank()) {
                CreateInGroupInfo(
                    modifier =
                    Modifier.padding(
                        start = Spacing.s,
                        end = Spacing.s,
                        bottom = Spacing.m,
                    ),
                    username = groupUsername,
                )
            } else if (uiState.quoted != null) {
                QuotedInfo(
                    username = uiState.quoted?.creator?.username.orEmpty(),
                    Modifier.padding(
                        start = Spacing.s,
                        end = Spacing.s,
                        bottom = Spacing.m,
                    ),
                )
            }

            CreatePostHeader(
                modifier =
                Modifier.padding(
                    horizontal = Spacing.s,
                    vertical = Spacing.xxs,
                ),
                author = uiState.author,
                autoloadImages = uiState.autoloadImages,
                visibility = uiState.visibility,
                availableVisibilities = uiState.availableVisibilities,
                // visibility change is not possible when editing a post
                changeVisibilityEnabled = !isBeingEdited,
                onChangeVisibility = { visibility ->
                    if (visibility is Visibility.Circle) {
                        selectCircleDialogOpen = true
                    } else {
                        model.reduce(ComposerMvi.Intent.SetVisibility(visibility))
                    }
                },
            )

            if (uiState.characterLimit != null || scheduleDate != null) {
                CreatePostSubHeader(
                    date = scheduleDate,
                    characters = bodyState.text.length,
                    characterLimit = uiState.characterLimit,
                )
            }

            // spoiler text
            if (uiState.hasSpoiler) {
                val fieldHeight =
                    with(LocalDensity.current) {
                        MaterialTheme.typography.titleMedium.lineHeight
                            .toDp() * 2
                    }
                SpoilerTextField(
                    modifier = Modifier
                        .padding(horizontal = Spacing.s, vertical = Spacing.s)
                        .clip(RoundedCornerShape(CornerSize.l))
                        .height(fieldHeight)
                        .onFocusChanged {
                            hasSpoilerFieldFocus = it.hasFocus
                        },
                    hint = stringResource(CoreRes.string.create_post_spoiler_placeholder),
                    textFieldState = spoilerState,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Sentences,
                    ),
                    onKeyboardAction = {
                        focusManager.moveFocus(FocusDirection.Down)
                    },
                )
            }

            if (uiState.hasTitle) {
                // post title
                OutlinedTextField(
                    modifier = Modifier
                        .onFocusChanged {
                            hasTitleFocus = it.hasFocus
                        }.padding(top = Spacing.s, start = Spacing.xs, end = Spacing.xs)
                        .fillMaxWidth(),
                    label = {
                        Text(text = stringResource(CoreRes.string.create_post_title_placeholder))
                    },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    state = titleState,
                    textStyle = MaterialTheme.typography.titleLarge,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Sentences,
                    ),
                    onKeyboardAction = {
                        focusManager.moveFocus(FocusDirection.Down)
                    },
                )
            }

            // post body
            OutlinedTextField(
                modifier = Modifier
                    .padding(top = Spacing.s, start = Spacing.xs, end = Spacing.xs)
                    .fillMaxWidth()
                    .height(400.dp),
                placeholder = {
                    Text(text = stringResource(CoreRes.string.create_post_body_placeholder))
                },
                state = bodyState,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences,
                ),
            )

            // sensitive switch
            SettingsSwitchRow(
                title = stringResource(CoreRes.string.post_sensitive),
                value = uiState.sensitive,
                onValueChange = {
                    model.reduce(ComposerMvi.Intent.SetSensitive(it))
                },
            )

            // attachments
            if (uiState.attachments.isNotEmpty()) {
                AttachmentsGrid(
                    modifier =
                    Modifier.padding(
                        top = Spacing.s,
                        start = Spacing.s,
                        end = Spacing.s,
                    ),
                    attachments = uiState.attachments,
                    autoloadImages = uiState.autoloadImages,
                    onDelete = { attachment ->
                        model.reduce(ComposerMvi.Intent.RemoveAttachment(attachment))
                    },
                    onEditDescription = { attachment ->
                        attachmentBeingEdited = attachment
                    },
                )
            }

            // poll
            uiState.poll?.let { poll ->
                PollForm(
                    poll = poll,
                    optionLimit = uiState.pollOptionLimit ?: Int.MAX_VALUE,
                    onChangeMultiple = {
                        model.reduce(ComposerMvi.Intent.SetPollMultiple(it))
                    },
                    onAddOption = {
                        model.reduce(ComposerMvi.Intent.AddPollOption)
                    },
                    onEditOption = { id, text ->
                        model.reduce(ComposerMvi.Intent.EditPollOption(id = id, title = text))
                    },
                    onRemoveOption = { id ->
                        model.reduce(ComposerMvi.Intent.RemovePollOption(id))
                    },
                    onEditExpirationDate = {
                        pollExpirationMillis =
                            poll.expiresAt?.toEpochMillis() ?: epochMillis()
                        pollExpirationDatePickerOpen = true
                    },
                )
            }

            Spacer(modifier = Modifier.height(Spacing.xxxl))
        }

        if (uiState.loading) {
            ProgressHud()
        }

        if (linkDialogOpen) {
            InsertLinkDialog(
                initialAnchor = bodyState.selectedTextOrNull(),
                onClose = { link ->
                    linkDialogOpen = false
                    if (link != null) {
                        bodyState.insertLink(link = link, mode = uiState.markupMode)
                    }
                },
            )
        }

        val editedAttachment = attachmentBeingEdited
        val editedInlineImage = inlineImageBeingEdited
        if (editedAttachment != null) {
            EditAttachmentDescriptionDialog(
                attachment = editedAttachment,
                onClose = { newValue ->
                    if (newValue != null) {
                        model.reduce(
                            ComposerMvi.Intent.EditAttachmentDescription(
                                attachment = editedAttachment,
                                description = newValue,
                            ),
                        )
                    }
                    attachmentBeingEdited = null
                },
            )
        } else if (editedInlineImage != null) {
            EditAttachmentDescriptionDialog(
                attachment = editedInlineImage,
                onClose = { newValue ->
                    if (newValue != null) {
                        bodyState.insertInlineImage(
                            attachment = editedInlineImage,
                            description = newValue,
                        )
                    }
                    inlineImageBeingEdited = null
                },
            )
        }

        if (selectCircleDialogOpen) {
            CustomModalBottomSheet(
                sheetState = rememberBottomSheetState(
                    initialValue = SheetValue.Hidden,
                    enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
                ),
                title = stringResource(CoreRes.string.select_circle_dialog_title),
                items =
                uiState.availableCircles.map { value ->
                    CustomModalBottomSheetItem(
                        label = value.name,
                        trailingContent = {
                            Icon(
                                modifier = Modifier.size(IconSize.m),
                                imageVector = value.type.toIcon(),
                                contentDescription = value.type.toReadableName(),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        },
                    )
                },
                onSelect = { index ->
                    selectCircleDialogOpen = false
                    if (index != null) {
                        val circle = uiState.availableCircles[index]
                        model.reduce(
                            ComposerMvi.Intent.SetVisibility(
                                Visibility.Circle(
                                    id = circle.id,
                                    name = circle.name,
                                ),
                            ),
                        )
                    }
                },
            )
        }

        if (photoGalleryPickerOpen) {
            val viewModelStoreOwner = rememberViewModelStoreOwner()
            val galleryPickerModel: GalleryPickerMvi = metroViewModel<GalleryPickerViewModel>(viewModelStoreOwner)
            val dialogUiState by galleryPickerModel.uiState.collectAsStateWithLifecycle()

            GalleryPickerDialog(
                sheetState = rememberBottomSheetState(
                    initialValue = SheetValue.Hidden,
                    enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
                ),
                currentAlbum = dialogUiState.currentAlbum,
                albums = dialogUiState.albums,
                autoloadImages = uiState.autoloadImages,
                canFetchMore = dialogUiState.canFetchMore,
                loading = dialogUiState.loading,
                photos = dialogUiState.currentAlbumPhotos,
                onInitialLoad = {
                    galleryPickerModel.reduce(GalleryPickerMvi.Intent.InitialLoad)
                },
                onLoadMorePhotos = {
                    galleryPickerModel.reduce(GalleryPickerMvi.Intent.LoadMorePhotos)
                },
                onChangeAlbum = { album ->
                    galleryPickerModel.reduce(GalleryPickerMvi.Intent.SelectAlbum(album))
                },
                onClose = { attachments ->
                    photoGalleryPickerOpen = false
                    if (attachments != null) {
                        model.reduce(ComposerMvi.Intent.AddAttachmentsFromGallery(attachments))
                    }
                },
            )
        }

        if (scheduleDatePickerOpen) {
            DateTimeSelectionFlow(
                initialDateMillis = scheduleDateMillis ?: epochMillis(),
                onClose = { date ->
                    scheduleDatePickerOpen = false
                    scheduleDateMillis = null
                    if (date != null) {
                        model.reduce(
                            ComposerMvi.Intent.ChangePublicationType(
                                PublicationType.Scheduled(date),
                            ),
                        )
                    }
                },
            )
        }

        if (pollExpirationDatePickerOpen) {
            DateTimeSelectionFlow(
                initialDateMillis = pollExpirationMillis ?: epochMillis(),
                onClose = { date ->
                    pollExpirationDatePickerOpen = false
                    pollExpirationMillis = null
                    if (date != null) {
                        model.reduce(
                            ComposerMvi.Intent.SetPollExpirationDate(date),
                        )
                    }
                },
            )
        }

        if (insertEmojiModalOpen) {
            InsertEmojiBottomSheet(
                emojis = uiState.availableEmojis,
                onClose = {
                    insertEmojiModalOpen = false
                },
                onInsert = { emoji ->
                    activeTextFieldState.insertCustomEmoji(emoji.code)
                },
            )
        }

        if (confirmBackWithUnsavedChangesDialogOpen) {
            CustomConfirmDialog(
                title =
                if (uiState.publicationType == PublicationType.Draft) {
                    stringResource(CoreRes.string.unsaved_draft_title)
                } else {
                    stringResource(CoreRes.string.unsaved_changes_title)
                },
                body = stringResource(CoreRes.string.message_are_you_sure_exit),
                confirmButtonLabel =
                if (uiState.publicationType == PublicationType.Draft) {
                    stringResource(CoreRes.string.button_discard)
                } else {
                    stringResource(CoreRes.string.button_confirm)
                },
                onClose = { confirm ->
                    confirmBackWithUnsavedChangesDialogOpen = false
                    if (confirm) {
                        navigationCoordinator.pop()
                    }
                },
            )
        }

        if (publishWithoutAltTextCheckDialogOpen) {
            CustomConfirmDialog(
                title = stringResource(CoreRes.string.dialog_error_title),
                body = stringResource(CoreRes.string.message_alt_text_missing_error),
                confirmButtonLabel = stringResource(CoreRes.string.button_publish_anyway),
                onClose = { confirm ->
                    publishWithoutAltTextCheckDialogOpen = false
                    if (confirm) {
                        model.reduce(ComposerMvi.Intent.Submit(enableAltTextCheck = false))
                    }
                },
            )
        }

        if (confirmPublishWithVisibilityGreaterThanParentDialogOpened) {
            CustomConfirmDialog(
                title = stringResource(CoreRes.string.dialog_error_title),
                body = stringResource(CoreRes.string.message_reply_visibility_greater_than_parent_error),
                confirmButtonLabel = stringResource(CoreRes.string.button_publish_anyway),
                onClose = { confirm ->
                    confirmPublishWithVisibilityGreaterThanParentDialogOpened = false
                    if (confirm) {
                        model.reduce(
                            ComposerMvi.Intent.Submit(enableParentVisibilityCheck = false),
                        )
                    }
                },
            )
        }

        previewPost?.also { post ->
            PostPreviewDialog(
                post = post,
                autoloadImages = uiState.autoloadImages,
                onDismiss = {
                    previewPost = null
                },
            )
        }

        if (confirmChangeMarkupModeDialogOpen) {
            CustomConfirmDialog(
                title = stringResource(CoreRes.string.action_change_markup_mode),
                body = stringResource(CoreRes.string.confirm_change_markup_mode),
                confirmButtonLabel = stringResource(CoreRes.string.button_confirm),
                onClose = { confirm ->
                    confirmChangeMarkupModeDialogOpen = false
                    if (confirm) {
                        changeMarkupModeBottomSheetOpen = true
                    }
                },
            )
        }

        if (changeMarkupModeBottomSheetOpen) {
            val modes = uiState.availableMarkupModes
            CustomModalBottomSheet(
                title = stringResource(CoreRes.string.settings_item_markup_mode),
                items = modes.map { CustomModalBottomSheetItem(label = it.toReadableName()) },
                onSelect = { index ->
                    changeMarkupModeBottomSheetOpen = false
                    if (index != null) {
                        model.reduce(ComposerMvi.Intent.ChangeMarkupMode(modes[index]))
                    }
                },
            )
        }

        if (quotePolicyBottomSheetOpen) {
            val policies = listOf(QuotePolicy.Followers, QuotePolicy.Nobody, QuotePolicy.Public)
            CustomModalBottomSheet(
                title = stringResource(CoreRes.string.edit_profile_item_quote_policy),
                items = policies.map { CustomModalBottomSheetItem(label = it.toReadableName()) },
                onSelect = { index ->
                    quotePolicyBottomSheetOpen = false
                    if (index != null) {
                        model.reduce(ComposerMvi.Intent.ChangeQuotePolicy(policies[index]))
                    }
                },
            )
        }
    }
}

private sealed interface CustomOptions : OptionId.Custom {
    data object TogglePoll : CustomOptions

    data object ToggleTitle : CustomOptions

    data object ToggleSpoiler : CustomOptions

    data object InsertCustomEmoji : CustomOptions

    data object OpenPreview : CustomOptions

    data object SaveDraft : CustomOptions

    data object ChangeSchedule : CustomOptions

    data object SetSchedule : CustomOptions

    data object PublishDefault : CustomOptions

    data object InsertList : CustomOptions

    data object ChangeMarkupMode : CustomOptions

    data object ChangeQuotePolicy : CustomOptions
}

private sealed interface ImagePickerRequest {
    data object Attachment : ImagePickerRequest

    data object InlineImage : ImagePickerRequest
}
