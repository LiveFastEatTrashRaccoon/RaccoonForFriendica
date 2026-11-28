package com.livefast.eattrash.raccoonforfriendica.feature.hashtag.followed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforfriendica.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforfriendica.core.architecture.updateMatching
import com.livefast.eattrash.raccoonforfriendica.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforfriendica.core.notifications.events.TagUpdatedEvent
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.FollowedHashtagsPaginationManager
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.FollowedHashtagCache
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.TagRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.SettingsRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class FollowedHashtagsViewModel(
    private val cache: FollowedHashtagCache,
    private val paginationManager: FollowedHashtagsPaginationManager,
    private val tagRepository: TagRepository,
    private val settingsRepository: SettingsRepository,
    private val hapticFeedback: HapticFeedback,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<FollowedHashtagsMvi.Intent, FollowedHashtagsMvi.State, FollowedHashtagsMvi.Effect>
    by DefaultMviDelegate(initialState = FollowedHashtagsMvi.State()),
    FollowedHashtagsMvi {

    init {
        viewModelScope.launch {
            notificationCenter
                .subscribe(TagUpdatedEvent::class)
                .onEach { event ->
                    updateState { state ->
                        state.copy(
                            items = state.items.updateMatching(matcher = { it.name == event.tag.name }) { event.tag },
                        )
                    }
                }.launchIn(this)

            settingsRepository.current
                .onEach { settings ->
                    updateState {
                        it.copy(
                            hideNavigationBarWhileScrolling =
                            settings?.hideNavigationBarWhileScrolling ?: true,
                        )
                    }
                }.launchIn(this)

            if (uiState.value.initial) {
                val items = cache.getAll()
                if (items.isNotEmpty()) {
                    refresh(initial = true)
                } else {
                    updateState {
                        it.copy(
                            items = items,
                            initial = false,
                        )
                    }
                }
            }
        }
    }

    override fun reduce(intent: FollowedHashtagsMvi.Intent) {
        when (intent) {
            FollowedHashtagsMvi.Intent.Refresh -> handleRefresh()

            FollowedHashtagsMvi.Intent.LoadNextPage -> handleLoadNextPage()

            is FollowedHashtagsMvi.Intent.ToggleTagFollow -> handleToggleTagFollow(
                name = intent.name,
                follow = intent.newValue,
            )
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        updateState {
            it.copy(initial = initial, refreshing = !initial)
        }
        paginationManager.reset()
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        if (uiState.value.loading) return

        updateState { it.copy(loading = true) }
        safeCallSuspend {
            val posts = paginationManager.loadNextPage()
            updateState {
                it.copy(
                    items = posts,
                    canFetchMore = paginationManager.canFetchMore,
                    initial = false,
                    loading = false,
                    refreshing = false,
                )
            }
        } ?: run {
            updateState { it.copy(loading = false, refreshing = false) }
        }
    }

    private fun handleToggleTagFollow(name: String, follow: Boolean) {
        hapticFeedback.vibrate()
        viewModelScope.launch {
            updateState { state ->
                state.copy(
                    items = state.items.updateMatching(matcher = { it.name == name }) {
                        it.copy(followingPending = true)
                    },
                )
            }
            val newTag =
                if (!follow) {
                    tagRepository.unfollow(name)
                } else {
                    tagRepository.follow(name)
                }?.also {
                    notificationCenter.send(TagUpdatedEvent(tag = it))
                }
            if (newTag != null) {
                if (!follow) {
                    updateState { state ->
                        state.copy(items = state.items.removeMatching { it.name == name })
                    }
                } else {
                    updateState { state ->
                        state.copy(
                            items = state.items.updateMatching(matcher = { it.name == name }) { newTag },
                        )
                    }
                }
            }
        }
    }
}
