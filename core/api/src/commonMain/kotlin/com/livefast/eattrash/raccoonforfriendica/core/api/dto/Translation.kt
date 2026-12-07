package com.livefast.eattrash.raccoonforfriendica.core.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Translation(
    @SerialName("content") val content: String,
    @SerialName("spoiler_text") val spoiler: String? = null,
    @SerialName("media_attachments") val attachments: List<TranslationAttachment> = emptyList(),
    @SerialName("poll") val poll: TranslationPoll? = null,
    @SerialName("provider") val provider: String? = null,
    @SerialName("detected_source_language") val detectedSourceLanguage: String? = null,
)

@Serializable
data class TranslationAttachment(
    @SerialName("id") val id: String,
    @SerialName("description") val description: String = "",
)

@Serializable
data class TranslationPoll(
    @SerialName("id") val id: String,
    @SerialName("options") val options: List<TranslationPollOption> = emptyList(),
)

@Serializable
data class TranslationPollOption(@SerialName("title") val title: String)
