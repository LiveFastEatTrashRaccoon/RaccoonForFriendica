package com.livefast.eattrash.raccoonforfriendica.domain.content.repository

import com.livefast.eattrash.raccoonforfriendica.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AnnouncementModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAnnouncementRepository(private val provider: ServiceProvider) : AnnouncementRepository {
    private val mutex = Mutex()
    private val cachedValues: MutableList<AnnouncementModel> = mutableListOf()

    override suspend fun getAll(refresh: Boolean): List<AnnouncementModel>? {
        if (refresh) {
            mutex.withLock {
                cachedValues.clear()
            }
        }
        if (cachedValues.isNotEmpty()) {
            // map to a new immutable list otherwise Compose freaks out
            return cachedValues.toList()
        }

        return try {
            val response = provider.announcement.getAll()
            response
                .map { it.toModel() }
                .also {
                    mutex.withLock {
                        cachedValues.addAll(it)
                    }
                }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        }
    }

    override suspend fun markAsRead(id: String): Boolean = provider.announcement.dismiss(id)

    override suspend fun addReaction(id: String, reaction: String): Boolean =
        provider.announcement.addReaction(id = id, name = reaction)

    override suspend fun removeReaction(id: String, reaction: String): Boolean =
        provider.announcement.removeReaction(id = id, name = reaction)
}
