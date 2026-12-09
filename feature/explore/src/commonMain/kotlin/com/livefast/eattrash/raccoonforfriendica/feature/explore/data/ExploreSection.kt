package com.livefast.eattrash.raccoonforfriendica.feature.explore.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_section_posts
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_section_hashtags
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_section_links
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_section_suggestions
import org.jetbrains.compose.resources.stringResource

sealed interface ExploreSection {
    data object Posts : ExploreSection

    data object Hashtags : ExploreSection

    data object Links : ExploreSection

    data object Suggestions : ExploreSection
}

@Composable
fun ExploreSection.toReadableName(): String = when (this) {
    ExploreSection.Posts -> stringResource(CoreRes.string.account_section_posts)
    ExploreSection.Hashtags -> stringResource(CoreRes.string.explore_section_hashtags)
    ExploreSection.Links -> stringResource(CoreRes.string.explore_section_links)
    ExploreSection.Suggestions -> stringResource(CoreRes.string.explore_section_suggestions)
}
