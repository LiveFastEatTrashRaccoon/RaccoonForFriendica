package com.livefast.eattrash.raccoonforfriendica.domain.content.repository

import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Account
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.serialName
import com.livefast.eattrash.raccoonforfriendica.core.api.form.FollowUserForm
import com.livefast.eattrash.raccoonforfriendica.core.api.form.MuteUserForm
import com.livefast.eattrash.raccoonforfriendica.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.CircleModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuotePolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.SearchResultType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.PagedList
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toDto
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.parameters
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultUserRepository(
    private val provider: ServiceProvider,
    @Named("other") private val otherProvider: ServiceProvider,
) : UserRepository {
    private val otherMutex = Mutex()
    private var cachedUser: UserModel? = null

    override suspend fun getById(id: String): UserModel? = safeCallSuspend {
        provider.user.getById(id).toModel()
    }

    override suspend fun search(query: String, offset: Int, following: Boolean): List<UserModel>? = safeCallSuspend {
        provider.user
            .search(
                query = query,
                offset = offset,
                resolve = true,
                following = following,
            ).map { it.toModel() }
    }

    override suspend fun getByHandle(handle: String): UserModel? = safeCallSuspend {
        provider.user
            .search(
                query = handle,
                resolve = true,
            ).first()
            .toModel()
    }

    override suspend fun getCurrent(refresh: Boolean): UserModel? {
        if (refresh) {
            cachedUser = null
        }
        val fromCache = cachedUser
        if (fromCache != null) {
            return fromCache
        }
        return safeCallSuspend {
            provider.user.verifyCredentials().toModel()
        }.also {
            cachedUser = it
        }
    }

    override suspend fun getRelationships(ids: List<String>): List<RelationshipModel>? = safeCallSuspend {
        provider.user
            .getRelationships(ids)
            .map { it.toModel() }
    }

    override suspend fun getSuggestions(): List<UserModel>? = safeCallSuspend {
        provider.user
            .getSuggestions(
                limit = DEFAULT_PAGE_SIZE,
            ).map { it.user.toModel() }
    }

    override suspend fun getFollowers(id: String, pageCursor: String?, otherInstance: String?): PagedList<UserModel>? =
        safeCallSuspend {
            withProvider(otherInstance) { provider ->
                val (elements, cursor) = provider.user
                    .getFollowers(
                        id = id,
                        maxId = pageCursor,
                        limit = DEFAULT_PAGE_SIZE,
                    )
                PagedList(list = elements.map { it.toModel() }, cursor = cursor)
            }
        }

    override suspend fun getFollowing(id: String, pageCursor: String?, otherInstance: String?): PagedList<UserModel>? =
        safeCallSuspend {
            withProvider(otherInstance) { provider ->
                val (elements, cursor) = provider.user
                    .getFollowing(
                        id = id,
                        maxId = pageCursor,
                        limit = DEFAULT_PAGE_SIZE,
                    )
                PagedList(list = elements.map { it.toModel() }, cursor = cursor)
            }
        }

    override suspend fun getListsContaining(id: String): List<CircleModel>? = safeCallSuspend {
        provider.user.getListsContaining(id).map { it.toModel() }
    }

    override suspend fun searchMyFollowing(query: String, pageCursor: String?): List<UserModel>? {
        if (query.isBlank()) {
            return emptyList()
        }
        return safeCallSuspend {
            provider.search
                .search(
                    query = query,
                    offset = pageCursor?.toIntOrNull(),
                    type = SearchResultType.Users.toDto(),
                    following = true,
                    limit = DEFAULT_PAGE_SIZE,
                ).accounts
                .map { it.toModel() }
        }
    }

    override suspend fun follow(id: String, reblogs: Boolean, notifications: Boolean): RelationshipModel? =
        safeCallSuspend {
            val data =
                FollowUserForm(
                    reblogs = reblogs,
                    notify = notifications,
                )
            provider.user
                .follow(
                    id = id,
                    data = data,
                ).toModel()
        }

    override suspend fun unfollow(id: String): RelationshipModel? = safeCallSuspend {
        provider.user.unfollow(id).toModel()
    }

    override suspend fun getFollowRequests(pageCursor: String?): PagedList<UserModel>? = safeCallSuspend {
        val (elements, cursor) =
            provider.followRequest.getAll(
                maxId = pageCursor,
                limit = DEFAULT_PAGE_SIZE,
            )
        PagedList(list = elements.map { it.toModel() }, cursor = cursor)
    }

    override suspend fun acceptFollowRequest(id: String) = safeCallSuspend {
        provider.followRequest.accept(id)
        true
    } ?: false

    override suspend fun rejectFollowRequest(id: String) = safeCallSuspend {
        provider.followRequest.reject(id)
        true
    } ?: false

    override suspend fun mute(id: String, durationSeconds: Long, notifications: Boolean): RelationshipModel? =
        safeCallSuspend {
            val data =
                MuteUserForm(
                    duration = durationSeconds,
                    notifications = notifications,
                )
            provider.user
                .mute(
                    id = id,
                    data = data,
                ).toModel()
        }

    override suspend fun unmute(id: String): RelationshipModel? = safeCallSuspend {
        provider.user.unmute(id).toModel()
    }

    override suspend fun block(id: String): RelationshipModel? = safeCallSuspend {
        provider.user.block(id).toModel()
    }

    override suspend fun unblock(id: String): RelationshipModel? = safeCallSuspend {
        provider.user.unblock(id).toModel()
    }

    override suspend fun getMuted(pageCursor: String?): PagedList<UserModel>? = safeCallSuspend {
        val (elements, cursor) =
            provider.user
                .getMuted(
                    maxId = pageCursor,
                    limit = DEFAULT_PAGE_SIZE,
                )
        PagedList(list = elements.map { it.toModel() }, cursor = cursor)
    }

    override suspend fun getBlocked(pageCursor: String?): PagedList<UserModel>? = safeCallSuspend {
        val (elements, cursor) =
            provider.user
                .getBlocked(
                    maxId = pageCursor,
                    limit = DEFAULT_PAGE_SIZE,
                )
        PagedList(list = elements.map { it.toModel() }, cursor = cursor)
    }

    override suspend fun updateProfile(
        note: String?,
        displayName: String?,
        avatar: ByteArray?,
        header: ByteArray?,
        locked: Boolean?,
        bot: Boolean?,
        discoverable: Boolean?,
        hideCollections: Boolean?,
        indexable: Boolean?,
        quotePolicy: QuotePolicy?,
        fields: Map<String, String>?,
    ) = safeCallSuspend {
        var result: Account

        // textual data
        val formData =
            FormDataContent(
                parameters {
                    if (note != null) {
                        append("note", note)
                    }
                    if (displayName != null) {
                        append("display_name", displayName)
                    }
                    if (locked != null) {
                        append("locked", if (locked) "1" else "0")
                    }
                    if (bot != null) {
                        append("bot", if (bot) "1" else "0")
                    }
                    if (discoverable != null) {
                        append("discoverable", if (discoverable) "1" else "0")
                    }
                    if (hideCollections != null) {
                        append("hide_collections", if (hideCollections) "1" else "0")
                    }
                    if (indexable != null) {
                        append("indexable", if (indexable) "1" else "0")
                    }
                    if (quotePolicy != null) {
                        append("source[quote_policy]", quotePolicy.toDto().serialName)
                    }
                    if (fields != null) {
                        val serializedFields =
                            buildList {
                                fields.entries.forEachIndexed { idx, entry ->
                                    val nameKey = "fields_attributes[$idx][name]"
                                    val nameValue = entry.key
                                    this += (nameKey to nameValue)
                                    val valueKey = "fields_attributes[$idx][value]"
                                    val valueValue = entry.value
                                    this += (valueKey to valueValue)
                                }
                            }
                        for (field in serializedFields) {
                            append(field.first, field.second)
                        }
                    }
                },
            )
        result = provider.user.updateProfile(formData)

        // images
        if (avatar != null) {
            val multipartFormData =
                MultiPartFormDataContent(
                    formData {
                        append(
                            key = "avatar",
                            value = avatar,
                            headers =
                            Headers.build {
                                append(HttpHeaders.ContentType, "image/*")
                                append(HttpHeaders.ContentDisposition, "filename=avatar.jpeg")
                            },
                        )
                    },
                )
            result = provider.user.updateProfileImage(multipartFormData)
        }

        if (header != null) {
            val multipartFormData =
                MultiPartFormDataContent(
                    formData {
                        append(
                            key = "header",
                            value = header,
                            headers =
                            Headers.build {
                                append(HttpHeaders.ContentType, "image/*")
                                append(HttpHeaders.ContentDisposition, "filename=header.jpeg")
                            },
                        )
                    },
                )
            result = provider.user.updateProfileImage(multipartFormData)
        }

        result.toModel().also {
            // refresh cached value, just in case
            cachedUser = it
        }
    }

    override suspend fun updatePersonalNote(id: String, value: String): RelationshipModel? = safeCallSuspend {
        val data =
            FormDataContent(
                parameters {
                    append("comment", value)
                },
            )
        provider.user.updatePersonalNote(id = id, data = data).toModel()
    }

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
