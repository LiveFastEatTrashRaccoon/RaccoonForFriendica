package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_clear
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_search
import com.livefast.eattrash.raccoonforfriendica.core.resources.cancel
import com.livefast.eattrash.raccoonforfriendica.core.resources.search
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun SearchField(
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp),
    hint: String? = null,
    hintTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    keyboardOptions: KeyboardOptions =
        KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search,
        ),
) {
    val textColor = MaterialTheme.colorScheme.onBackground
    var height by remember { mutableFloatStateOf(0f) }

    BasicTextField(
        modifier = modifier.onGloballyPositioned {
            height = it.size.toSize().height
        },
        state = textFieldState,
        keyboardOptions = keyboardOptions,
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(textColor),
        textStyle = textStyle.copy(color = textColor),
        decorator = { innerTextField ->
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        color = backgroundColor,
                        shape =
                        with(LocalDensity.current) {
                            RoundedCornerShape((height / 2).toDp())
                        },
                    ).padding(
                        horizontal = 12.dp,
                        vertical = Spacing.s,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Icon(
                    modifier = Modifier.size(IconSize.s),
                    imageVector = vectorResource(CoreRes.drawable.search),
                    contentDescription = stringResource(CoreRes.string.action_search),
                    tint = textColor,
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    innerTextField()

                    if (textFieldState.text.isEmpty() && hint != null) {
                        Text(
                            text = hint,
                            color = textColor.copy(ANCILLARY_TEXT_ALPHA),
                            style = hintTextStyle,
                        )
                    }
                }

                if (textFieldState.text.isNotEmpty()) {
                    Icon(
                        modifier =
                        Modifier
                            .size(IconSize.s)
                            .clickable {
                                textFieldState.clearText()
                            },
                        imageVector = vectorResource(CoreRes.drawable.cancel),
                        contentDescription = stringResource(CoreRes.string.action_clear),
                        tint = textColor,
                    )
                }
            }
        },
    )
}

@Composable
@Preview
private fun SearchFieldPreview() {
    PreviewWrapper {
        SearchField(
            hint = stringResource(CoreRes.string.action_search),
            textFieldState = rememberTextFieldState(initialText = "Text"),
        )
    }
}
