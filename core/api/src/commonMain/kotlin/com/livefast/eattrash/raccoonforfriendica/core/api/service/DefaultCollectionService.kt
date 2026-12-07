package com.livefast.eattrash.raccoonforfriendica.core.api.service

import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Collection
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.CollectionItem
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.CollectionWithAccounts
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.WrappedCollection
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.WrappedCollectionItem
import com.livefast.eattrash.raccoonforfriendica.core.api.form.AddCollectionItemForm
import com.livefast.eattrash.raccoonforfriendica.core.api.form.CreateCollectionForm
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

@AssistedInject
class DefaultCollectionService(@Assisted private val baseUrl: String, @Assisted private val client: HttpClient) :
    CollectionService {

    override suspend fun create(data: CreateCollectionForm): Collection = client.post("$baseUrl/v1/collections") {
        contentType(ContentType.Application.Json)
        setBody(data)
    }.body<WrappedCollection>().collection

    override suspend fun get(id: String): Collection =
        client.get("$baseUrl/v1/collections/$id").body<CollectionWithAccounts>().collection

    override suspend fun delete(id: String): Boolean = client.delete("$baseUrl/v1/collections/$id").status.isSuccess()

    override suspend fun update(id: String, data: CreateCollectionForm): Collection =
        client.patch("$baseUrl/v1/collections/$id") {
            contentType(ContentType.Application.Json)
            setBody(data)
        }.body<WrappedCollection>().collection

    override suspend fun addItem(id: String, data: AddCollectionItemForm): CollectionItem =
        client.post("$baseUrl/v1/collections/$id/items") {
            contentType(ContentType.Application.Json)
            setBody(data)
        }.body<WrappedCollectionItem>().collectionItem

    override suspend fun deleteItem(id: String, itemId: String): Boolean =
        client.delete("$baseUrl/v1/collections/$id/items/$itemId").status.isSuccess()

    override suspend fun revokeInclusion(id: String, itemId: String): Boolean =
        client.post("$baseUrl/v1/collections/$id/items/$itemId/revoke").status.isSuccess()
}

@ContributesBinding(AppScope::class)
@AssistedFactory
fun interface DefaultCollectionServiceFactory : CollectionServiceFactory {
    override fun create(@Assisted baseUrl: String, @Assisted client: HttpClient): DefaultCollectionService
}
