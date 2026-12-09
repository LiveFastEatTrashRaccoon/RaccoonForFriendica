package com.livefast.eattrash.raccoonforfriendica.feature.profile.loginintro

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpOffset
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.Option
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionCallback
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.OptionId
import com.livefast.eattrash.raccoonforfriendica.core.commonui.content.toOption
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_login
import com.livefast.eattrash.raccoonforfriendica.core.resources.friendica_logo
import com.livefast.eattrash.raccoonforfriendica.core.resources.help_me_choose_an_instance
import com.livefast.eattrash.raccoonforfriendica.core.resources.info
import com.livefast.eattrash.raccoonforfriendica.core.resources.item_other
import com.livefast.eattrash.raccoonforfriendica.core.resources.login_friendica_header
import com.livefast.eattrash.raccoonforfriendica.core.resources.login_mastodon_header
import com.livefast.eattrash.raccoonforfriendica.core.resources.login_method_basic
import com.livefast.eattrash.raccoonforfriendica.core.resources.login_more_info_bottom_sheet_content
import com.livefast.eattrash.raccoonforfriendica.core.resources.login_subtitle
import com.livefast.eattrash.raccoonforfriendica.core.resources.login_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.mastodon_logo
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_info
import com.livefast.eattrash.raccoonforfriendica.core.resources.more_vert
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.LoginType
import com.livefast.eattrash.raccoonforfriendica.domain.urlhandler.openExternally
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginIntroScreen(modifier: Modifier = Modifier, model: LoginIntroMvi = metroViewModel<LoginIntroViewModel>()) {
    val uriHandler = LocalUriHandler.current
    val fullColor = MaterialTheme.colorScheme.onBackground
    var moreInfoBottomSheetOpened by remember { mutableStateOf(false) }

    Column(
        modifier =
        modifier
            .padding(Spacing.s)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Text(
            modifier =
            Modifier.fillMaxWidth().padding(top = Spacing.m),
            text = stringResource(CoreRes.string.login_title),
            style = MaterialTheme.typography.titleLarge,
            color = fullColor,
        )
        Text(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    top = Spacing.s,
                    start = Spacing.xs,
                    end = Spacing.xs,
                ),
            text = stringResource(CoreRes.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = fullColor,
        )
        PlatformLink(
            title = stringResource(CoreRes.string.more_info),
            onClick = {
                moreInfoBottomSheetOpened = true
            },
        )

        PlatformHeader(
            modifier = Modifier.padding(top = Spacing.m),
            title = stringResource(CoreRes.string.login_friendica_header),
            painter = painterResource(CoreRes.drawable.friendica_logo),
            onClickInfo = {
                uriHandler.openExternally(LoginIntroLinks.ABOUT_FRIENDICA)
            },
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                model.reduce(LoginIntroMvi.Intent.StartOauth2Flow(LoginType.Friendica))
            },
        ) {
            Text(text = stringResource(CoreRes.string.button_login))
        }

        PlatformLink(
            title = stringResource(CoreRes.string.help_me_choose_an_instance),
            onClick = {
                uriHandler.openExternally(LoginIntroLinks.FRIENDICA_INSTANCE_HELP)
            },
            options =
            buildList {
                this +=
                    CustomOptions.LegacyLogin.toOption(
                        label =
                        buildString {
                            append(stringResource(CoreRes.string.button_login))
                            append(" (")
                            append(stringResource(CoreRes.string.login_method_basic))
                            append(")")
                        },
                    )
            },
            onSelectOption = { optionId ->
                when (optionId) {
                    CustomOptions.LegacyLogin ->
                        model.reduce(LoginIntroMvi.Intent.StartLegacyFlow)

                    else -> Unit
                }
            },
        )

        HorizontalDivider(modifier = Modifier.padding(top = Spacing.s))

        PlatformHeader(
            modifier = Modifier.padding(top = Spacing.xs),
            title = stringResource(CoreRes.string.login_mastodon_header),
            painter = painterResource(CoreRes.drawable.mastodon_logo),
            onClickInfo = {
                uriHandler.openExternally(LoginIntroLinks.ABOUT_MASTODON)
            },
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                model.reduce(
                    LoginIntroMvi.Intent.StartOauth2Flow(LoginType.Mastodon),
                )
            },
        ) {
            Text(text = stringResource(CoreRes.string.button_login))
        }
        PlatformLink(
            title = stringResource(CoreRes.string.help_me_choose_an_instance),
            onClick = {
                uriHandler.openExternally(LoginIntroLinks.MASTODON_INSTANCE_HELP)
            },
        )
    }

    if (moreInfoBottomSheetOpened) {
        ModalBottomSheet(
            contentWindowInsets = { WindowInsets.navigationBars },
            onDismissRequest = {
                moreInfoBottomSheetOpened = false
            },
        ) {
            Column(
                modifier = Modifier.padding(bottom = Spacing.xs),
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    text = stringResource(CoreRes.string.button_login),
                    style = MaterialTheme.typography.titleMedium,
                    color = fullColor,
                )
                Spacer(modifier = Modifier.height(Spacing.s))
                Text(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.m),
                    text = stringResource(CoreRes.string.login_more_info_bottom_sheet_content),
                    style = MaterialTheme.typography.bodyMedium,
                    color = fullColor,
                )
            }
        }
    }
}

