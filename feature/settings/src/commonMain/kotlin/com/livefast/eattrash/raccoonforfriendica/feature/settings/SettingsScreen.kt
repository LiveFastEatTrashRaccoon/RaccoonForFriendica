package com.livefast.eattrash.raccoonforfriendica.feature.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.CommentBarTheme
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.TimelineLayout
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiBarTheme
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiFontScale
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.UiTheme
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.toColor
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.toEmoji
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.toIcon
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.toReadableName
import com.livefast.eattrash.raccoonforfriendica.core.appearance.data.toScaleFactor
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toTypography
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomColorPickerDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.EditTwoTextualInfosDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.MultiColorPreview
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.AboutDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.CustomConfirmDialog
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsColorRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsHeader
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsMultiColorRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsSwitchRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.conditionalCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.Locales
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_add_new
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_delete
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_grant_permission
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_open_settings
import com.livefast.eattrash.raccoonforfriendica.core.resources.add_circle
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.bug_report
import com.livefast.eattrash.raccoonforfriendica.core.resources.configure_timeline_types_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.custom_option
import com.livefast.eattrash.raccoonforfriendica.core.resources.date_day_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.duration_never
import com.livefast.eattrash.raccoonforfriendica.core.resources.exempli_gratia
import com.livefast.eattrash.raccoonforfriendica.core.resources.experimental
import com.livefast.eattrash.raccoonforfriendica.core.resources.explicit_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.feed_type_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.handyman_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.ic_alt
import com.livefast.eattrash.raccoonforfriendica.core.resources.ic_default
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_other
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_restart_to_apply_changes
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_info
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_autoload_images
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_header_general
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_header_look_and_feel
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_header_nsfw
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_app_icon
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_bar_theme
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_blocked_and_muted
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_blur_nsfw
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_comment_bar_theme
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_conversation_reply_depth
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_crash_report_enabled
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_default_post_visibility
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_default_reply_visibility
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_default_timeline_type
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_dynamic_colors
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_dynamic_colors_subtitle
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_exclude_replies_from_timeline
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_export
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_font_family
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_font_scale
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_hide_navigation_bar_while_scrolling
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_import
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_include_nsfw
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_language
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_markup_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_max_post_body_lines
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_notification_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_open_groups_in_forum_mode_by_default
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_push_notification_state
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_theme
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_theme_color
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_theme_color_subtitle
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_timeline_layout
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_translation_provider
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_item_url_opening_mode
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_notification_mode_pull_explanation
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_notification_mode_push_explanation
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_option_background_notification_check
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_option_unlimited
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_permission_denied_permanently
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_permission_not_granted
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_push_notification_state_no_distributor_selected
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_section_debug
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_subtitle_background_notification_not_restricted
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_subtitle_background_notification_restricted
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.short_unavailable
import com.livefast.eattrash.raccoonforfriendica.core.resources.style_fill
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_hour_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_minute_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_second_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.toLanguageFlag
import com.livefast.eattrash.raccoonforfriendica.core.resources.toLanguageName
import com.livefast.eattrash.raccoonforfriendica.core.resources.translation_provider_config_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.translation_provider_config_field_api_key
import com.livefast.eattrash.raccoonforfriendica.core.resources.translation_provider_config_field_server_url
import com.livefast.eattrash.raccoonforfriendica.core.translation.TranslationProviderConfig
import com.livefast.eattrash.raccoonforfriendica.core.utils.appicon.AppIconVariant
import com.livefast.eattrash.raccoonforfriendica.core.utils.appicon.toReadableName
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.isWidthSizeClassBelow
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getPrettyDuration
import com.livefast.eattrash.raccoonforfriendica.core.utils.permissions.PermissionControllerWrapper
import com.livefast.eattrash.raccoonforfriendica.core.utils.permissions.PermissionControllerWrapperBindEffect
import com.livefast.eattrash.raccoonforfriendica.core.utils.permissions.PermissionState
import com.livefast.eattrash.raccoonforfriendica.core.utils.permissions.PermissionsControllerWrapperFactory
import com.livefast.eattrash.raccoonforfriendica.core.utils.permissions.rememberPermissionsControllerWrapperFactory
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toIcon
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toReadableName
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.ImageLoadingMode
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.NotificationMode
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.toReadableName
import com.livefast.eattrash.raccoonforfriendica.domain.pushnotifications.manager.PushNotificationManagerState
import com.livefast.eattrash.raccoonforfriendica.domain.pushnotifications.manager.toReadableName
import com.livefast.eattrash.raccoonforfriendica.feature.settings.translationconfig.TranslationConfigMvi
import com.livefast.eattrash.raccoonforfriendica.feature.settings.translationconfig.TranslationConfigViewModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val factory: PermissionsControllerWrapperFactory = rememberPermissionsControllerWrapperFactory()
    val controller: PermissionControllerWrapper =
        remember(factory) {
            factory.create()
        }
    val model: SettingsMvi = assistedMetroViewModel<SettingsViewModel>(
        extras = SettingsViewModel.getExtras(controller),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val mainRouter = LocalUiDeps.current.mainRouter
    val scope = rememberCoroutineScope()
    val fileSystemManager = LocalUiDeps.current.fileSystemManager
    val themeRepository = LocalUiDeps.current.themeRepository
    val snackbarHostState = remember { SnackbarHostState() }
    val successMessage = stringResource(CoreRes.string.message_success)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    var languageBottomSheetOpened by remember { mutableStateOf(false) }
    var themeBottomSheetOpened by remember { mutableStateOf(false) }
    var commentBarThemeBottomSheetOpened by remember { mutableStateOf(false) }
    var fontFamilyBottomSheetOpened by remember { mutableStateOf(false) }
    var fontScaleBottomSheetOpened by remember { mutableStateOf(false) }
    var themeColorBottomSheetOpened by remember { mutableStateOf(false) }
    var defaultTimelineTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var urlOpeningModeBottomSheetOpened by remember { mutableStateOf(false) }
    var customColorPickerDialogOpened by remember { mutableStateOf(false) }
    var defaultPostVisibilityBottomSheetOpened by remember { mutableStateOf(false) }
    var defaultReplyVisibilityBottomSheetOpened by remember { mutableStateOf(false) }
    var markupModeBottomSheetOpened by remember { mutableStateOf(false) }
    var maxPostBodyLinesBottomSheetOpened by remember { mutableStateOf(false) }
    var backgroundNotificationCheckIntervalDialogOpened by remember { mutableStateOf(false) }
    var notificationModeBottomSheetOpened by remember { mutableStateOf(false) }
    var pushNotificationDistributorBottomSheetOpened by remember { mutableStateOf(false) }
    var imageLoadingModeBottomSheetOpened by remember { mutableStateOf(false) }
    var appIconBottomSheetOpened by remember { mutableStateOf(false) }
    var barThemeBottomSheetOpened by remember { mutableStateOf(false) }
    var fileInputOpened by remember { mutableStateOf(false) }
    var settingsContent by remember { mutableStateOf<String?>(null) }
    var timelineLayoutBottomSheetOpened by remember { mutableStateOf(false) }
    var replyDepthBottomSheepOpened by remember { mutableStateOf(false) }
    var aboutDialogOpened by remember { mutableStateOf(false) }
    var manageTranslationProvidersOpened by remember { mutableStateOf(false) }

    PermissionControllerWrapperBindEffect(controller = controller)
    LaunchedEffect(model) {
        model.effects
            .onEach { evt ->
                when (evt) {
                    is SettingsMvi.Effect.SaveSettings -> {
                        settingsContent = evt.content
                    }
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = stringResource(CoreRes.string.settings_title),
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
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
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
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.xxs).verticalScroll(rememberScrollState()),
                ) {
                    // General section
                    SettingsHeader(
                        title = stringResource(CoreRes.string.settings_header_general),
                        icon = vectorResource(CoreRes.drawable.settings_fill),
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_language),
                        value =
                        buildString {
                            append(uiState.lang.toLanguageName().orEmpty())
                            append("  ")
                            append(uiState.lang.toLanguageFlag().orEmpty())
                        },
                        onTap = {
                            languageBottomSheetOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_default_timeline_type),
                        value = uiState.defaultTimelineType.toReadableName(),
                        onTap = {
                            defaultTimelineTypeBottomSheetOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.configure_timeline_types_title),
                        disclosureIndicator = true,
                        onTap = {
                            mainRouter.openConfigureTimelineTypes()
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_default_post_visibility),
                        value = uiState.defaultPostVisibility.toReadableName(),
                        onTap = {
                            defaultPostVisibilityBottomSheetOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_default_reply_visibility),
                        value = uiState.defaultReplyVisibility.toReadableName(),
                        onTap = {
                            defaultReplyVisibilityBottomSheetOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_url_opening_mode),
                        value = uiState.urlOpeningMode.toReadableName(),
                        onTap = {
                            urlOpeningModeBottomSheetOpened = true
                        },
                    )
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_exclude_replies_from_timeline),
                        value = uiState.excludeRepliesFromTimeline,
                        onValueChange = {
                            model.reduce(
                                SettingsMvi.Intent.ChangeExcludeRepliesFromTimeline(it),
                            )
                        },
                    )
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_open_groups_in_forum_mode_by_default),
                        value = uiState.openGroupsInForumModeByDefault,
                        onValueChange = {
                            model.reduce(
                                SettingsMvi.Intent.ChangeOpenGroupsInForumModeByDefault(it),
                            )
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_autoload_images),
                        value = uiState.imageLoadingMode.toReadableName(),
                        onTap = {
                            imageLoadingModeBottomSheetOpened = true
                        },
                    )

                    if (uiState.isLogged) {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_item_markup_mode),
                            value = uiState.markupMode.toReadableName(),
                            onTap = {
                                markupModeBottomSheetOpened = true
                            },
                        )
                    }

                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_max_post_body_lines),
                        value = uiState.maxPostBodyLines.toMaxBodyLinesReadableName(),
                        onTap = {
                            maxPostBodyLinesBottomSheetOpened = true
                        },
                    )

                    if (uiState.isLogged && uiState.supportsNotifications) {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_item_notification_mode),
                            value = uiState.notificationMode.toReadableName(),
                            onTap = {
                                notificationModeBottomSheetOpened = true
                            },
                        )
                        if (uiState.notificationMode == NotificationMode.Pull) {
                            SettingsRow(
                                title = stringResource(CoreRes.string.settings_option_background_notification_check),
                                subtitle =
                                if (uiState.pullNotificationsRestricted) {
                                    stringResource(CoreRes.string.settings_subtitle_background_notification_restricted)
                                } else {
                                    stringResource(
                                        CoreRes.string.settings_subtitle_background_notification_not_restricted,
                                    )
                                },
                                value =
                                uiState.backgroundNotificationCheckInterval?.getPrettyDuration(
                                    secondsLabel = stringResource(CoreRes.string.time_second_short),
                                    minutesLabel = stringResource(CoreRes.string.time_minute_short),
                                    hoursLabel = stringResource(CoreRes.string.time_hour_short),
                                    daysLabel = stringResource(CoreRes.string.date_day_short),
                                    finePrecision = false,
                                ) ?: stringResource(CoreRes.string.duration_never),
                                onTap = {
                                    backgroundNotificationCheckIntervalDialogOpened = true
                                },
                            )
                        }
                        if (uiState.notificationMode == NotificationMode.Push) {
                            val permissionState = uiState.pushNotificationPermissionState
                            when (permissionState) {
                                PermissionState.NotGranted,
                                PermissionState.Denied,
                                ->
                                    SettingsRow(
                                        title = stringResource(
                                            CoreRes.string.settings_push_notification_permission_not_granted,
                                        ),
                                        value = stringResource(CoreRes.string.action_grant_permission),
                                        onTap = {
                                            model.reduce(SettingsMvi.Intent.GrantPushNotificationsPermission)
                                        },
                                    )

                                PermissionState.DeniedAlways ->
                                    SettingsRow(
                                        title = stringResource(
                                            CoreRes.string.settings_push_notification_permission_denied_permanently,
                                        ),
                                        value = stringResource(CoreRes.string.action_open_settings),
                                        onTap = {
                                        },
                                    )

                                else -> Unit
                            }
                            SettingsRow(
                                title = stringResource(CoreRes.string.settings_item_push_notification_state),
                                value = uiState.pushNotificationState.toReadableName(),
                                onTap = conditionalCallback(
                                    uiState.pushNotificationState == PushNotificationManagerState.NoDistributorSelected,
                                ) {
                                    pushNotificationDistributorBottomSheetOpened = true
                                },
                            )
                        }
                    }
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_conversation_reply_depth),
                        value = uiState.replyDepth.toString(),
                        onTap = {
                            replyDepthBottomSheepOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_translation_provider),
                        value = uiState.translationProviderUrl
                            ?.replace("http://", "")
                            ?.replace("https://", "") ?: stringResource(CoreRes.string.short_unavailable),
                        onTap = {
                            manageTranslationProvidersOpened = true
                        },
                    )

                    // Look & feel section
                    SettingsHeader(
                        title = stringResource(CoreRes.string.settings_header_look_and_feel),
                        icon = vectorResource(CoreRes.drawable.style_fill),
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_timeline_layout),
                        value = uiState.timelineLayout.toReadableName(),
                        onTap = {
                            timelineLayoutBottomSheetOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_theme),
                        value = uiState.theme.toReadableName(),
                        onTap = {
                            themeBottomSheetOpened = true
                        },
                    )
                    SettingsMultiColorRow(
                        title = stringResource(CoreRes.string.settings_item_comment_bar_theme),
                        values = themeRepository.getCommentBarColors(uiState.commentBarTheme),
                        onTap = {
                            commentBarThemeBottomSheetOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_font_family),
                        value = uiState.fontFamily.toReadableName(),
                        onTap = {
                            fontFamilyBottomSheetOpened = true
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_item_font_scale),
                        value = uiState.fontScale.toReadableName(),
                        onTap = {
                            fontScaleBottomSheetOpened = true
                        },
                    )
                    SettingsColorRow(
                        title = stringResource(CoreRes.string.settings_item_theme_color),
                        subtitle = stringResource(CoreRes.string.settings_item_theme_color_subtitle),
                        value = uiState.themeColor ?: MaterialTheme.colorScheme.primary,
                        onTap = {
                            themeColorBottomSheetOpened = true
                        },
                    )
                    if (uiState.supportsDynamicColors) {
                        SettingsSwitchRow(
                            title = stringResource(CoreRes.string.settings_item_dynamic_colors),
                            subtitle = stringResource(CoreRes.string.settings_item_dynamic_colors_subtitle),
                            value = uiState.dynamicColors,
                            onValueChange = {
                                model.reduce(SettingsMvi.Intent.ChangeDynamicColors(it))
                            },
                        )
                    }
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_hide_navigation_bar_while_scrolling),
                        value = uiState.hideNavigationBarWhileScrolling,
                        onValueChange = {
                            model.reduce(
                                SettingsMvi.Intent.ChangeHideNavigationBarWhileScrolling(it),
                            )
                        },
                    )
                    if (uiState.appIconChangeSupported) {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_item_app_icon),
                            subtitle =
                            if (uiState.appIconRestartRequired) {
                                stringResource(CoreRes.string.message_restart_to_apply_changes)
                            } else {
                                null
                            },
                            value = uiState.appIconVariant.toReadableName(),
                            onTap = {
                                appIconBottomSheetOpened = true
                            },
                        )
                    }
                    if (uiState.isBarThemeSupported) {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_item_bar_theme),
                            value = uiState.barTheme.toReadableName(),
                            onTap = {
                                barThemeBottomSheetOpened = true
                            },
                        )
                    }

                    // NSFW section
                    SettingsHeader(
                        icon = vectorResource(CoreRes.drawable.explicit_fill),
                        title = stringResource(CoreRes.string.settings_header_nsfw),
                    )
                    if (uiState.isLogged) {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_item_blocked_and_muted),
                            disclosureIndicator = true,
                            onTap = {
                                mainRouter.openBlockedAndMuted()
                            },
                        )
                    }
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_include_nsfw),
                        value = uiState.includeNsfw,
                        onValueChange = {
                            model.reduce(SettingsMvi.Intent.ChangeIncludeNsfw(it))
                        },
                    )
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_blur_nsfw),
                        value = uiState.blurNsfw,
                        onValueChange = {
                            model.reduce(SettingsMvi.Intent.ChangeBlurNsfw(it))
                        },
                    )

                    // Debug section
                    SettingsHeader(
                        icon = vectorResource(CoreRes.drawable.bug_report),
                        title = stringResource(CoreRes.string.settings_section_debug),
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_about),
                        onTap = {
                            aboutDialogOpened = true
                        },
                    )
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_crash_report_enabled),
                        subtitle =
                        if (uiState.crashReportRestartRequired) {
                            stringResource(CoreRes.string.message_restart_to_apply_changes)
                        } else {
                            null
                        },
                        value = uiState.crashReportEnabled,
                        onValueChange = {
                            model.reduce(SettingsMvi.Intent.ChangeCrashReportEnabled(it))
                        },
                    )

                    // Other section
                    if (uiState.supportSettingsImportExport) {
                        SettingsHeader(
                            icon = vectorResource(CoreRes.drawable.handyman_fill),
                            title = stringResource(CoreRes.string.item_other),
                        )
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_item_export),
                            onTap = {
                                model.reduce(SettingsMvi.Intent.ExportSettings)
                            },
                        )
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_item_import),
                            onTap = {
                                fileInputOpened = true
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(Spacing.xxxl))
                }
            }
        },
    )

    if (uiState.loading) {
        ProgressHud()
    }

    if (languageBottomSheetOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_language),
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
            ),
            items =
            Locales.AVAILABLE_LANGUAGES.map { lang ->
                CustomModalBottomSheetItem(
                    label = lang.toLanguageName().orEmpty(),
                    trailingContent = {
                        Text(
                            text = lang.toLanguageFlag().orEmpty(),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    },
                )
            },
            onSelect = { index ->
                languageBottomSheetOpened = false
                if (index != null) {
                    val value = Locales.AVAILABLE_LANGUAGES[index]
                    model.reduce(SettingsMvi.Intent.ChangeLanguage(value))
                }
            },
        )
    }

    if (themeBottomSheetOpened) {
        val themes = listOf(UiTheme.Light, UiTheme.Dark, UiTheme.Black, UiTheme.Default)
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_theme),
            items =
            themes.map { theme ->
                CustomModalBottomSheetItem(
                    label = theme.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = theme.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                themeBottomSheetOpened = false
                if (index != null) {
                    val value = themes[index]
                    model.reduce(SettingsMvi.Intent.ChangeTheme(value))
                }
            },
        )
    }

    if (fontFamilyBottomSheetOpened) {
        val fonts =
            listOf(
                UiFontFamily.AtkinsonHyperlegible,
                UiFontFamily.Exo2,
                UiFontFamily.NotoSans,
                UiFontFamily.Default,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_font_family),
            items =
            fonts.map { family ->
                CustomModalBottomSheetItem(
                    label = family.toReadableName(),
                    customLabelStyle = family.toTypography().bodyLarge,
                )
            },
            onSelect = { index ->
                fontFamilyBottomSheetOpened = false
                if (index != null) {
                    val value = fonts[index]
                    model.reduce(SettingsMvi.Intent.ChangeFontFamily(value))
                }
            },
        )
    }

    if (fontScaleBottomSheetOpened) {
        val fontScales =
            listOf(
                UiFontScale.Largest,
                UiFontScale.Larger,
                UiFontScale.Normal,
                UiFontScale.Smaller,
                UiFontScale.Smallest,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_font_scale),
            items =
            fontScales.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                    customLabelStyle =
                    MaterialTheme.typography.bodyLarge.let { s ->
                        s.copy(fontSize = s.fontSize * it.toScaleFactor())
                    },
                )
            },
            onSelect = { index ->
                fontScaleBottomSheetOpened = false
                if (index != null) {
                    val scale = fontScales[index]
                    model.reduce(SettingsMvi.Intent.ChangeFontScale(scale))
                }
            },
        )
    }

    if (themeColorBottomSheetOpened) {
        val state = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
        )
        CustomModalBottomSheet(
            sheetState = state,
            title = stringResource(CoreRes.string.settings_item_theme),
            items =
            buildList {
                this +=
                    uiState.availableThemeColors.map { theme ->
                        CustomModalBottomSheetItem(
                            leadingContent = {
                                Box(
                                    modifier =
                                    Modifier
                                        .padding(start = Spacing.xs)
                                        .size(IconSize.m)
                                        .background(
                                            color = theme.toColor(),
                                            shape = CircleShape,
                                        ),
                                )
                            },
                            label = theme.toReadableName(),
                            trailingContent = {
                                Text(
                                    text = theme.toEmoji(),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            },
                        )
                    }
                this +=
                    CustomModalBottomSheetItem(
                        leadingContent = {
                            Box(
                                modifier =
                                Modifier
                                    .padding(start = Spacing.xs)
                                    .size(IconSize.m)
                                    .background(
                                        color =
                                        uiState.themeColor
                                            ?: MaterialTheme.colorScheme.primary,
                                        shape = CircleShape,
                                    ),
                            )
                        },
                        label = stringResource(CoreRes.string.custom_option),
                        trailingContent = {
                            Text(
                                text = "🎨",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        },
                    )
            },
            onSelect = { index ->
                themeColorBottomSheetOpened = false
                if (index != null) {
                    if (index in uiState.availableThemeColors.indices) {
                        // theme color selected
                        val value = uiState.availableThemeColors[index]
                        model.reduce(SettingsMvi.Intent.ChangeThemeColor(value.toColor()))
                    } else {
                        // custom color selected
                        customColorPickerDialogOpened = true
                    }
                }
            },
        )
    }

    if (customColorPickerDialogOpened) {
        CustomColorPickerDialog(
            initialValue = uiState.themeColor ?: MaterialTheme.colorScheme.primary,
            onClose = { newColor ->
                customColorPickerDialogOpened = false
                if (newColor != null) {
                    model.reduce(SettingsMvi.Intent.ChangeThemeColor(newColor))
                }
            },
        )
    }

    if (defaultTimelineTypeBottomSheetOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.feed_type_title),
            items =
            uiState.availableTimelineTypes.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = it.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                defaultTimelineTypeBottomSheetOpened = false
                if (index != null) {
                    val type = uiState.availableTimelineTypes[index]
                    model.reduce(SettingsMvi.Intent.ChangeDefaultTimelineType(type))
                }
            },
        )
    }

    if (urlOpeningModeBottomSheetOpened) {
        val types = uiState.availableUrlOpeningModes
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_url_opening_mode),
            items = types.map { CustomModalBottomSheetItem(label = it.toReadableName()) },
            onSelect = { index ->
                urlOpeningModeBottomSheetOpened = false
                if (index != null) {
                    val type = types[index]
                    model.reduce(SettingsMvi.Intent.ChangeUrlOpeningMode(type))
                }
            },
        )
    }

    if (defaultPostVisibilityBottomSheetOpened) {
        val types = uiState.availableVisibilities
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_default_post_visibility),
            items =
            types.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = it.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                defaultPostVisibilityBottomSheetOpened = false
                if (index != null) {
                    val type = types[index]
                    model.reduce(SettingsMvi.Intent.ChangeDefaultPostVisibility(type))
                }
            },
        )
    }

    if (defaultReplyVisibilityBottomSheetOpened) {
        val types = uiState.availableVisibilities
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_default_reply_visibility),
            items =
            types.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = it.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                defaultReplyVisibilityBottomSheetOpened = false
                if (index != null) {
                    val type = types[index]
                    model.reduce(SettingsMvi.Intent.ChangeDefaultReplyVisibility(type))
                }
            },
        )
    }

    if (markupModeBottomSheetOpened) {
        val modes = uiState.availableMarkupModes
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_markup_mode),
            items = modes.map { CustomModalBottomSheetItem(label = it.toReadableName()) },
            onSelect = { index ->
                markupModeBottomSheetOpened = false
                if (index != null) {
                    val mode = modes[index]
                    model.reduce(SettingsMvi.Intent.ChangeMarkupMode(mode))
                }
            },
        )
    }

    if (maxPostBodyLinesBottomSheetOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_max_post_body_lines),
            items = MAX_POST_BODY_LINES_OPTIONS.map {
                CustomModalBottomSheetItem(label = it.toMaxBodyLinesReadableName())
            },
            onSelect = { index ->
                maxPostBodyLinesBottomSheetOpened = false
                if (index != null) {
                    val value = MAX_POST_BODY_LINES_OPTIONS[index]
                    model.reduce(SettingsMvi.Intent.ChangeMaxPostBodyLines(value))
                }
            },
        )
    }

    if (backgroundNotificationCheckIntervalDialogOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_option_background_notification_check),
            items =
            BACKGROUND_NOTIFICATION_CHECK_INTERVALS.map {
                CustomModalBottomSheetItem(
                    label =
                    it?.getPrettyDuration(
                        secondsLabel = stringResource(CoreRes.string.time_second_short),
                        minutesLabel = stringResource(CoreRes.string.time_minute_short),
                        hoursLabel = stringResource(CoreRes.string.time_hour_short),
                        daysLabel = stringResource(CoreRes.string.date_day_short),
                        finePrecision = false,
                    ) ?: stringResource(CoreRes.string.duration_never),
                )
            },
            onSelect = { index ->
                backgroundNotificationCheckIntervalDialogOpened = false
                if (index != null) {
                    val value = BACKGROUND_NOTIFICATION_CHECK_INTERVALS[index]
                    model.reduce(
                        SettingsMvi.Intent.ChangeBackgroundNotificationCheckInterval(value),
                    )
                }
            },
        )
    }

    if (notificationModeBottomSheetOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_notification_mode),
            items =
            uiState.availableNotificationModes.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                    trailingContent = {
                        Text(
                            text =
                            when (it) {
                                NotificationMode.Disabled -> ""

                                NotificationMode.Pull ->
                                    stringResource(CoreRes.string.settings_notification_mode_pull_explanation)

                                NotificationMode.Push ->
                                    buildString {
                                        append(
                                            stringResource(CoreRes.string.settings_notification_mode_push_explanation),
                                        )
                                        append(" (")
                                        append(stringResource(CoreRes.string.experimental))
                                        append(")")
                                    }
                            },
                        )
                    },
                )
            },
            onSelect = { index ->
                notificationModeBottomSheetOpened = false
                if (index != null) {
                    val mode = uiState.availableNotificationModes[index]
                    model.reduce(SettingsMvi.Intent.ChangeNotificationMode(mode))
                }
            },
        )
    }

    if (pushNotificationDistributorBottomSheetOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_push_notification_state_no_distributor_selected),
            items =
            uiState.availablePushDistributors.map {
                CustomModalBottomSheetItem(label = it)
            },
            onSelect = { index ->
                pushNotificationDistributorBottomSheetOpened = false
                if (index != null) {
                    val distributor = uiState.availablePushDistributors[index]
                    model.reduce(SettingsMvi.Intent.SelectPushDistributor(distributor))
                }
            },
        )
    }

    if (imageLoadingModeBottomSheetOpened) {
        val values =
            listOf(
                ImageLoadingMode.Always,
                ImageLoadingMode.OnDemand,
                ImageLoadingMode.OnWifi,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_autoload_images),
            items =
            values.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                )
            },
            onSelect = { index ->
                imageLoadingModeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(
                        SettingsMvi.Intent.ChangeAutoloadImages(values[index]),
                    )
                }
            },
        )
    }

    if (appIconBottomSheetOpened) {
        val values =
            listOf(
                AppIconVariant.Default,
                AppIconVariant.Alt,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_app_icon),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    leadingContent = {
                        val painter =
                            when (value) {
                                AppIconVariant.Alt -> painterResource(CoreRes.drawable.ic_alt)
                                else -> painterResource(CoreRes.drawable.ic_default)
                            }
                        Image(
                            modifier = Modifier.size(IconSize.m),
                            painter = painter,
                            contentDescription = null,
                        )
                    },
                    label = value.toReadableName(),
                )
            },
            onSelect = { index ->
                appIconBottomSheetOpened = false
                if (index != null) {
                    val value = values[index]
                    model.reduce(SettingsMvi.Intent.ChangeAppIcon(value))
                }
            },
        )
    }

    if (fileInputOpened) {
        fileSystemManager.readFromFile(mimeTypes = arrayOf(SETTINGS_MIME_TYPE)) { content ->
            if (content != null) {
                model.reduce(SettingsMvi.Intent.ImportSettings(content))
            }
            fileInputOpened = false
        }
    }

    if (barThemeBottomSheetOpened) {
        val values =
            listOf(
                UiBarTheme.Transparent,
                UiBarTheme.Opaque,
                UiBarTheme.Solid,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_bar_theme),
            items =
            values.map { CustomModalBottomSheetItem(label = it.toReadableName()) },
            onSelect = { index ->
                barThemeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(
                        SettingsMvi.Intent.ChangeBarTheme(values[index]),
                    )
                }
            },
        )
    }

    if (commentBarThemeBottomSheetOpened) {
        val values =
            listOf(
                CommentBarTheme.Rainbow,
                CommentBarTheme.Blue,
                CommentBarTheme.Green,
                CommentBarTheme.Red,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_comment_bar_theme),
            items = values.map { barTheme ->
                val colors = themeRepository.getCommentBarColors(barTheme)
                CustomModalBottomSheetItem(
                    leadingContent = {
                        MultiColorPreview(
                            modifier =
                            Modifier
                                .padding(start = Spacing.xs)
                                .size(36.dp),
                            colors = colors,
                        )
                    },
                    label = barTheme.toReadableName(),
                    trailingContent = {
                        Text(
                            text = barTheme.toEmoji(),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    },
                )
            },
            onSelect = { index ->
                commentBarThemeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(
                        SettingsMvi.Intent.ChangeCommentBarTheme(values[index]),
                    )
                }
            },
        )
    }

    if (timelineLayoutBottomSheetOpened) {
        val values =
            listOf(
                TimelineLayout.Full,
                TimelineLayout.Compact,
                TimelineLayout.DistractionFree,
                TimelineLayout.Card,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_timeline_layout),
            items =
            values.map { CustomModalBottomSheetItem(label = it.toReadableName()) },
            onSelect = { index ->
                timelineLayoutBottomSheetOpened = false
                if (index != null) {
                    model.reduce(
                        SettingsMvi.Intent.ChangeTimelineLayout(values[index]),
                    )
                }
            },
        )
    }

    settingsContent?.also { content ->
        fileSystemManager.writeToFile(
            mimeType = SETTINGS_MIME_TYPE,
            name = SETTINGS_FILE_NAME,
            data = content,
        ) { success ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (success) {
                        successMessage
                    } else {
                        errorMessage
                    },
                )
            }
            settingsContent = null
        }
    }

    if (replyDepthBottomSheepOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_item_conversation_reply_depth),
            items = REPLY_DEPTH_VALUES.map { CustomModalBottomSheetItem(label = it.toString()) },
            onSelect = { index ->
                replyDepthBottomSheepOpened = false
                if (index != null) {
                    val value = REPLY_DEPTH_VALUES[index]
                    model.reduce(SettingsMvi.Intent.ChangeReplyDepth(value))
                }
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

    if (manageTranslationProvidersOpened) {
        val viewModelStoreOwner = rememberViewModelStoreOwner()
        val configModel: TranslationConfigMvi =
            metroViewModel<TranslationConfigViewModel>(viewModelStoreOwner)
        val configUiState by configModel.uiState.collectAsStateWithLifecycle()

        var translationProviderConfigToDelete by remember { mutableStateOf<TranslationProviderConfig?>(null) }
        var addTranslationProviderConfigDialogOpened by remember { mutableStateOf(false) }
        var optionsOffset by remember { mutableStateOf(Offset.Zero) }
        var optionsMenuOpen by remember { mutableStateOf(false) }
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
        )
        val items = configUiState.configs.map { config ->
            CustomModalBottomSheetItem(
                label = config.url,
                subtitle = config.name,
                leadingContent = {
                    RadioButton(
                        selected = config.default,
                        onClick = {},
                    )
                },
                trailingContent = {
                    val options =
                        buildList {
                            if (!config.default) {
                                this += OptionId.Delete.toOption()
                            }
                        }

                    Box {
                        if (options.isNotEmpty()) {
                            IconButton(
                                modifier = Modifier.onGloballyPositioned {
                                    optionsOffset = it.positionInParent()
                                }.clearAndSetSemantics { },
                                onClick = {
                                    optionsMenuOpen = true
                                },
                            ) {
                                Icon(
                                    imageVector = vectorResource(CoreRes.drawable.more_vert),
                                    contentDescription = stringResource(CoreRes.string.more_info),
                                )
                            }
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
                                            OptionId.Delete -> {
                                                translationProviderConfigToDelete = config
                                            }

                                            else -> Unit
                                        }
                                    },
                                )
                            }
                        }
                    }
                },
            )
        } + CustomModalBottomSheetItem(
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
            title = stringResource(CoreRes.string.settings_item_translation_provider),
            sheetState = sheetState,
            items = items,
            shouldHideOnSelect = { index ->
                // do not hide the bottom sheet when selection the last "add" action
                index in configUiState.configs.indices
            },
            onSelect = { index ->
                if (index != null) {
                    val configs = configUiState.configs
                    if (index in configs.indices) {
                        manageTranslationProvidersOpened = false
                        val selectedConfig = configs[index]
                        configModel.reduce(TranslationConfigMvi.Intent.SwitchDefault(selectedConfig))
                    } else {
                        addTranslationProviderConfigDialogOpened = true
                    }
                } else {
                    manageTranslationProvidersOpened = false
                }
            },
        )

        if (addTranslationProviderConfigDialogOpened) {
            EditTwoTextualInfosDialog(
                title = stringResource(CoreRes.string.translation_provider_config_dialog_title),
                label1 = stringResource(CoreRes.string.translation_provider_config_field_server_url),
                placeHolder1 = buildString {
                    append(stringResource(CoreRes.string.exempli_gratia))
                    append(" ")
                    append("https://libretranslate.com")
                },
                label2 = stringResource(CoreRes.string.translation_provider_config_field_api_key),
                keyboardType1 = KeyboardType.Uri,
                keyboardType2 = KeyboardType.Text,
                onClose = { url, key ->
                    addTranslationProviderConfigDialogOpened = false
                    if (url != null && key != null) {
                        configModel.reduce(TranslationConfigMvi.Intent.AddConfig(url = url, apiKey = key))
                    }
                },
            )
        }

        if (translationProviderConfigToDelete != null) {
            CustomConfirmDialog(
                title = stringResource(CoreRes.string.action_delete),
                onClose = { confirm ->
                    val config = translationProviderConfigToDelete
                    translationProviderConfigToDelete = null
                    if (confirm && config != null) {
                        configModel.reduce(TranslationConfigMvi.Intent.DeleteConfig(config))
                    }
                },
            )
        }
    }
}

private val MAX_POST_BODY_LINES_OPTIONS =
    listOf(
        Int.MAX_VALUE,
        5,
        10,
        25,
        50,
    )

private val BACKGROUND_NOTIFICATION_CHECK_INTERVALS =
    listOf(
        null,
        10.minutes,
        30.minutes,
        1.hours,
        4.hours,
    )

private val REPLY_DEPTH_VALUES =
    listOf(
        1,
        2,
        3,
        4,
        5,
    )

@Composable
private fun Int.toMaxBodyLinesReadableName(): String = when (this) {
    Int.MAX_VALUE -> stringResource(CoreRes.string.settings_option_unlimited)
    else -> this.toString()
}

private const val SETTINGS_MIME_TYPE = "application/json"
private const val SETTINGS_FILE_NAME = "raccoon4friendica_settings.json"
