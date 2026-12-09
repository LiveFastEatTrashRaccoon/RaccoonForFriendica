package com.livefast.eattrash.raccoonforfriendica.core.commonui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.di.PreviewWrapper
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_edit
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_cancel
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.color_picker_dialog_insert_hex
import com.livefast.eattrash.raccoonforfriendica.core.resources.color_picker_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.edit
import com.livefast.eattrash.raccoonforfriendica.core.resources.message_invalid_field
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun CustomColorPickerDialog(
    initialValue: Color,
    modifier: Modifier = Modifier,
    allowManualSelection: Boolean = false,
    onClose: ((Color?) -> Unit)? = null,
) {
    var selectedColor by remember { mutableStateOf(initialValue) }
    var selectedColorHex by remember { mutableStateOf("") }
    var manualInputDialogOpen by remember { mutableStateOf(false) }

    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke(null)
        },
    ) {
        CustomColorPickerDialogContent(
            initialValue = initialValue,
            selectedValue = selectedColor,
            selectedValueHex = selectedColorHex,
            allowManualSelection = allowManualSelection,
            onClose = onClose,
            onSelect = { color, hex ->
                selectedColor = color
                selectedColorHex = hex
            },
            onOpenManualDialog = {
                manualInputDialogOpen = true
            },
        )
    }

    if (manualInputDialogOpen) {
        var isError by remember { mutableStateOf(false) }
        var label by remember { mutableStateOf("") }
        val invalidFieldMessage = stringResource(CoreRes.string.message_invalid_field)

        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.color_picker_dialog_insert_hex),
            value = selectedColorHex,
            label = label,
            isError = isError,
            singleLine = true,
            onClose = { value ->
                val newColor = value?.toColor()
                when {
                    value != null && newColor == null -> {
                        isError = true
                        label = invalidFieldMessage
                    }

                    newColor != null -> {
                        isError = false
                        label = ""
                        selectedColorHex = value
                        selectedColor = newColor
                        manualInputDialogOpen = false
                    }

                    else -> manualInputDialogOpen = false
                }
            },
        )
    }
}

@Composable
private fun CustomColorPickerDialogContent(
    initialValue: Color,
    selectedValue: Color,
    selectedValueHex: String,
    modifier: Modifier = Modifier,
    allowManualSelection: Boolean = false,
    onClose: ((Color?) -> Unit)? = null,
    onSelect: ((Color, String) -> Unit)? = null,
    onOpenManualDialog: (() -> Unit)? = null,
) {
    val controller = rememberColorPickerController()

    Column(
        modifier =
        modifier
            .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
            .padding(Spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        Text(
            text = stringResource(CoreRes.string.color_picker_dialog_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(Spacing.s))

        HsvColorPicker(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(Spacing.m),
            controller = controller,
            initialColor = initialValue,
            onColorChanged = { colorEnvelope: ColorEnvelope ->
                onSelect?.invoke(colorEnvelope.color, colorEnvelope.hexCode)
            },
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                Modifier
                    .border(
                        color = selectedValue,
                        width = Dp.Hairline,
                        shape = RoundedCornerShape(CornerSize.xxl),
                    ).padding(
                        horizontal = Spacing.m,
                        vertical = Spacing.s,
                    ),
            ) {
                SelectionContainer {
                    Text(
                        text = "#$selectedValueHex",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = selectedValue,
                    )
                }
            }
            if (allowManualSelection) {
                FilledIconButton(
                    onClick = {
                        onOpenManualDialog?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.edit),
                        contentDescription = stringResource(CoreRes.string.action_edit),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.s))

        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    onClose?.invoke(null)
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_cancel))
            }
            Button(
                onClick = {
                    onClose?.invoke(selectedValue)
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_confirm))
            }
        }
    }
}

@Composable
@Preview
private fun CustomColorPickerDialogContentPreview() {
    PreviewWrapper {
        CustomColorPickerDialogContent(
            initialValue = Color.Red,
            selectedValue = Color.Red,
            selectedValueHex = "ff0000",
            allowManualSelection = true,
        )
    }
}

private val VALID_NUMBER_LENGTHS = listOf(6, 8)
private const val HEX_BASE = 16

private fun String.toColor(): Color? {
    val sanitized =
        if (startsWith("#")) {
            substring(1)
        } else {
            this
        }
    return when {
        sanitized.length in VALID_NUMBER_LENGTHS ->
            sanitized.toLongOrNull(HEX_BASE)?.let { Color(it) }

        else -> null
    }
}
