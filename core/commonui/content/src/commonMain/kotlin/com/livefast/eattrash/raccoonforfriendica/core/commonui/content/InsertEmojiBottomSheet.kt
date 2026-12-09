package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_submit
import com.livefast.eattrash.raccoonforfriendica.core.resources.insert_emoji_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.send
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EmojiModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertEmojiBottomSheet(
    emojis: List<EmojiModel>,
    modifier: Modifier = Modifier,
    withInsertCustom: Boolean = false,
    sheetState: SheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
    ),
    onInsert: ((EmojiModel) -> Unit)? = null,
    onInsertCustom: ((String) -> Unit)? = null,
    onClose: (() -> Unit)? = null,
) {
    val groupedEmojis = emojis.groupBy { it.category.orEmpty() }
    val categories = groupedEmojis.keys.sorted()

    ModalBottomSheet(
        modifier = modifier,
        contentWindowInsets = { WindowInsets.navigationBars },
        sheetState = sheetState,
        onDismissRequest = {
            onClose?.invoke()
        },
    ) {
        Column(
            modifier = Modifier.padding(bottom = Spacing.xs),
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                text = stringResource(CoreRes.string.insert_emoji_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(Spacing.s))

            if (withInsertCustom) {
                val textFieldState = rememberTextFieldState()
                OutlinedTextField(
                    modifier =
                    Modifier.fillMaxWidth().padding(
                        horizontal = Spacing.s,
                        vertical = Spacing.s,
                    ),
                    state = textFieldState,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                onInsertCustom?.invoke(textFieldState.text.toString())
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.send),
                                contentDescription = stringResource(CoreRes.string.action_submit),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                )
            }

            LazyVerticalStaggeredGrid(
                modifier =
                Modifier
                    .heightIn(max = 400.dp)
                    .padding(bottom = Spacing.s),
                columns = StaggeredGridCells.Fixed(count = 6),
            ) {
                for (category in categories) {
                    if (category.isNotBlank()) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            Text(
                                text = category,
                            )
                        }
                    }
                    val groupEmojis = groupedEmojis[category].orEmpty()
                    items(groupEmojis) { emoji ->
                        Box(
                            modifier =
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(CornerSize.l))
                                .then(onInsert?.let { Modifier.clickable { it(emoji) } } ?: Modifier),
                        ) {
                            CustomImage(
                                modifier =
                                Modifier
                                    .padding(Spacing.m)
                                    .widthIn(min = IconSize.m),
                                url = emoji.url,
                                contentScale = ContentScale.FillWidth,
                            )
                        }
                    }
                }
            }
        }
    }
}
