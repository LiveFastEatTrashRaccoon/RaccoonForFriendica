package com.livefast.eattrash.raccoonforfriendica.feature.gallery.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforfriendica.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforfriendica.core.architecture.updateMatching
import com.livefast.eattrash.raccoonforfriendica.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforfriendica.core.notifications.events.AlbumsUpdatedEvent
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.core.utils.uuid.getUuid
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.AlbumPhotoPaginationManager
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.AlbumPhotoPaginationSpecification
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.PhotoAlbumRepository
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.PhotoRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.ImageAutoloadObserver
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.SettingsRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AssistedInject
class AlbumDetailViewModel(
    @Assisted private val name: String,
    private val paginationManager: AlbumPhotoPaginationManager,
    private val photoRepository: PhotoRepository,
    private val albumRepository: PhotoAlbumRepository,
    private val settingsRepository: SettingsRepository,
    private val imageAutoloadObserver: ImageAutoloadObserver,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<AlbumDetailMvi.Intent, AlbumDetailMvi.State, AlbumDetailMvi.Effect>
    by DefaultMviDelegate(initialState = AlbumDetailMvi.State()),
    AlbumDetailMvi {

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
                val albums =
                    albumRepository
                        .getAll()
                        ?.distinctBy { it.name }
                        ?.filter { it.name != name }
                        .orEmpty()
                updateState { it.copy(albums = albums) }

                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: AlbumDetailMvi.Intent) {
        when (intent) {
            AlbumDetailMvi.Intent.Refresh -> handleRefresh()

            AlbumDetailMvi.Intent.LoadNextPage -> handleLoadNextPage()

            is AlbumDetailMvi.Intent.Create -> handleCreate(intent.byteArray)

            is AlbumDetailMvi.Intent.EditDescription -> handleEditDescription(
                attachment = intent.attachment,
                description = intent.description,
            )

            is AlbumDetailMvi.Intent.Move -> handleMove(attachment = intent.attachment, otherAlbum = intent.album)

            is AlbumDetailMvi.Intent.Delete -> handleDelete(intent.id)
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
        paginationManager.reset(AlbumPhotoPaginationSpecification.Default(album = name))
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        if (uiState.value.loading) return

        updateState { it.copy(loading = true) }
        safeCallSuspend {
            val items = paginationManager.loadNextPage().filter { it.thumbnail != null }
            val wasRefreshing = uiState.value.refreshing
            updateState {
                it.copy(
                    canFetchMore = paginationManager.canFetchMore,
                    items = items,
                    initial = false,
                    loading = false,
                    refreshing = false,
                )
            }
            if (wasRefreshing) {
                emitEffect(AlbumDetailMvi.Effect.BackToTop)
            }
        } ?: run {
            updateState { it.copy(loading = false, refreshing = false) }
        }
    }

    private fun handleCreate(byteArray: ByteArray) {
        viewModelScope.launch {
            val localId = getUuid()
            val originalItems = uiState.value.items
            val newItems =
                buildList {
                    this +=
                        AttachmentModel(
                            id = localId,
                            url = "",
                            loading = true,
                            album = name,
                        )
                    addAll(originalItems)
                }
            updateState { it.copy(items = newItems) }
            val attachment =
                photoRepository.create(
                    bytes = byteArray,
                    album = name,
                )
            if (attachment != null) {
                updateState { state ->
                    state.copy(
                        items = state.items.updateMatching(matcher = { it.id == localId }) { attachment },
                    )
                }
            } else {
                updateState { state ->
                    state.copy(items = state.items.removeMatching { it.id == localId })
                }
                emitEffect(AlbumDetailMvi.Effect.Failure)
            }
        }
    }

    private fun handleEditDescription(attachment: AttachmentModel, description: String) {
        viewModelScope.launch {
            updateState { it.copy(operationInProgress = true) }
            val successful =
                photoRepository.update(
                    id = attachment.id,
                    album = attachment.album.orEmpty(),
                    alt = description,
                )
            updateState { it.copy(operationInProgress = false) }
            if (successful) {
                updateState { state ->
                    state.copy(
                        items = state.items.updateMatching(matcher = { it.id == attachment.id }) {
                            it.copy(description = description)
                        },
                    )
                }
            } else {
                emitEffect(AlbumDetailMvi.Effect.Failure)
            }
        }
    }

    private fun handleMove(attachment: AttachmentModel, otherAlbum: String) {
        if (otherAlbum == name) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(operationInProgress = true) }
            val successful =
                photoRepository.update(
                    id = attachment.id,
                    album = attachment.album.orEmpty(),
                    newAlbum = otherAlbum,
                    alt = attachment.description.orEmpty(),
                )
            updateState { it.copy(operationInProgress = false) }
            if (successful) {
                updateState { state ->
                    state.copy(items = state.items.removeMatching { it.id == attachment.id })
                }
                notificationCenter.send(AlbumsUpdatedEvent)
            } else {
                emitEffect(AlbumDetailMvi.Effect.Failure)
            }
        }
    }

    private fun handleDelete(id: String) {
        viewModelScope.launch {
            updateState { it.copy(operationInProgress = true) }
            val success = photoRepository.delete(id)
            updateState { it.copy(operationInProgress = false) }
            if (success) {
                updateState { state ->
                    state.copy(items = state.items.removeMatching { it.id == id })
                }
            } else {
                emitEffect(AlbumDetailMvi.Effect.Failure)
            }
        }
    }

    companion object {
        fun getExtras(name: String) = CreationExtras {
            this[KEY_NAME] = name
        }
    }
}

private val KEY_NAME = CreationExtras.Key<String>()

@AssistedFactory
@ViewModelAssistedFactoryKey(AlbumDetailViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface AlbumDetailViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): AlbumDetailViewModel =
        create(extras[KEY_NAME] ?: error("name argument not found"))

    fun create(@Assisted name: String): AlbumDetailViewModel
}
