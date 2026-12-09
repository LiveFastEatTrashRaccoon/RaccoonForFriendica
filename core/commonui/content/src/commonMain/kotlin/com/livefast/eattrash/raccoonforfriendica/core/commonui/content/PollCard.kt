package com.livefast.eattrash.raccoonforfriendica.core.commonui.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforfriendica.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforfriendica.core.commonui.components.CustomProgressIndicator
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_hide_results
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_show_results
import com.livefast.eattrash.raccoonforfriendica.core.resources.action_vote
import com.livefast.eattrash.raccoonforfriendica.core.resources.check
import com.livefast.eattrash.raccoonforfriendica.core.resources.date_day_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.highest_score
import com.livefast.eattrash.raccoonforfriendica.core.resources.poll_expired
import com.livefast.eattrash.raccoonforfriendica.core.resources.poll_expires_in
import com.livefast.eattrash.raccoonforfriendica.core.resources.poll_vote
import com.livefast.eattrash.raccoonforfriendica.core.resources.short_unavailable
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_hour_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_minute_short
import com.livefast.eattrash.raccoonforfriendica.core.resources.time_second_short
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getDurationFromNowToDate
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getPrettyDuration
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EmojiModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PollModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PollOptionModel
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.math.roundToInt

private const val PERCENTAGE_SCALE_FACTOR = 1000
private const val PERCENTAGE_ROUNDING_DIVISOR = 10f
private const val PERCENTAGE_DECIMAL_FACTOR = 10
private const val HIGHEST_SCORE_BACKGROUND_ALPHA = 0.1f

private fun PollOptionModel.getPercentage(total: Int): Float = if (total == 0) {
    0f
} else {
    ((votes / total.toFloat()) * PERCENTAGE_SCALE_FACTOR).roundToInt() / PERCENTAGE_ROUNDING_DIVISOR
}

@Composable
fun PollCard(
    poll: PollModel,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emojis: List<EmojiModel> = emptyList(),
    onVote: ((List<Int>) -> Unit)? = null,
) {
    val canVote = enabled && !poll.expired && poll.ownVotes.isEmpty()
    var showingResults by remember { mutableStateOf(false) }
    val selectedOptions = remember { mutableStateListOf<Int>() }
    val maxPercentage = poll.options.maxOf { it.getPercentage(poll.votes) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Spacer(modifier = Modifier.height(Spacing.xs))

        poll.options.forEachIndexed { index, option ->
            val percentage = option.getPercentage(poll.votes)
            val isVoted = selectedOptions.contains(index)
            PollCardOption(
                modifier = Modifier.fillMaxWidth(),
                title = option.title,
                emojis = emojis,
                percentage = percentage,
                enabled = canVote,
                reactToClickEnabled = !showingResults,
                isCurrentVote = isVoted && !showingResults,
                isOwnVote = poll.ownVotes.contains(index),
                isShowingResults = showingResults || poll.expired,
                isScoreHigher = (showingResults || poll.expired) && percentage > 0 && percentage >= maxPercentage,
                onVote = {
                    if (isVoted) {
                        selectedOptions -= index
                    } else {
                        if (!poll.multiple) {
                            selectedOptions.clear()
                        }
                        selectedOptions += index
                    }
                },
            )
        }

        PollCardFooter(
            modifier = Modifier.padding(horizontal = Spacing.xxs),
            expired = poll.expired,
            expirationDate = poll.expiresAt,
            votes = poll.votes,
            isShowingResults = showingResults,
            onChangeShowingResults = { newValue ->
                showingResults = newValue
            },
        )

        if (canVote) {
            Button(
                enabled = selectedOptions.isNotEmpty() && !showingResults,
                content = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (poll.loading) {
                            CustomProgressIndicator(
                                modifier = Modifier.size(IconSize.s),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(CoreRes.string.action_vote),
                            textAlign = TextAlign.Center,
                        )
                    }
                },
                onClick = {
                    if (!poll.loading) {
                        onVote?.invoke(selectedOptions)
                    }
                },
            )
        }
    }
}

