package com.livefast.eattrash.raccoonforfriendica.feature.settings.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.l10n.LocalStrings
import com.livefast.eattrash.raccoonforfriendica.core.resources.LocalResources
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.toReadableMessage
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@Composable
fun UserFeedbackScreen(
    modifier: Modifier = Modifier,
    model: UserFeedbackMvi = metroViewModel<UserFeedbackViewModel>(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val emailTextState = rememberTextFieldState()
    val commentState = rememberTextFieldState()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val genericError = LocalStrings.current.messageGenericError

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    is UserFeedbackMvi.Effect.Failure -> {
                        snackbarHostState.showSnackbar(message = event.message ?: genericError)
                    }

                    UserFeedbackMvi.Effect.Success -> {
                        navigationCoordinator.pop()
                    }
                }
            }.launchIn(this)
    }
    LaunchedEffect(emailTextState, model) {
        snapshotFlow { emailTextState.text.toString() }.drop(1).collect {
            model.reduce(UserFeedbackMvi.Intent.SetEmail(it))
        }
    }
    LaunchedEffect(commentState, model) {
        snapshotFlow { commentState.text.toString() }.drop(1).collect {
            model.reduce(UserFeedbackMvi.Intent.SetComment(it))
        }
    }

    Scaffold(
        modifier =
        modifier
            .navigationBarsPadding()
            .safeImePadding(),
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = LocalStrings.current.settingsAboutReportIssue,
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
                                imageVector = LocalResources.current.arrowBack,
                                contentDescription = LocalStrings.current.actionGoBack,
                            )
                        }
                    }
                },
                actions = {
                    FilledIconButton(
                        onClick = {
                            model.reduce(UserFeedbackMvi.Intent.Submit)
                        },
                    ) {
                        Icon(
                            imageVector = LocalResources.current.send,
                            contentDescription = LocalStrings.current.actionSubmit,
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
                    start = Spacing.l,
                    end = Spacing.l,
                ).consumeWindowInsets(padding)
                .safeImePadding()
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            Spacer(modifier = Modifier.height(Spacing.s))

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(text = LocalStrings.current.userFeedbackFieldEmail)
                },
                state = emailTextState,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = uiState.emailError != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false,
                ),
                supportingText = {
                    val error = uiState.emailError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                trailingIcon = {
                    if (uiState.email.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                if (emailTextState.text.isNotEmpty()) {
                                    emailTextState.clearText()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = LocalResources.current.cancel,
                                contentDescription = LocalStrings.current.actionClear,
                            )
                        }
                    }
                },
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                label = {
                    Text(text = LocalStrings.current.userFeedbackFieldComment)
                },
                state = commentState,
                isError = uiState.commentError != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences,
                ),
                placeholder = {
                    Text(
                        text = LocalStrings.current.userFeedbackCommentPlaceholder,
                    )
                },
                supportingText = {
                    val error = uiState.commentError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )
        }
    }

    if (uiState.loading) {
        ProgressHud()
    }
}
