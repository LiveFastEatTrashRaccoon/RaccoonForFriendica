package com.livefast.eattrash.raccoonforfriendica.core.api.service

import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Page
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Status
import io.ktor.client.HttpClient

data class HomeTimelineFilter(
    val excludeDirect: Boolean? = null,
    val excludeReblogs: Boolean? = null,
    val excludeQuotes: Boolean? = null,
    val excludeReplies: Boolean? = null,
)

interface TimelineService {
    suspend fun getPublic(
        maxId: String? = null,
        minId: String? = null,
        limit: Int = 20,
        local: Boolean = false,
    ): List<Status>

    suspend fun getHome(
        maxId: String? = null,
        minId: String? = null,
        limit: Int = 20,
        filter: HomeTimelineFilter? = null,
    ): List<Status>

    suspend fun getHashtag(
        hashtag: String,
        maxId: String? = null,
        minId: String? = null,
        limit: Int = 20,
    ): Page<Status>

    suspend fun getList(id: String, maxId: String? = null, minId: String? = null, limit: Int = 20): List<Status>
}

fun interface TimelineServiceFactory {
    fun create(baseUrl: String, client: HttpClient): TimelineService
}
