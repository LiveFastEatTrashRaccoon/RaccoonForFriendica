package com.livefast.eattrash.raccoonforfriendica.feature.manageblocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforfriendica.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforfriendica.core.utils.imageload.ImagePreloadManager
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.UserPaginationManager
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.UserPaginationSpecification
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.UserRateLimitRepository
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.UserRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.AccountRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.ImageAutoloadObserver
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.SettingsRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.StopWordRepository
import com.livefast.eattrash.raccoonforfriendica.feature.manageblocks.data.ManageBlocksItem
import com.livefast.eattrash.raccoonforfriendica.feature.manageblocks.data.ManageBlocksSection
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class ManageBlocksViewModel(
    private val paginationManager: UserPaginationManager,
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
    private val userRateLimitRepository: UserRateLimitRepository,
    private val imagePreloadManager: ImagePreloadManager,
    private val imageAutoloadObserver: ImageAutoloadObserver,
    private val stopWordRepository: StopWordRepository,
) : ViewModel(),
    MviDelegate<ManageBlocksMvi.Intent, ManageBlocksMvi.State, ManageBlocksMvi.Effect>
    by DefaultMviDelegate(initialState = ManageBlocksMvi.State()),
    ManageBlocksMvi {
    private var originalStopWords: List<String> = emptyList()
    private val mutex = Mutex()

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

    override fun reduce(intent: ManageBlocksMvi.Intent) {
        when (intent) {
            is ManageBlocksMvi.Intent.ChangeSection -> handleChangeSection(intent.section)

            ManageBlocksMvi.Intent.LoadNextPage -> handleLoadNextPage()

            ManageBlocksMvi.Intent.Refresh -> handleRefresh()

            is ManageBlocksMvi.Intent.ToggleMute -> handleToggleMute(intent.userId)

            is ManageBlocksMvi.Intent.ToggleBlock -> handleToggleBlock(intent.userId)

            is ManageBlocksMvi.Intent.SetRateLimit -> handleSetRateLimit(
                handle = intent.handle,
                value = intent.rate,
            )

            is ManageBlocksMvi.Intent.AddStopWord -> handleAddStopWord(intent.word)

            is ManageBlocksMvi.Intent.RemoveStopWord -> handleRemoveStopWord(intent.word)
        }
    }

    private fun handleChangeSection(section: ManageBlocksSection) {
        viewModelScope.launch {
            if (uiState.value.loading) {
                return@launch
            }
            updateState { it.copy(section = section) }
            emitEffect(ManageBlocksMvi.Effect.BackToTop)
            refresh(initial = true)
        }
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            if (uiState.value.section != ManageBlocksSection.StopWords) {
                loadNextUserPage()
            }
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        updateState {
            it.copy(
                initial = initial,
                refreshing = !initial,
            )
        }
        mutex.withLock {
            val accountId = accountRepository.getActive()?.id
            originalStopWords = stopWordRepository.get(accountId)
        }
        val section = uiState.value.section
        when (section) {
            ManageBlocksSection.Blocked -> {
                paginationManager.reset(UserPaginationSpecification.Blocked)
                loadNextUserPage()
            }

            ManageBlocksSection.Limited -> {
                paginationManager.reset(UserPaginationSpecification.Limited)
                loadNextUserPage()
            }

            ManageBlocksSection.Muted -> {
                paginationManager.reset(UserPaginationSpecification.Muted)
                loadNextUserPage()
            }

            ManageBlocksSection.StopWords -> {
                val items = originalStopWords.map { ManageBlocksItem.StopWord(it) }
                updateState {
                    it.copy(
                        items = items,
                        initial = false,
                        canFetchMore = false,
                        refreshing = false,
                    )
                }
            }
        }
    }

    private suspend fun loadNextUserPage() {
        if (uiState.value.loading) return

        updateState { it.copy(loading = true) }
        safeCallSuspend {
            val users = paginationManager.loadNextPage()
            users.preloadImages()
            updateState {
                it.copy(
                    items = users.map { user -> ManageBlocksItem.User(user) },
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

    private fun List<UserModel>.preloadImages() {
        mapNotNull { user ->
            user.avatar?.takeIf { it.isNotEmpty() }
        }.forEach { url ->
            imagePreloadManager.preload(url)
        }
    }

    private fun handleToggleMute(userId: String) {
        viewModelScope.launch {
            val res = userRepository.unmute(userId)
            if (res != null) {
                updateState { state ->
                    state.copy(
                        items = state.items.removeMatching {
                            (it as? ManageBlocksItem.User)?.user?.id == userId
                        },
                    )
                }
            }
        }
    }

    private fun handleToggleBlock(userId: String) {
        viewModelScope.launch {
            val res = userRepository.unblock(userId)
            if (res != null) {
                updateState { state ->
                    state.copy(
                        items = state.items.removeMatching {
                            (it as? ManageBlocksItem.User)?.user?.id == userId
                        },
                    )
                }
            }
        }
    }

    private fun handleSetRateLimit(handle: String, value: Double) {
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val currentRate = userRateLimitRepository.getBy(handle = handle, accountId = accountId)
            when {
                value >= 1 && currentRate != null -> {
                    userRateLimitRepository.delete(currentRate.id)
                }

                value < 1 && currentRate != null -> {
                    userRateLimitRepository.update(currentRate.copy(rate = value))
                }
            }

            refresh()
        }
    }

    private fun handleAddStopWord(word: String) {
        if (word.isBlank()) {
            return
        }
        viewModelScope.launch {
            mutex.withLock {
                val newValues =
                    if (originalStopWords.contains(word)) {
                        originalStopWords
                    } else {
                        originalStopWords + word
                    }
                val accountId = accountRepository.getActive()?.id
                originalStopWords = newValues
                stopWordRepository.update(accountId = accountId, items = newValues)
            }
            refresh()
        }
    }

    private fun handleRemoveStopWord(word: String) {
        viewModelScope.launch {
            mutex.withLock {
                val newValues = originalStopWords - word
                val accountId = accountRepository.getActive()?.id
                originalStopWords = newValues
                stopWordRepository.update(accountId = accountId, items = newValues)
            }
            refresh()
        }
    }
}
