package com.livefast.eattrash.raccoonforfriendica.feature.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsRow
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.SettingsSwitchRow
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_submit
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_report_comment_placeholder
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_report_item_category
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_report_item_forward
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_report_item_rules
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_report_selected_rules
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_report_title_post
import com.livefast.eattrash.raccoonforfriendica.core.resources.create_report_title_user
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_missing_rules
import com.livefast.eattrash.raccoonforfriendica.core.resources.send
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.ReportCategory
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toReadableName
import com.livefast.eattrash.raccoonforfriendica.feature.report.components.SelectViolatedRulesDialog
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(userId: String, postId: String?, modifier: Modifier = Modifier) {
    val model: CreateReportMvi = assistedMetroViewModel<CreateReportViewModel>(
        extras = CreateReportViewModel.getExtras(userId = userId, postId = postId),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val textFieldState = rememberTextFieldState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    var categoryBottomSheetOpened by remember { mutableStateOf(false) }
    var ruleSelectionOpened by remember { mutableStateOf(false) }
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val missingRulesError = stringResource(CoreRes.string.message_missing_rules)

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    CreateReportMvi.Effect.ValidationError.MissingRules ->
                        snackbarHostState.showSnackbar(message = missingRulesError)

                    CreateReportMvi.Effect.Failure ->
                        snackbarHostState.showSnackbar(message = genericError)

                    CreateReportMvi.Effect.Success -> navigationCoordinator.pop()
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier =
        modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .navigationBarsPadding()
            .safeImePadding(),
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text =
                        buildString {
                            val author = uiState.user
                            if (author != null) {
                                if (postId != null) {
                                    append(stringResource(CoreRes.string.create_report_title_post))
                                } else {
                                    append(stringResource(CoreRes.string.create_report_title_user))
                                }
                                append(" ")
                                append(author.handle)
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
                    FilledIconButton(
                        onClick = {
                            model.reduce(
                                CreateReportMvi.Intent.Submit(textFieldState.text.toString()),
                            )
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.send),
                            contentDescription = stringResource(CoreRes.string.action_submit),
                        )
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
        Column(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                ).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // category
            SettingsRow(
                title = stringResource(CoreRes.string.create_report_item_category),
                value = uiState.category.toReadableName(),
                onTap = {
                    categoryBottomSheetOpened = true
                },
            )

            // violated rules
            if (uiState.category == ReportCategory.Violation) {
                val count = uiState.violatedRuleIds.size
                SettingsRow(
                    title = stringResource(CoreRes.string.create_report_item_rules),
                    value = pluralStringResource(CoreRes.plurals.create_report_selected_rules, count, count),
                    onTap = {
                        ruleSelectionOpened = true
                    },
                )
            }

            // comment body
            OutlinedTextField(
                modifier =
                Modifier
                    .padding(
                        top = Spacing.s,
                        start = Spacing.xs,
                        end = Spacing.xs,
                    ).fillMaxWidth()
                    .height(300.dp),
                placeholder = {
                    Text(
                        text = stringResource(CoreRes.string.create_report_comment_placeholder),
                    )
                },
                state = textFieldState,
                keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences,
                ),
            )

            // forward switch
            SettingsSwitchRow(
                title = stringResource(CoreRes.string.create_report_item_forward),
                value = uiState.forward,
                onValueChange = {
                    model.reduce(CreateReportMvi.Intent.ChangeForward(it))
                },
            )
        }
    }

    if (uiState.loading) {
        ProgressHud()
    }

    if (categoryBottomSheetOpened) {
        CustomModalBottomSheet(
            items =
            uiState.availableCategories.map {
                CustomModalBottomSheetItem(label = it.toReadableName())
            },
            onSelect = { idx ->
                categoryBottomSheetOpened = false
                val categories = uiState.availableCategories
                if (idx != null && idx in categories.indices) {
                    val category = categories[idx]
                    model.reduce(CreateReportMvi.Intent.ChangeCategory(category))
                }
            },
        )
    }

    if (ruleSelectionOpened) {
        SelectViolatedRulesDialog(
            initialSelection = uiState.violatedRuleIds,
            rules = uiState.availableRules,
            onClose = { ruleIds ->
                ruleSelectionOpened = false
                if (ruleIds != null) {
                    model.reduce(CreateReportMvi.Intent.ChangeViolatedRules(ruleIds))
                }
            },
        )
    }
}