@Composable
private fun PlatformHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    painter: Painter? = null,
    onClickInfo: (() -> Unit)? = null,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground

    Row(
        modifier = modifier.padding(horizontal = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        val imageSize = IconSize.m
        if (icon != null) {
            Icon(
                modifier = Modifier.size(imageSize),
                imageVector = icon,
                contentDescription = null,
                tint = fullColor,
            )
        } else if (painter != null) {
            Image(
                modifier = Modifier.size(imageSize),
                painter = painter,
                contentDescription = null,
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = fullColor,
        )
        if (onClickInfo != null) {
            Icon(
                modifier =
                Modifier
                    .padding(end = Spacing.xs)
                    .clip(CircleShape)
                    .clickable(onClick = onClickInfo),
                imageVector = vectorResource(CoreRes.drawable.info),
                contentDescription = stringResource(CoreRes.string.more_info),
            )
        }
    }
}

@Composable
private fun PlatformLink(
    title: String,
    modifier: Modifier = Modifier,
    underline: Boolean = true,
    onClick: (() -> Unit)? = null,
    options: List<Option> = emptyList(),
    onSelectOption: OptionCallback? = null,
) {
    Row(
        modifier =
        modifier
            .padding(start = Spacing.xs)
            .clip(RoundedCornerShape(CornerSize.l))
            .padding(horizontal = Spacing.xs, vertical = Spacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text =
            buildAnnotatedString {
                pushLink(
                    LinkAnnotation.Clickable("action") {
                        onClick?.invoke()
                    },
                )
                append(title)
                pop()
            },
            style = MaterialTheme.typography.bodyMedium,
            textDecoration = if (underline) TextDecoration.Underline else TextDecoration.None,
            color = MaterialTheme.colorScheme.primary,
        )

        if (options.isNotEmpty()) {
            Box {
                var optionsOffset by remember { mutableStateOf(Offset.Zero) }
                var optionsMenuOpen by remember { mutableStateOf(false) }
                IconButton(
                    modifier =
                    Modifier
                        .padding(end = Spacing.xxs)
                        .size(IconSize.m)
                        .onGloballyPositioned {
                            optionsOffset = it.positionInParent()
                        },
                    onClick = {
                        optionsMenuOpen = true
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.more_vert),
                        contentDescription = stringResource(CoreRes.string.item_other),
                        tint = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA),
                    )
                }
                if (optionsMenuOpen) {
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
                        options.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(text = option.label)
                                },
                                onClick = {
                                    optionsMenuOpen = false
                                    onSelectOption?.invoke(option.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private sealed interface CustomOptions : OptionId.Custom {
    data object LegacyLogin : CustomOptions
}
