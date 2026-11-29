package com.livefast.eattrash.raccoonforfriendica.feature.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforfriendica.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforfriendica.core.architecture.updateMatching
import com.livefast.eattrash.raccoonforfriendica.core.utils.imageload.BlurHashRepository
import com.livefast.eattrash.raccoonforfriendica.core.utils.imageload.ImagePreloadManager
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.MarkerType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.blurHashParamsForPreload
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.hasPriorIdThen
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toNotificationStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.toStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.urlsForPreload
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.NotificationsPaginationManager
import com.livefast.eattrash.raccoonforfriendica.domain.content.pagination.NotificationsPaginationSpecification
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.InboxManager
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.MarkerRepository
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.NotificationRepository
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.PostRepository
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.UserRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.ImageAutoloadObserver
import com.livefast.eattrash.raccoonforfriendica.domain.identity.repository.SettingsRepository
import com.livefast.eattrash.raccoonforfriendica.domain.pullnotifications.PullNotificationManager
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
class InboxViewModel(
    private val paginationManager: NotificationsPaginationManager,
    private val userRepository: UserRepository,
    private val identityRepository: IdentityRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository,
    private val postRepository: PostRepository,
    private val inboxManager: InboxManager,
    private val hapticFeedback: HapticFeedback,
    private val imagePreloadManager: ImagePreloadManager,
    private val blurHashRepository: BlurHashRepository,
    private val markerRepository: MarkerRepository,
    private val pullNotificationManager: PullNotificationManager,
    private val imageAutoloadObserver: ImageAutoloadObserver,
) : ViewModel(),
    MviDelegate<InboxMvi.Intent, InboxMvi.State, InboxMvi.Effect>
    by DefaultMviDelegate(initialState = InboxMvi.State()),
    InboxMvi {

    init {
        viewModelScope.launch {
            identityRepository.currentUser
                .onEach { currentUser ->
                    updateState {
                        it.copy(currentUserId = currentUser?.id)
                    }
                    viewModelScope.launch {
                        refresh(initial = true)
                    }
                }.launchIn(this)

            settingsRepository.current
                .onEach { settings ->
                    updateState {
                        it.copy(
                            blurNsfw = settings?.blurNsfw ?: true,
                            maxBodyLines = settings?.maxPostBodyLines ?: Int.MAX_VALUE,
                            hideNavigationBarWhileScrolling =
                            settings?.hideNavigationBarWhileScrolling ?: true,
                        )
                    }
                }.launchIn(this)

            imageAutoloadObserver.enabled
                .onEach { autoloadImages ->
                    updateState {
                        it.copy(
                            autoloadImages = autoloadImages,
                        )
                    }
                }.launchIn(this)
        }
    }

    override fun reduce(intent: InboxMvi.Intent) {
        when (intent) {
            InboxMvi.Intent.LoadNextPage -> handleLoadNextPage()
            InboxMvi.Intent.Refresh -> handleRefresh()
            is InboxMvi.Intent.ChangeSelectedNotificationTypes -> handleChangeSelectedNotificationTypes(intent.types)
            is InboxMvi.Intent.Follow -> handleFollow(intent.userId)
            is InboxMvi.Intent.Unfollow -> handleUnfollow(intent.userId)
            is InboxMvi.Intent.MarkAsRead -> handleMarkAsRead(intent.notification)
            InboxMvi.Intent.DismissAll -> handleDismissAll()
            is InboxMvi.Intent.Dismiss -> handleDismiss(intent.notification)
            is InboxMvi.Intent.RevokeQuote -> handleRevokeQuote(intent.post)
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

    private fun handleChangeSelectedNotificationTypes(types: List<NotificationType>) {
        viewModelScope.launch {
            updateState {
                it.copy(selectedNotificationTypes = types, initial = true)
            }
            emitEffect(InboxMvi.Effect.BackToTop)
            refresh(initial = true, forceRefresh = true)
        }
    }

    private suspend fun refresh(initial: Boolean = false, forceRefresh: Boolean = false) {
        updateState {
            it.copy(initial = initial, refreshing = !initial)
        }

        if (!initial) {
            updateLastPositionMarker()
        }

        paginationManager.reset(
            NotificationsPaginationSpecification.Default(
                types = uiState.value.selectedNotificationTypes,
                includeNsfw = settingsRepository.current.value?.includeNsfw == true,
                refresh = forceRefresh || !initial,
            ),
        )
        loadNextPage()

        if (!initial) {
            inboxManager.refreshUnreadCount()
        }
    }

    private suspend fun loadNextPage() {
        if (uiState.value.loading) return

        val lastReadId = markerRepository.get(MarkerType.Notifications)?.lastReadId
        updateState { it.copy(loading = true) }
        safeCallSuspend {
            val notifications =
                paginationManager
                    .loadNextPage()
                    .takeIf { uiState.value.currentUserId != null }
                    .orEmpty()
                    .map { it.copy(read = it.hasPriorIdThen(lastReadId)) }
            notifications.preloadImages()
            val wasRefreshing = uiState.value.refreshing
            updateState {
                it.copy(
                    notifications = notifications,
                    canFetchMore = paginationManager.canFetchMore,
                    initial = false,
                    loading = false,
                    refreshing = false,
                )
            }
            if (wasRefreshing) {
                emitEffect(InboxMvi.Effect.BackToTop)
            }
        } ?: run {
            updateState { it.copy(loading = false, refreshing = false) }
        }
    }

    private suspend fun List<NotificationModel>.preloadImages() {
        flatMap { notification ->
            notification.urlsForPreload
        }.forEach { url ->
            imagePreloadManager.preload(url)
        }
        flatMap { post ->
            post.blurHashParamsForPreload
        }.forEach {
            blurHashRepository.preload(it)
        }
    }

    private fun handleFollow(userId: String) {
        hapticFeedback.vibrate()
        viewModelScope.launch {
            updateState { state ->
                state.copy(
                    notifications =
                    state.notifications.updateMatching(matcher = { it.user?.id == userId }) {
                        it.copy(user = it.user?.copy(relationshipStatusPending = true))
                    },
                )
            }
            val currentUser =
                uiState.value.notifications
                    .firstOrNull { it.user?.id == userId }
                    ?.user
            val newRelationship = userRepository.follow(userId)
            val newStatus = newRelationship?.toStatus() ?: currentUser?.relationshipStatus
            val newNotificationStatus =
                newRelationship?.toNotificationStatus() ?: currentUser?.notificationStatus
            updateState { state ->
                state.copy(
                    notifications =
                    state.notifications.updateMatching(matcher = { it.user?.id == userId }) {
                        it.copy(
                            user = it.user?.copy(
                                relationshipStatus = newStatus,
                                notificationStatus = newNotificationStatus,
                                relationshipStatusPending = false,
                            ),
                        )
                    },
                )
            }
        }
    }

    private fun handleUnfollow(userId: String) {
        hapticFeedback.vibrate()
        viewModelScope.launch {
            updateState { state ->
                state.copy(
                    notifications =
                    state.notifications.updateMatching(matcher = { it.user?.id == userId }) {
                        it.copy(user = it.user?.copy(relationshipStatusPending = true))
                    },
                )
            }
            val currentUser =
                uiState.value.notifications
                    .firstOrNull { it.user?.id == userId }
                    ?.user
            val newRelationship = userRepository.unfollow(userId)
            val newStatus = newRelationship?.toStatus() ?: currentUser?.relationshipStatus
            val newNotificationStatus =
                newRelationship?.toNotificationStatus() ?: currentUser?.notificationStatus
            updateState { state ->
                state.copy(
                    notifications =
                    state.notifications.updateMatching(matcher = { it.user?.id == userId }) {
                        it.copy(
                            user = it.user?.copy(
                                relationshipStatus = newStatus,
                                notificationStatus = newNotificationStatus,
                                relationshipStatusPending = false,
                            ),
                        )
                    },
                )
            }
        }
    }

    private suspend fun updateLastPositionMarker() {
        val notifications = uiState.value.notifications
        val mostRecentId = notifications.firstOrNull()?.id ?: return
        markerRepository.update(
            type = MarkerType.Notifications,
            id = mostRecentId,
        )
        inboxManager.refreshUnreadCount()
        pullNotificationManager.cancelAll()
        notifications.forEach { notification ->
            updateState { state ->
                state.copy(
                    notifications = state.notifications.updateMatching(matcher = { it.id == notification.id }) {
                        notification.copy(read = true)
                    },
                )
            }
        }
    }

    private fun handleMarkAsRead(notification: NotificationModel) {
        if (notification.read) {
            return
        }
        viewModelScope.launch {
            updateState { state ->
                state.copy(
                    notifications = state.notifications.updateMatching(matcher = { it.id == notification.id }) {
                        notification.copy(read = true)
                    },
                )
            }
            inboxManager.decrementUnreadCount()
        }
    }

    private fun handleDismiss(notification: NotificationModel) {
        if (notification.read) {
            return
        }
        viewModelScope.launch {
            val success = notificationRepository.dismiss(notification.id)
            if (success) {
                updateState { state ->
                    state.copy(
                        notifications = state.notifications.updateMatching(matcher = { it.id == notification.id }) {
                            notification.copy(read = true)
                        },
                    )
                }
                inboxManager.decrementUnreadCount()
            }
        }
    }

    private fun handleDismissAll() {
        viewModelScope.launch {
            updateState { it.copy(markAllAsReadLoading = true) }
            notificationRepository.dismissAll()
            updateState { it.copy(markAllAsReadLoading = false) }
            refresh()
        }
    }

    private fun handleRevokeQuote(post: PostModel) {
        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val success = postRepository.revokeQuote(
                quotedId = post.quoted?.id.orEmpty(),
                quotingId = post.id,
            )
            updateState { it.copy(loading = false) }
            if (success) {
                emitEffect(InboxMvi.Effect.Success)
            } else {
                emitEffect(InboxMvi.Effect.Failure())
            }
        }
    }
}
