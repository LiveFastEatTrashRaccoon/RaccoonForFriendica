package com.livefast.eattrash.raccoonforfriendica.feature.login.legacy

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SpinnerField
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.SpinnerValue
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.l10n.LocalStrings
import com.livefast.eattrash.raccoonforfriendica.core.resources.LocalResources
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.optimizedForLargeScreens
import com.livefast.eattrash.raccoonforfriendica.core.utils.compose.safeImePadding
import com.livefast.eattrash.raccoonforfriendica.core.utils.validation.toReadableMessage
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.DefaultFriendicaInstances
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@Composable
fun LegacyLoginScreen(modifier: Modifier = Modifier, model: LegacyLoginMvi = metroViewModel<LegacyLoginViewModel>()) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val nodeNameState = rememberTextFieldState(initialText = uiState.nodeName)
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val snackbarHostState = remember { SnackbarHostState() }
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val genericError = LocalStrings.current.messageGenericError
    val successMessage = LocalStrings.current.messageSuccess
    val focusManager = LocalFocusManager.current

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    is LegacyLoginMvi.Effect.Failure -> {
                        snackbarHostState.showSnackbar(message = event.message ?: genericError)
                    }

                    LegacyLoginMvi.Effect.Success -> {
                        snackbarHostState.showSnackbar(message = successMessage)
                        navigationCoordinator.pop()
                    }
                }
            }.launchIn(this)
    }
    LaunchedEffect(model, nodeNameState) {
        snapshotFlow { nodeNameState.text.toString() }.drop(1).collect {
            model.reduce(LegacyLoginMvi.Intent.SetNodeName(it))
        }
    }

    Scaffold(
        modifier = modifier.navigationBarsPadding(),
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets().optimizedForLargeScreens(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text =
                        buildString {
                            append(LocalStrings.current.buttonLogin)
                            append(" (")
                            append(LocalStrings.current.loginMethodBasic)
                            append(")")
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
                                imageVector = LocalResources.current.arrowBack,
                                contentDescription = LocalStrings.current.actionGoBack,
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
            Spacer(modifier = Modifier.height(Spacing.s))

            // instance name
            SpinnerField(
                modifier =
                Modifier.fillMaxWidth(),
                label = {
                    Text(text = LocalStrings.current.fieldNodeName)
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
                    this += SpinnerValue(title = LocalStrings.current.itemOther, value = "")
                },
                state = nodeNameState,
                isError = uiState.nodeNameError != null,
                onKeyboardAction = {
                    focusManager.moveFocus(FocusDirection.Down)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                ),
                supportingText = {
                    val error = uiState.nodeNameError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )

            // user name
            TextField(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentType = ContentType.Username + ContentType.EmailAddress
                    },
                label = {
                    Text(text = LocalStrings.current.fieldUsername)
                },
                singleLine = true,
                value = uiState.username,
                isError = uiState.usernameError != null,
                keyboardActions =
                KeyboardActions(
                    onNext = {
                        focusManager.moveFocus(FocusDirection.Down)
                    },
                ),
                keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                ),
                onValueChange = { value ->
                    model.reduce(LegacyLoginMvi.Intent.SetUsername(value))
                },
                supportingText = {
                    val error = uiState.usernameError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )

            // password
            var transformation: VisualTransformation by remember {
                mutableStateOf(PasswordVisualTransformation())
            }
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentType = ContentType.Password
                    },
                label = {
                    Text(text = LocalStrings.current.fieldPassword)
                },
                singleLine = true,
                value = uiState.password,
                isError = uiState.passwordError != null,
                keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions =
                KeyboardActions(
                    onDone = {
                        model.reduce(LegacyLoginMvi.Intent.Submit)
                    },
                ),
                onValueChange = { value ->
                    model.reduce(LegacyLoginMvi.Intent.SetPassword(value))
                },
                visualTransformation = transformation,
                trailingIcon = {
                    Image(
                        modifier =
                        Modifier.clickable {
                            transformation =
                                if (transformation == VisualTransformation.None) {
                                    PasswordVisualTransformation()
                                } else {
                                    VisualTransformation.None
                                }
                        },
                        imageVector =
                        if (transformation == VisualTransformation.None) {
                            LocalResources.current.visibilityOff
                        } else {
                            LocalResources.current.visibility
                        },
                        contentDescription = LocalStrings.current.actionToggleReveal,
                        colorFilter = ColorFilter.tint(color = MaterialTheme.colorScheme.onBackground),
                    )
                },
                supportingText = {
                    val error = uiState.passwordError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )

            Button(
                modifier = Modifier.padding(top = Spacing.l),
                onClick = {
                    focusManager.clearFocus()
                    model.reduce(LegacyLoginMvi.Intent.Submit)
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
                    Text(LocalStrings.current.buttonConfirm)
                }
            }
        }
    }
}
