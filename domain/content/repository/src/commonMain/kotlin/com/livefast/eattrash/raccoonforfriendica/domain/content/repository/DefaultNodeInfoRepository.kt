package com.livefast.eattrash.raccoonforfriendica.domain.content.repository

import com.livefast.eattrash.raccoonforfriendica.core.api.dto.NodeInfo
import com.livefast.eattrash.raccoonforfriendica.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforfriendica.core.utils.network.provideHttpClientEngine
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NodeInfoModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RuleModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils.toModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultNodeInfoRepository(
    private val provider: ServiceProvider,
    private val client: HttpClient = HttpClient(provideHttpClientEngine()),
    private val json: Json,
) : NodeInfoRepository {
    override suspend fun getInfo(): NodeInfoModel? {
        val instanceInfo = safeCallSuspend {
            provider.instance.getInfo()
        }

        val softwareName = safeCallSuspend {
            extractSoftwareName()
        }

        return instanceInfo?.toModel()?.copy(
            software = softwareName,
        )
    }

    override suspend fun getRules(): List<RuleModel>? = safeCallSuspend {
        provider.instance.getRules().map { it.toModel() }
    }

    private suspend fun extractSoftwareName(): String {
        val linksJson =
            client.get("https://${provider.currentNode}/.well-known/nodeinfo").bodyAsText()
        val url =
            json.decodeFromString<NodeInfo>(linksJson)
                .links
                .lastOrNull()
                ?.href
                .orEmpty()
        val dataJson = client.get(url).bodyAsText()
        val data = json.decodeFromString<Map<String, Any?>>(dataJson)
        val softwareInfo = data["software"] as? Map<*, *>
        return softwareInfo?.get("name").toString().trim('"')
    }
}
