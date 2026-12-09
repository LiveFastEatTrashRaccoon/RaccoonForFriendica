package com.livefast.eattrash.raccoonforfriendica.core.resources

import kotlinx.coroutines.flow.StateFlow

interface L10nManager {
    val lang: StateFlow<String>

    fun changeLanguage(lang: String)
}
