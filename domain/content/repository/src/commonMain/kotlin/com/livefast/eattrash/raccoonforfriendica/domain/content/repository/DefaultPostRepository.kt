package com.livefast.eattrash.raccoonforfriendica.domain.content.repository

import com.livefast.eattrash.raccoonforfriendica.core.api.dto.ContentVisibility
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.StatusAddons
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.serialName
import com.livefast.eattrash.raccoonforfriendica.core.api.form.CreatePollForm
import com.livefast.eattrash.raccoonforfriendica.core.api.form.CreateStatusForm
import com.livefast.eattrash.raccoonforfriendica.core.api.form.SubmitPollVoteForm
import com.livefast.eattrash.raccoonforfriendica.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.getDurationFromNowToDate
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCall
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PollModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuotePolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.TimelineContextModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.Visibility
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.original
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.PagedList
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toDto
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toModelWithReply
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn
import io.ktor.client.request.forms.FormDataContent
import io.ktor.http.parameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultPostRepository(
    private val provider: ServiceProvider,
    @Named("other") private val otherProvider: ServiceProvider,
) : PostRepository {
    private val mutex = Mutex()
    private val otherMutex = Mutex()
    private val cachedValues: MutableList<PostModel> = mutableListOf()

    override fun getCachedByUser(): List<PostModel> = cachedValues

    override suspend fun getByUser(
        userId: String,
        pageCursor: String?,
        excludeReplies: Boolean,
        excludeReblogs: Boolean,
        pinned: Boolean,
        onlyMedia: Boolean,
        enableCache: Boolean,
        refresh: Boolean,
        otherInstance: String?,
    ): List<PostModel>? = withProvider(otherInstance) { provider ->
        if (refresh && otherInstance.isNullOrEmpty()) {
            mutex.withLock {
                cachedValues.clear()
            }
        }
        val isCacheEnabled = pageCursor == null && enableCache && otherInstance.isNullOrEmpty()
        if (isCacheEnabled && cachedValues.isNotEmpty() && enableCache) {
            cachedValues
        } else {
            safeCallSuspend {
                provider.user
                    .getStatuses(
                        id = userId,
                        excludeReblogs = excludeReblogs,
                        maxId = pageCursor,
                        excludeReplies = excludeReplies,
                        pinned = pinned,
                        onlyMedia = onlyMedia,
                        limit = DEFAULT_PAGE_SIZE,
                    ).map { it.toModelWithReply() }
                    .also {
                        if (isCacheEnabled) {
                            mutex.withLock {
                                cachedValues.addAll(it)
                            }
                        }
                    }
            }
        }
    }

    override suspend fun getById(id: String, otherInstance: String?): PostModel? = safeCall {
        withProvider(otherInstance) { provider ->
            provider.status.get(id = id).toModelWithReply()
        }
    }

    override suspend fun getSource(id: String, otherInstance: String?): PostModel? = safeCall {
        withProvider(otherInstance) { provider ->
            provider.status.getSource(id = id).toModel()
        }
    }

    override suspend fun getContext(id: String, otherInstance: String?): TimelineContextModel? = safeCall {
        withProvider(otherInstance) { provider ->
            provider.status.getContext(id = id).toModel()
        }
    }

    override suspend fun reblog(id: String): PostModel? = safeCall {
        val data =
            FormDataContent(
                parameters {
                    append("visibility", ContentVisibility.PUBLIC)
                },
            )
        provider.status
            .reblog(
                id = id,
                data = data,
            ).toModelWithReply().original
    }

    override suspend fun unreblog(id: String): PostModel? = safeCall {
        provider.status.unreblog(id).toModelWithReply().original.let { post ->
            post.copy(reblogCount = (post.reblogCount - 1).coerceAtLeast(0))
        }
    }

    override suspend fun pin(id: String): PostModel? = safeCall {
        provider.status.pin(id).toModel()
    }

    override suspend fun unpin(id: String): PostModel? = safeCall {
        provider.status.unpin(id).toModel()
    }

    override suspend fun favorite(id: String): PostModel? = safeCall {
        provider.status.favorite(id).toModel()
    }

    override suspend fun unfavorite(id: String): PostModel? = safeCall {
        provider.status.unfavorite(id).toModel()
    }

    override suspend fun bookmark(id: String): PostModel? = safeCall {
        provider.status.bookmark(id).toModel()
    }

    override suspend fun unbookmark(id: String): PostModel? = safeCall {
        provider.status.unbookmark(id).toModel()
    }

    override suspend fun getFavorites(pageCursor: String?): PagedList<PostModel>? = safeCall {
        val (elements, cursor) = provider.user
            .getFavorites(
                maxId = pageCursor,
                limit = DEFAULT_PAGE_SIZE,
            )
        return PagedList(elements.map { it.toModelWithReply() }, cursor)
    }

    override suspend fun getBookmarks(pageCursor: String?): PagedList<PostModel>? = safeCall {
        val (elements, cursor) = provider.user
            .getBookmarks(
                maxId = pageCursor,
                limit = DEFAULT_PAGE_SIZE,
            )
        return PagedList(elements.map { it.toModelWithReply() }, cursor)
    }

    override suspend fun getUsersWhoFavorited(
        id: String,
        pageCursor: String?,
        otherInstance: String?,
    ): PagedList<UserModel>? = safeCall {
        withProvider(otherInstance) { provider ->
            val (elements, cursor) = provider.status
                .getFavoritedBy(
                    id = id,
                    maxId = pageCursor,
                    limit = DEFAULT_PAGE_SIZE,
                )
            PagedList(list = elements.map { it.toModel() }, cursor = cursor)
        }
    }

    override suspend fun getUsersWhoReblogged(
        id: String,
        pageCursor: String?,
        otherInstance: String?,
    ): PagedList<UserModel>? = safeCall {
        withProvider(otherInstance) { provider ->
            val (elements, cursor) = provider.status
                .getRebloggedBy(
                    id = id,
                    maxId = pageCursor,
                    limit = DEFAULT_PAGE_SIZE,
                )
            PagedList(list = elements.map { it.toModel() }, cursor = cursor)
        }
    }

    override suspend fun create(
        localId: String,
        text: String,
        title: String?,
        spoilerText: String?,
        inReplyTo: String?,
        quoted: String?,
        quotePolicy: QuotePolicy?,
        sensitive: Boolean,
        mediaIds: List<String>?,
        visibility: Visibility,
        lang: String?,
        scheduled: String?,
        pollOptions: List<String>?,
        pollExpirationDate: String?,
        pollMultiple: Boolean?,
    ): PostModel? = safeCall {
        val pollData =
            if (pollOptions != null && pollMultiple != null && pollExpirationDate != null) {
                val pollDuration =
                    getDurationFromNowToDate(
                        pollExpirationDate,
                    ) ?: Duration.ZERO
                CreatePollForm(
                    options = pollOptions,
                    multiple = pollMultiple,
                    expiresIn = pollDuration.inWholeSeconds,
                )
            } else {
                null
            }
        val data =
            CreateStatusForm(
                status = text,
                addons = StatusAddons(title = title.orEmpty()),
                mediaIds = mediaIds,
                visibility = visibility.toDto(),
                sensitive = sensitive,
                inReplyTo = inReplyTo,
                quoted = quoted,
                quotePolicy = quotePolicy?.toDto()?.serialName,
                lang = lang,
                spoilerText = spoilerText,
                scheduledAt = scheduled,
                poll = pollData,
                localOnly =
                when (visibility) {
                    Visibility.LocalPublic -> true
                    Visibility.LocalUnlisted -> true
                    else -> null
                },
            )
        provider.status
            .create(
                key = localId,
                data = data,
            ).toModel()
    }

    override suspend fun update(
        id: String,
        text: String,
        title: String?,
        spoilerText: String?,
        inReplyTo: String?,
        quoted: String?,
        quotePolicy: QuotePolicy?,
        sensitive: Boolean,
        mediaIds: List<String>?,
        visibility: Visibility,
        lang: String?,
        pollOptions: List<String>?,
        pollExpirationDate: String?,
        pollMultiple: Boolean?,
    ): PostModel? = safeCall {
        val pollData =
            if (pollOptions != null && pollMultiple != null && pollExpirationDate != null) {
                val pollDuration =
                    getDurationFromNowToDate(
                        pollExpirationDate,
                    ) ?: Duration.ZERO
                CreatePollForm(
                    options = pollOptions,
                    multiple = pollMultiple,
                    expiresIn = pollDuration.inWholeSeconds,
                )
            } else {
                null
            }
        val data =
            CreateStatusForm(
                status = text,
                addons = StatusAddons(title = title.orEmpty()),
                mediaIds = mediaIds,
                visibility = visibility.toDto(),
                sensitive = sensitive,
                inReplyTo = inReplyTo,
                quoted = quoted,
                quotePolicy = quotePolicy?.toDto()?.serialName,
                lang = lang,
                spoilerText = spoilerText,
                poll = pollData,
                localOnly =
                when (visibility) {
                    Visibility.LocalPublic -> true
                    Visibility.LocalUnlisted -> true
                    else -> null
                },
            )
        provider.status
            .update(
                id = id,
                data = data,
            ).toModelWithReply()
    }

    override suspend fun delete(id: String): Boolean = provider.status.delete(id)

    override suspend fun submitPoll(pollId: String, choices: List<Int>): PollModel? = safeCall {
        val data =
            SubmitPollVoteForm(
                choices = choices,
            )
        provider.poll
            .vote(
                id = pollId,
                data = data,
            ).toModel()
    }

    override suspend fun dislike(id: String): Boolean {
        val data =
            FormDataContent(
                parameters {
                    append("id", id)
                },
            )
        return provider.status.dislike(data)
    }

    override suspend fun undislike(id: String): Boolean {
        val data =
            FormDataContent(
                parameters {
                    append("id", id)
                },
            )
        return provider.status.undislike(data)
    }

    override suspend fun getQuotes(id: String, pageCursor: String?, otherInstance: String?): PagedList<PostModel>? =
        safeCall {
            val (elements, cursor) = withProvider(otherInstance) { provider ->
                provider.status.getQuotes(
                    id = id,
                    maxId = pageCursor,
                )
            }
            PagedList(list = elements.map { it.toModel() }, cursor = cursor)
        }

    override suspend fun revokeQuote(quotedId: String, quotingId: String): Boolean =
        provider.status.revokeQuote(quotedId = quotedId, quotingId = quotingId)

    private suspend fun <T> withProvider(otherInstance: String?, block: suspend (ServiceProvider) -> T): T =
        if (otherInstance.isNullOrEmpty()) {
            block(provider)
        } else {
            otherMutex.withLock {
                otherProvider.changeNode(otherInstance)
                block(otherProvider)
            }
        }

    companion object {
        private const val DEFAULT_PAGE_SIZE = 20
    }
}
