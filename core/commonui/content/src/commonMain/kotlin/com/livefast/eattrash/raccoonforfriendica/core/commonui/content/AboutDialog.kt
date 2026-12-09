package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforfriendica.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.book
import com.livefast.eattrash.raccoonforfriendica.core.resources.bug_report
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_close
import com.livefast.eattrash.raccoonforfriendica.core.resources.friendica_small
import com.livefast.eattrash.raccoonforfriendica.core.resources.gavel
import com.livefast.eattrash.raccoonforfriendica.core.resources.github
import com.livefast.eattrash.raccoonforfriendica.core.resources.matrix
import com.livefast.eattrash.raccoonforfriendica.core.resources.rss_feed
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_acknowledgements
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_app_version
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_licences
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_matrix
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_read_blog
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_report_issue
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_user_manual
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_view_friendica
import com.livefast.eattrash.raccoonforfriendica.core.resources.settings_about_view_github
import com.livefast.eattrash.raccoonforfriendica.core.resources.volunteer_activism
import com.livefast.eattrash.raccoonforfriendica.core.utils.appinfo.AppInfo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun AboutDialog(modifier: Modifier = Modifier, onClose: (() -> Unit)? = null) {
    val mainRouter = LocalUiDeps.current.mainRouter
    val appInfoRepository = LocalUiDeps.current.appInfoRepository
    val appInfo by appInfoRepository.appInfo.collectAsStateWithLifecycle()

    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke()
        },
    ) {
        AboutDialogContent(
            appInfo = appInfo,
            mainRouter = mainRouter,
            onClose = onClose,
        )
    }
}

@Composable
private fun AboutDialogContent(
    appInfo: AppInfo?,
    modifier: Modifier = Modifier,
    mainRouter: MainRouter? = null,
    onClose: (() -> Unit)? = null,
) {
    val uriHandler = LocalUriHandler.current

    fun handleAction(block: () -> Unit) {
        onClose?.invoke()
        block()
    }

    val linkItems =
        buildAboutLinks(
            onOpenUrl = { url -> handleAction { uriHandler.openUri(url) } },
            onOpenAcknowledgements = { handleAction { mainRouter?.openAcknowledgements() } },
            onOpenLicences = { handleAction { mainRouter?.openLicences() } },
        )

    Column(
        modifier =
        modifier
            .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
            .padding(Spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(CoreRes.string.settings_about),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.s))
        LazyColumn(
            modifier =
            Modifier
                .padding(vertical = Spacing.s, horizontal = Spacing.m)
                .heightIn(max = 400.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            item {
                AboutItem(
                    text = stringResource(CoreRes.string.settings_about_app_version),
                    value = appInfo?.versionCode.orEmpty(),
                )
            }
            item {
                AboutReportIssueButton(
                    onClick = {
                        handleAction {
                            mainRouter?.openUserFeedback()
                        }
                    },
                )
            }
            items(linkItems) { link ->
                AboutItem(
                    painter = link.painter,
                    icon = link.icon,
                    text = link.text,
                    textDecoration = TextDecoration.Underline,
                    onClick = link.onClick,
                )
            }
        }
        Button(
            onClick = {
                onClose?.invoke()
            },
        ) {
            Text(text = stringResource(CoreRes.string.button_close))
        }
    }
}

@Composable
private fun AboutReportIssueButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        modifier = modifier,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(CoreRes.string.settings_about_report_issue),
                style = MaterialTheme.typography.labelLarge,
            )
            Icon(
                imageVector = vectorResource(CoreRes.drawable.bug_report),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun buildAboutLinks(
    onOpenUrl: (String) -> Unit,
    onOpenAcknowledgements: () -> Unit,
    onOpenLicences: () -> Unit,
): List<AboutLinkSpec> = listOf(
    AboutLinkSpec(
        painter = painterResource(CoreRes.drawable.github),
        text = stringResource(CoreRes.string.settings_about_view_github),
        onClick = { onOpenUrl(AboutConstants.HOMEPAGE_URL) },
    ),
    AboutLinkSpec(
        icon = vectorResource(CoreRes.drawable.rss_feed),
        text = stringResource(CoreRes.string.settings_about_read_blog),
        onClick = { onOpenUrl(AboutConstants.BLOG_URL) },
    ),
    AboutLinkSpec(
        painter = painterResource(CoreRes.drawable.friendica_small),
        text = stringResource(CoreRes.string.settings_about_view_friendica),
        onClick = { onOpenUrl(AboutConstants.GROUP_URL) },
    ),
    AboutLinkSpec(
        painter = painterResource(CoreRes.drawable.matrix),
        text = stringResource(CoreRes.string.settings_about_matrix),
        onClick = { onOpenUrl(AboutConstants.MATRIX_URL) },
    ),
    AboutLinkSpec(
        icon = vectorResource(CoreRes.drawable.book),
        text = stringResource(CoreRes.string.settings_about_user_manual),
        onClick = { onOpenUrl(AboutConstants.MANUAL_URL) },
    ),
    AboutLinkSpec(
        icon = vectorResource(CoreRes.drawable.volunteer_activism),
        text = stringResource(CoreRes.string.settings_about_acknowledgements),
        onClick = onOpenAcknowledgements,
    ),
    AboutLinkSpec(
        icon = vectorResource(CoreRes.drawable.gavel),
        text = stringResource(CoreRes.string.settings_about_licences),
        onClick = onOpenLicences,
    ),
)

private data class AboutLinkSpec(
    val text: String,
    val painter: Painter? = null,
    val icon: ImageVector? = null,
    val onClick: () -> Unit,
)

@Composable
private fun AboutItem(
    text: String,
    modifier: Modifier = Modifier,
    painter: Painter? = null,
    icon: ImageVector? = null,
    textDecoration: TextDecoration = TextDecoration.None,
    value: String = "",
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
        modifier
            .padding(
                horizontal = Spacing.xs,
                vertical = Spacing.s,
            )
            .then(
                onClick?.let {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = it,
                    )
                } ?: Modifier,
            ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val imageModifier = Modifier.size(22.dp)
        if (painter != null) {
            Image(
                modifier = imageModifier,
                painter = painter,
                contentDescription = null,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
            )
        } else if (icon != null) {
            Image(
                modifier = imageModifier,
                imageVector = icon,
                contentDescription = null,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = textDecoration,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.weight(1f))

        if (value.isNotEmpty()) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

private object AboutConstants {
    const val HOMEPAGE_URL = "https://github.com/LiveFastEatTrashRaccoon/RaccoonForFriendica"
    const val BLOG_URL = "https://livefasteattrashraccoon.github.io/blog"
    const val GROUP_URL = "https://poliverso.org/profile/raccoonforfriendicaapp"
    const val MANUAL_URL = "https://livefasteattrashraccoon.github.io/RaccoonForFriendica/manual/en"
    const val MATRIX_URL = "https://matrix.to/#/#raccoonforfriendicaapp:matrix.org"
}

@Composable
@Preview
private fun AboutDialogContentPreview() {
    PreviewWrapper {
        AboutDialogContent(
            appInfo = AppInfo(
                versionCode = "1.0.0",
                isDebug = true,
            ),
            mainRouter = null,
        )
    }
}
