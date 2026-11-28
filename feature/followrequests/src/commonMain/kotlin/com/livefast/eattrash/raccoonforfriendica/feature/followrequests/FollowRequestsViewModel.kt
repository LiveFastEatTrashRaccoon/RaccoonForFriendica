package com.livefast.eattrash.raccoonforfriendica.feature.followrequests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforfriendica.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforfriendica.core.architecture.updateMatching
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.FollowRequestPaginationManager
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.UserRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.ImageAutoloadObserver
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
class FollowRequestsViewModel(
    private val paginationManager: FollowRequestPaginationManager,
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    private val imageAutoloadObserver: ImageAutoloadObserver,
) : ViewModel(),
    MviDelegate<FollowRequestsMvi.Intent, FollowRequestsMvi.State, FollowRequestsMvi.Effect>
    by DefaultMviDelegate(initialState = FollowRequestsMvi.State()),
    FollowRequestsMvi {

    init {
        viewModelScope.launch {
            imageAutoloadObserver.enabled
                .onEach { autoloadImages ->
                    updateState {
                        it.copy(
                            autoloadImages = autoloadImages,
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
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: FollowRequestsMvi.Intent) {
        when (intent) {
            FollowRequestsMvi.Intent.Refresh -> handleRefresh()
            FollowRequestsMvi.Intent.LoadNextPage -> handleLoadNextPage()
            is FollowRequestsMvi.Intent.Accept -> handleAccept(intent.id)
            is FollowRequestsMvi.Intent.Reject -> handleReject(intent.id)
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
        safeCall {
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

    private fun handleAccept(id: String) {
        viewModelScope.launch {
            updateState { state ->
                state.copy(
                    items = state.items.updateMatching(matcher = { it.id == id }) {
                        it.copy(relationshipStatusPending = true)
                    },
                )
            }
            val success = userRepository.acceptFollowRequest(id)
            if (success) {
                updateState { state ->
                    state.copy(items = state.items.removeMatching { it.id == id })
                }
            } else {
                updateState { state ->
                    state.copy(
                        items = state.items.updateMatching(matcher = { it.id == id }) {
                            it.copy(relationshipStatusPending = false)
                        },
                    )
                }
                emitEffect(FollowRequestsMvi.Effect.Failure)
            }
        }
    }

    private fun handleReject(id: String) {
        viewModelScope.launch {
            updateState { state ->
                state.copy(
                    items = state.items.updateMatching(matcher = { it.id == id }) {
                        it.copy(relationshipStatusPending = true)
                    },
                )
            }
            val success = userRepository.rejectFollowRequest(id)
            if (success) {
                updateState { state ->
                    state.copy(items = state.items.removeMatching { it.id == id })
                }
            } else {
                updateState { state ->
                    state.copy(
                        items = state.items.updateMatching(matcher = { it.id == id }) {
                            it.copy(relationshipStatusPending = false)
                        },
                    )
                }
                emitEffect(FollowRequestsMvi.Effect.Failure)
            }
        }
    }
}
