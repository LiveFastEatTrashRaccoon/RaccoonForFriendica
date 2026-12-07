package com.livefast.eattrash.raccoonforfriendica.feature.composer.data

import com.livefast.eattrash.raccoonforfriendica.domain.content.data.ContentRegexes

internal enum class ComposerTokenType(val regex: Regex, val prefix: String) {
    Mention(regex = ContentRegexes.USER_MENTION, prefix = "@"),
    Hashtag(regex = ContentRegexes.HASHTAG, prefix = "#"),
}
