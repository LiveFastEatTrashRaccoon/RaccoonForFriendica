package com.livefast.eattrash.raccoonforfriendica.feature.directmessages.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforfriendica.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.ConversationModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.DirectMessagesPaginationManager
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.DirectMessagesPaginationSpecification
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.IdentityRepository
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
class ConversationListViewModel(
    private val paginationManager: DirectMessagesPaginationManager,
    private val identityRepository: IdentityRepository,
    private val settingsRepository: SettingsRepository,
    private val imageAutoloadObserver: ImageAutoloadObserver,
) : ViewModel(),
    MviDelegate<ConversationListMvi.Intent, ConversationListMvi.State, ConversationListMvi.Effect>
    by DefaultMviDelegate(initialState = ConversationListMvi.State()),
    ConversationListMvi {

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

            identityRepository.currentUser
                .onEach { currentUser ->
                    updateState { it.copy(currentUserId = currentUser?.id) }
                    viewModelScope.launch {
                        refresh(initial = true)
                    }
                }.launchIn(this)
        }
    }

    override fun reduce(intent: ConversationListMvi.Intent) {
        when (intent) {
            ConversationListMvi.Intent.Refresh -> handleRefresh()
            ConversationListMvi.Intent.LoadNextPage -> handleLoadNextPage()
            is ConversationListMvi.Intent.MarkConversationAsRead -> handleMarkConversationAsRead(intent.index)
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

    private fun handleMarkConversationAsRead(index: Int) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    items =
                    it.items.mapIndexed { idx, conversation ->
                        if (idx == index) {
                            conversation.copy(unreadCount = 0)
                        } else {
                            conversation
                        }
                    },
                )
            }
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        updateState {
            it.copy(initial = initial, refreshing = !initial)
        }
        paginationManager.reset(
            DirectMessagesPaginationSpecification.All,
        )
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        if (uiState.value.loading) return

        updateState { it.copy(loading = true) }
        val currentUserId = uiState.value.currentUserId
        safeCallSuspend {
            val items =
                paginationManager
                    .loadNextPage()
                    .groupBy { it.parentUri }
                    .map { it.value }
                    .mapNotNull { messages ->
                        val lastMessage =
                            messages.takeIf { it.isNotEmpty() }?.maxBy { it.created.orEmpty() }
                        val user =
                            lastMessage?.sender?.takeIf { it.id != currentUserId }
                                ?: lastMessage?.recipient
                        if (user == null || lastMessage == null) {
                            null
                        } else {
                            ConversationModel(
                                otherUser = user,
                                lastMessage = lastMessage,
                                messageCount = messages.size,
                                unreadCount = messages.count { m -> !m.read },
                            )
                        }
                    }
            val wasRefreshing = uiState.value.refreshing
            updateState {
                it.copy(
                    items = items,
                    canFetchMore = paginationManager.canFetchMore,
                    initial = false,
                    loading = false,
                    refreshing = false,
                )
            }
            if (wasRefreshing) {
                emitEffect(ConversationListMvi.Effect.BackToTop)
            }
        } ?: run {
            updateState { it.copy(loading = false, refreshing = false) }
        }
    }
}
