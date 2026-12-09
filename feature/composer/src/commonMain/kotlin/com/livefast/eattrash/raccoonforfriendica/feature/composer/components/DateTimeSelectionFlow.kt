package com.livefast.eattrash.raccoonforfriendica.feature.composer.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_cancel
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.concatDateWithTime
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.extractTimePart
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.toIso8601Timestamp
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DateTimeSelectionFlow(initialDateMillis: Long, onClose: ((String?) -> Unit)? = null) {
    var dateSelected by remember { mutableStateOf<Long?>(null) }
    var timePickerOpen by remember { mutableStateOf(false) }
    val datePickerState =
        rememberDatePickerState(
            initialSelectedDateMillis = initialDateMillis,
        )
    DatePickerDialog(
        onDismissRequest = {
            onClose?.invoke(null)
            dateSelected = null
        },
        confirmButton = {
            Button(
                onClick = {
                    dateSelected = datePickerState.selectedDateMillis
                    if (dateSelected != null) {
                        timePickerOpen = true
                    } else {
                        onClose?.invoke(null)
                    }
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_confirm))
            }
        },
        dismissButton = {
            Button(
                onClick = {
                    onClose?.invoke(null)
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_cancel))
            }
        },
    ) {
        DatePicker(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            state = datePickerState,
        )
    }

    if (timePickerOpen) {
        val initialValues = initialDateMillis.extractTimePart()
        val timePickerState =
            rememberTimePickerState(
                initialHour = initialValues.hours,
                initialMinute = initialValues.minutes,
                is24Hour = true,
            )
        DatePickerDialog(
            onDismissRequest = {
                timePickerOpen = false
                dateSelected = null
            },
            confirmButton = {
                Button(
                    onClick = {
                        timePickerOpen = false
                        val hour = timePickerState.hour
                        val minute = timePickerState.minute
                        if (dateSelected != null) {
                            val resultingDate =
                                dateSelected
                                    ?.concatDateWithTime(hour, minute, 0)
                                    ?.toIso8601Timestamp(withLocalTimezone = false)
                            onClose?.invoke(resultingDate)
                        }
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        timePickerOpen = false
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
            },
        ) {
            TimePicker(
                modifier =
                Modifier
                    .padding(top = Spacing.s)
                    .fillMaxWidth(),
                state = timePickerState,
            )
        }
    }
}
