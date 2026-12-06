package com.livefast.eattrash.raccoonforfriendica.feature.directmessages.detail

import com.livefast.eattrash.raccoonforfriendica.core.architecture.Mvi
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.DirectMessageModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel

interface ConversationMvi : Mvi<ConversationMvi.Intent, ConversationMvi.State, ConversationMvi.Effect> {
    sealed interface Intent {
        data object Refresh : Intent

        data object LoadNextPage : Intent

        data class Submit(val message: String) : Intent
    }

    data class State(
        val otherUser: UserModel? = null,
        val currentUser: UserModel? = null,
        val refreshing: Boolean = false,
        val loading: Boolean = false,
        val sendInProgress: Boolean = false,
        val initial: Boolean = true,
        val canFetchMore: Boolean = true,
        val autoloadImages: Boolean = true,
        val items: List<DirectMessageModel> = emptyList(),
    )

    sealed interface Effect {
        data object BackToTop : Effect

        data object Failure : Effect

        data object FollowUserRequired : Effect
        data object Success : Effect
    }
}
