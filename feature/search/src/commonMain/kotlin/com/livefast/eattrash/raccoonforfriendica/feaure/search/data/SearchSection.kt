package com.livefast.eattrash.raccoonforfriendica.feaure.search.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.account_section_posts
import com.livefast.eattrash.raccoonforfriendica.core.resources.circle_type_group
import com.livefast.eattrash.raccoonforfriendica.core.resources.explore_section_hashtags
import com.livefast.eattrash.raccoonforfriendica.core.resources.search_section_users
import org.jetbrains.compose.resources.stringResource

sealed interface SearchSection {
    data object Posts : SearchSection

    data object Users : SearchSection

    data object Hashtags : SearchSection

    data object Groups : SearchSection
}

@Composable
fun SearchSection.toReadableName(): String = when (this) {
    SearchSection.Posts -> stringResource(CoreRes.string.account_section_posts)
    SearchSection.Users -> stringResource(CoreRes.string.search_section_users)
    SearchSection.Hashtags -> stringResource(CoreRes.string.explore_section_hashtags)
    SearchSection.Groups -> stringResource(CoreRes.string.circle_type_group)
}