@Composable
private fun PollCardOption(
    title: String,
    modifier: Modifier = Modifier,
    percentage: Float = 0f,
    enabled: Boolean = false,
    reactToClickEnabled: Boolean = false,
    isCurrentVote: Boolean = false,
    isScoreHigher: Boolean = false,
    isOwnVote: Boolean = false,
    isShowingResults: Boolean = false,
    emojis: List<EmojiModel> = emptyList(),
    onVote: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(CornerSize.xl)

    Row(
        modifier =
        modifier
            .padding(vertical = Spacing.xxxs)
            .border(
                width = Dp.Hairline,
                color = MaterialTheme.colorScheme.onBackground,
                shape = RoundedCornerShape(CornerSize.xl),
            ).then(
                if (isScoreHigher) {
                    Modifier.background(
                        color = MaterialTheme.colorScheme.onBackground.copy(HIGHEST_SCORE_BACKGROUND_ALPHA),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            ).clip(shape)
            .then(
                if (enabled && reactToClickEnabled && onVote != null) {
                    Modifier.clickable(onClick = onVote)
                } else {
                    Modifier
                },
            ).padding(vertical = Spacing.s, horizontal = Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        // leading part
        Box(
            modifier =
            Modifier
                .size(IconSize.s)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground,
                    shape = CircleShape,
                ),
        ) {
            if (isCurrentVote) {
                Box(
                    modifier =
                    Modifier
                        .padding(Spacing.xs)
                        .fillMaxSize()
                        .background(
                            color = MaterialTheme.colorScheme.onBackground,
                            shape = CircleShape,
                        ),
                )
            } else if (isOwnVote || (!enabled && isScoreHigher)) {
                Icon(
                    modifier =
                    Modifier
                        .padding(Spacing.xxs)
                        .fillMaxSize(),
                    imageVector = vectorResource(CoreRes.drawable.check),
                    contentDescription = stringResource(CoreRes.string.highest_score),
                )
            }
        }

        // option title
        TextWithCustomEmojis(
            modifier = Modifier.weight(1f).padding(start = Spacing.xxs),
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            emojis = emojis,
        )

        // trailing part
        if (isShowingResults) {
            Text(
                modifier = Modifier.widthIn(min = 40.dp),
                text =
                buildString {
                    val scaled = (percentage * PERCENTAGE_DECIMAL_FACTOR).roundToInt()
                    if (scaled % PERCENTAGE_DECIMAL_FACTOR == 0) {
                        append(percentage.roundToInt())
                    } else {
                        append(percentage)
                    }
                    append("%")
                },
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA),
            )
        }
    }
}

@Composable
private fun PollCardFooter(
    modifier: Modifier = Modifier,
    votes: Int = 0,
    expired: Boolean = false,
    expirationDate: String? = null,
    isShowingResults: Boolean = false,
    onChangeShowingResults: ((Boolean) -> Unit)? = null,
) {
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(ANCILLARY_TEXT_ALPHA)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text =
            buildString {
                append(pluralStringResource(CoreRes.plurals.poll_vote, votes, votes))
                append(" • ")
                if (expired) {
                    append(stringResource(CoreRes.string.poll_expired))
                } else {
                    val remainingTime =
                        expirationDate
                            ?.let {
                                getDurationFromNowToDate(it)
                            }?.getPrettyDuration(
                                secondsLabel = stringResource(CoreRes.string.time_second_short),
                                minutesLabel = stringResource(CoreRes.string.time_minute_short),
                                hoursLabel = stringResource(CoreRes.string.time_hour_short),
                                daysLabel = stringResource(CoreRes.string.date_day_short),
                                finePrecision = false,
                            ) ?: stringResource(CoreRes.string.short_unavailable)
                    append(stringResource(CoreRes.string.poll_expires_in))
                    append(" ")
                    append(remainingTime)
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = ancillaryColor,
            modifier = Modifier.weight(1f),
        )

        if (!expired) {
            TwoStateButton(
                isProminent = isShowingResults,
                label = stringResource(CoreRes.string.action_hide_results),
                prominentLabel = stringResource(CoreRes.string.action_show_results),
                prominentColor = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp),
                onValueChange = onChangeShowingResults,
            )
        }
    }
}
