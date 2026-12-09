package com.livefast.eattrash.raccoonforfriendica.domain.content.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.quote_policy_followers
import com.livefast.eattrash.raccoonforfriendica.core.resources.quote_policy_nobody
import com.livefast.eattrash.raccoonforfriendica.core.resources.quote_policy_public
import org.jetbrains.compose.resources.stringResource

sealed interface QuotePolicy {
    data object Public : QuotePolicy
    data object Followers : QuotePolicy
    data object Nobody : QuotePolicy
}

@Composable
fun QuotePolicy.toReadableName(): String = when (this) {
    QuotePolicy.Followers -> stringResource(CoreRes.string.quote_policy_followers)
    QuotePolicy.Nobody -> stringResource(CoreRes.string.quote_policy_nobody)
    QuotePolicy.Public -> stringResource(CoreRes.string.quote_policy_public)
}
