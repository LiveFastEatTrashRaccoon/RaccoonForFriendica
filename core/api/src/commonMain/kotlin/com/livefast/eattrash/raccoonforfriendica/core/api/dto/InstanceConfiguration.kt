package com.livefast.eattrash.raccoonforfriendica.core.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InstanceConfiguration(
    @SerialName("accounts") val accounts: InstanceConfigurationAccounts? = null,
    @SerialName("collections") val collections: InstanceConfigurationCollections? = null,
    @SerialName("statuses") val statuses: InstanceConfigurationStatuses? = null,
    @SerialName("vapid") val vapid: VapidKey? = null,
)

@Serializable
data class InstanceConfigurationCollections(
    @SerialName("max_items") val maxItems: Int? = null,
    @SerialName("max_name_length") val maxNameLength: Int? = null,
    @SerialName("max_description_length") val maxDescriptionLength: Int? = null,
)
