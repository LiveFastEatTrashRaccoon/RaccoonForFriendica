package com.livefast.eattrash.raccoonforfriendica.core.api.service

import com.livefast.eattrash.raccoonforfriendica.core.api.dto.PushSubscription
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess

@AssistedInject
class DefaultPushService(@Assisted private val baseUrl: String, @Assisted private val client: HttpClient) :
    PushService {

    override suspend fun get(): PushSubscription = client.get("$baseUrl/v1/push/subscription").body()

    override suspend fun create(data: FormDataContent): PushSubscription =
        client.post("$baseUrl/v1/push/subscription") {
            setBody(data)
        }.body()

    override suspend fun update(data: FormDataContent): PushSubscription = client.put("$baseUrl/v1/push/subscription") {
        setBody(data)
    }.body()

    override suspend fun delete() = client.delete("$baseUrl/v1/push/subscription").status.isSuccess()
}

@ContributesBinding(AppScope::class)
@AssistedFactory
fun interface DefaultPushServiceFactory : PushServiceFactory {
    override fun create(@Assisted baseUrl: String, @Assisted client: HttpClient): DefaultPushService
}
