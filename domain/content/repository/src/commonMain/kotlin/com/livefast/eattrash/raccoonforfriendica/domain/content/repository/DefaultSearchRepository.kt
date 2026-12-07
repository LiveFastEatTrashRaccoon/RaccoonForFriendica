package com.livefast.eattrash.raccoonforfriendica.domain.content.repository

import com.livefast.eattrash.raccoonforfriendica.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.ExploreItemModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.SearchResultType
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toDto
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toModelWithReply
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSearchRepository(private val provider: ServiceProvider) : SearchRepository {
    override suspend fun search(
        query: String,
        type: SearchResultType,
        pageCursor: String?,
        resolve: Boolean,
    ): List<ExploreItemModel>? {
        if (query.isBlank()) {
            return emptyList()
        }
        return safeCallSuspend {
            val response =
                provider.search
                    .search(
                        query = query,
                        offset = pageCursor?.toIntOrNull(),
                        limit = DEFAULT_PAGE_SIZE,
                        type = type.toDto(),
                        resolve = resolve,
                    )
            when (type) {
                SearchResultType.Posts ->
                    response.statuses.map {
                        ExploreItemModel.Post(it.toModelWithReply())
                    }

                SearchResultType.Hashtags ->
                    response.hashtags.map {
                        ExploreItemModel.HashTag(it.toModel())
                    }

                SearchResultType.Users ->
                    response.accounts.map {
                        ExploreItemModel.User(it.toModel())
                    }
            }
        }
    }

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
