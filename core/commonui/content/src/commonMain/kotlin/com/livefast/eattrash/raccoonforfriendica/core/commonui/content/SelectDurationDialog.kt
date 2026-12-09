package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_cancel
import com.livefast.eattrash.raccoonforfriendica.core.resources.button_confirm
import com.livefast.eattrash.raccoonforfriendica.core.resources.date_day_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.mute_duration_indefinite
import com.livefast.eattrash.raccoonforfriendica.core.resources.select_duration_dialog_title
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_hour_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_minute_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_second_short
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getPrettyDuration
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

@Composable
fun SelectDurationDialog(
    initialValue: Duration,
    availableValues: List<Duration>,
    modifier: Modifier = Modifier,
    onClose: ((Duration?) -> Unit)? = null,
) {
    var currentSelection by remember { mutableStateOf(initialValue) }
    BasicAlertDialog(
        modifier = modifier.clip(RoundedCornerShape(CornerSize.xxl)),
        onDismissRequest = {
            onClose?.invoke(null)
        },
    ) {
        Column(
            modifier =
            Modifier
                .background(color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp))
                .padding(Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                text = stringResource(CoreRes.string.select_duration_dialog_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(availableValues) { value ->
                    Row(
                        modifier =
                        Modifier
                            .padding(vertical = Spacing.s, horizontal = Spacing.s)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                currentSelection = value
                            },
                    ) {
                        Text(
                            text =
                            if (value.isInfinite()) {
                                stringResource(CoreRes.string.mute_duration_indefinite)
                            } else {
                                value.getPrettyDuration(
                                    secondsLabel = stringResource(CoreRes.string.time_second_short),
                                    minutesLabel = stringResource(CoreRes.string.time_minute_short),
                                    hoursLabel = stringResource(CoreRes.string.time_hour_short),
                                    daysLabel = stringResource(CoreRes.string.date_day_short),
                                    finePrecision = false,
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        RadioButton(
                            modifier = Modifier.size(IconSize.s),
                            selected = value == currentSelection,
                            onClick = {
                                currentSelection = value
                            },
                        )
                    }
                }
            }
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
                        onClose?.invoke(currentSelection)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            }
        }
    }
}
