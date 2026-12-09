package com.livefast.eattrash.raccoonforfriendica.feature.login.oauth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SpinnerField
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SpinnerValue
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_go_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.arrow_back
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_login
import com.livefast.eattrash.raccoonforfriendica.core.resources.exempli_gratia
import com.livefast.eattrash.raccoonforfriendica.core.resources.field_node_name
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_other
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_sign_up_1
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_sign_up_2
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_success
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.toReadableMessage
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.DefaultFriendicaInstances
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.toLoginType
import com.livefast.eattrash.raccoonforfriendica.domain.urlhandler.openExternally
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun LoginScreen(loginType: Int, modifier: Modifier = Modifier) {
    val model: LoginMvi = assistedMetroViewModel<LoginViewModel>(
        extras = LoginViewModel.getExtras(type = loginType.toLoginType()),
    )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val nodeNameState = rememberTextFieldState(initialText = uiState.nodeName)
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val focusManager = LocalFocusManager.current
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val successMessage = stringResource(CoreRes.string.message_success)

    LaunchedEffect(nodeNameState) {
        snapshotFlow { nodeNameState.text.toString() }.drop(1).collect {
            model.reduce(LoginMvi.Intent.SetNodeName(it))
        }
    }

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    is LoginMvi.Effect.OpenUrl ->
                        uriHandler.openUri(event.url)

                    is LoginMvi.Effect.Failure ->
                        snackbarHostState.showSnackbar(message = event.message ?: genericError)

                    LoginMvi.Effect.Success -> {
                        snackbarHostState.showSnackbar(message = successMessage)
                        navigationCoordinator.popUntilRoot()
                    }

                    is LoginMvi.Effect.OpenWebRegistration ->
                        uriHandler.openExternally(event.url)
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier.navigationBarsPadding(),
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = stringResource(CoreRes.string.button_login),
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
        ) {
            // instance name text field (with or without spinner)
            val keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done,
                )
            val supportingText = @Composable {
                val error = uiState.nodeNameError
                if (error != null) {
                    Text(
                        text = error.toReadableMessage(),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            if (uiState.useDropDown) {
                SpinnerField(
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.s),
                    label = {
                        Text(text = stringResource(CoreRes.string.field_node_name))
                    },
                    placeholder = {
                        Text(
                            text =
                            buildString {
                                append(stringResource(CoreRes.string.exempli_gratia))
                                append(" ")
                                append("friendica.world")
                            },
                        )
                    },
                    values =
                    buildList {
                        for (instance in DefaultFriendicaInstances) {
                            this += SpinnerValue(
                                title = buildString {
                                    append(instance.node)
                                    append("  ")
                                    append(instance.lang)
                                },
                                value = instance.node,
                            )
                        }
                        this += SpinnerValue(title = stringResource(CoreRes.string.item_other), value = "")
                    },
                    state = nodeNameState,
                    isError = uiState.nodeNameError != null,
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = {
                        model.reduce(LoginMvi.Intent.Submit)
                    },
                    supportingText = supportingText,
                )
            } else {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.s),
                    state = nodeNameState,
                    label = {
                        Text(text = stringResource(CoreRes.string.field_node_name))
                    },
                    placeholder = {
                        Text(
                            text =
                            buildString {
                                append(stringResource(CoreRes.string.exempli_gratia))
                                append(" ")
                                append("mastodon.social")
                            },
                        )
                    },
                    supportingText = supportingText,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    isError = uiState.nodeNameError != null,
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = {
                        model.reduce(LoginMvi.Intent.Submit)
                    },
                )
            }

            Text(
                modifier =
                Modifier
                    .padding(
                        top = Spacing.xs,
                        start = Spacing.xxs,
                        end = Spacing.xxs,
                    ).fillMaxWidth(),
                text =
                buildAnnotatedString {
                    append(stringResource(CoreRes.string.message_sign_up_1))
                    append(" ")
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "action-sign-up",
                            styles =
                            TextLinkStyles(
                                style =
                                SpanStyle(
                                    textDecoration = TextDecoration.Underline,
                                    color = MaterialTheme.colorScheme.primary,
                                ),
                            ),
                            linkInteractionListener = {
                                model.reduce(LoginMvi.Intent.SignUp)
                            },
                        ),
                    ) {
                        append(stringResource(CoreRes.string.message_sign_up_2))
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
            )

            Button(
                modifier = Modifier.padding(top = Spacing.l),
                onClick = {
                    focusManager.clearFocus()
                    model.reduce(LoginMvi.Intent.Submit)
                },
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (uiState.loading) {
                        CustomProgressIndicator(
                            modifier = Modifier.size(IconSize.s),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Text(stringResource(CoreRes.string.button_confirm))
                }
            }
        }
    }
}
