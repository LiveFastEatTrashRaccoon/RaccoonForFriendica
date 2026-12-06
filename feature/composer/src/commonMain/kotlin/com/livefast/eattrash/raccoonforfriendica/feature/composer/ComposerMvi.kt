package com.livefast.eattrash.raccoonforfriendica.feature.composer

import androidx.compose.ui.text.input.TextFieldValue
import com.livefast.eattrash.raccoonforfriendica.core.architecture.Mvi
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.CircleModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EmojiModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PollModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PollOptionModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuotePolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.TagModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.Visibility
import com.livefast.eattrash.raccoonforfriendica.domain.identity.data.MarkupMode
import com.livefast.eattrash.raccoonforfriendica.feature.composer.data.LinkInfo

sealed interface ComposerFieldType {
    data object Spoiler : ComposerFieldType

    data object Title : ComposerFieldType

    data object Body : ComposerFieldType
}

sealed interface PublicationType {
    data object Default : PublicationType

    data class Scheduled(val date: String) : PublicationType

    data object Draft : PublicationType
}

data class EditablePollOption(val id: Long, val title: String = "")

data class EditablePoll(
    val id: String = "",
    val expiresAt: String? = null,
    val multiple: Boolean = false,
    val options: List<EditablePollOption> = emptyList(),
) {
    fun toModel(): PollModel = PollModel(
        id = id,
        expiresAt = expiresAt,
        multiple = multiple,
        options = options.map { PollOptionModel(title = it.title) },
    )
}

interface ComposerMvi : Mvi<ComposerMvi.Intent, ComposerMvi.State, ComposerMvi.Effect> {
    sealed interface Intent {
        data class LoadEditedPost(val id: String) : Intent

        data class LoadScheduled(val id: String) : Intent

        data class LoadDraft(val id: String) : Intent

        data class AddShareUrl(val url: String) : Intent

        data class SetFieldValue(val value: TextFieldValue, val fieldType: ComposerFieldType) : Intent

        data class SetVisibility(val visibility: Visibility) : Intent

        data class SetSensitive(val sensitive: Boolean) : Intent

        data object AddInitialAttachment : Intent

        data class AddAttachment(val byteArray: ByteArray) : Intent {
            override fun equals(other: Any?): Boolean {
                if (this === other) return true
                if (other == null || this::class != other::class) return false

                other as AddAttachment

                return byteArray.contentEquals(other.byteArray)
            }

            override fun hashCode(): Int = byteArray.contentHashCode()
        }

        data class AddInlineImageStep1(val byteArray: ByteArray) : Intent {
            override fun equals(other: Any?): Boolean {
                if (this === other) return true
                if (other == null || this::class != other::class) return false

                other as AddAttachment

                return byteArray.contentEquals(other.byteArray)
            }

            override fun hashCode(): Int = byteArray.contentHashCode()
        }

        data class AddAttachmentsFromGallery(val attachments: List<AttachmentModel>) : Intent

        data class EditAttachmentDescription(val attachment: AttachmentModel, val description: String) : Intent

        data class AddInlineImageStep2(val attachment: AttachmentModel, val description: String) : Intent

        data class RemoveAttachment(val attachment: AttachmentModel) : Intent

        data class AddLink(val link: LinkInfo) : Intent

        data class AddMention(val handle: String) : Intent

        data class CompleteMention(val handle: String) : Intent

        data class CompleteHashtag(val name: String) : Intent

        data class AddInitialMentions(val initialHandle: String?) : Intent

        data class AddGroupReference(val handle: String) : Intent

        data class AddBoldFormat(val fieldType: ComposerFieldType) : Intent

        data class AddItalicFormat(val fieldType: ComposerFieldType) : Intent

        data class AddUnderlineFormat(val fieldType: ComposerFieldType) : Intent

        data class AddStrikethroughFormat(val fieldType: ComposerFieldType) : Intent

        data class AddCodeFormat(val fieldType: ComposerFieldType) : Intent

        data object ToggleHasSpoiler : Intent

        data object ToggleHasTitle : Intent

        data class Submit(val enableAltTextCheck: Boolean = true, val enableParentVisibilityCheck: Boolean = true) :
            Intent

        data class ChangePublicationType(val type: PublicationType) : Intent

        data object AddPoll : Intent

        data object RemovePoll : Intent

        data object AddPollOption : Intent

        data class EditPollOption(val id: Long, val title: String) : Intent

        data class RemovePollOption(val id: Long) : Intent

        data class SetPollMultiple(val multiple: Boolean) : Intent

        data class SetPollExpirationDate(val date: String) : Intent

        data class InsertCustomEmoji(val fieldType: ComposerFieldType, val emoji: EmojiModel) : Intent

        data object CreatePreview : Intent

        data object InsertList : Intent

        data class ChangeMarkupMode(val mode: MarkupMode) : Intent

        data class ChangeQuotePolicy(val policy: QuotePolicy) : Intent
    }

    data class State(
        val author: UserModel? = null,
        val lang: String? = null,
        val titleValue: TextFieldValue = TextFieldValue(),
        val bodyValue: TextFieldValue = TextFieldValue(),
        val spoilerValue: TextFieldValue = TextFieldValue(),
        val visibility: Visibility = Visibility.Public,
        val availableVisibilities: List<Visibility> = emptyList(),
        val sensitive: Boolean = false,
        val attachments: List<AttachmentModel> = emptyList(),
        val poll: EditablePoll? = null,
        val loading: Boolean = false,
        val availableCircles: List<CircleModel> = emptyList(),
        val hasSpoiler: Boolean = false,
        val hasTitle: Boolean = false,
        val titleFeatureSupported: Boolean = false,
        val galleryFeatureSupported: Boolean = false,
        val pollFeatureSupported: Boolean = false,
        val quotePoliciesSupported: Boolean = false,
        val characterLimit: Int? = null,
        val attachmentLimit: Int? = null,
        val pollOptionLimit: Int? = null,
        val publicationType: PublicationType = PublicationType.Default,
        val availableEmojis: List<EmojiModel> = emptyList(),
        val hasUnsavedChanges: Boolean = false,
        val autoloadImages: Boolean = true,
        val inReplyTo: PostModel? = null,
        val quoted: PostModel? = null,
        val markupMode: MarkupMode = MarkupMode.PlainText,
        val availableMarkupModes: List<MarkupMode> = emptyList(),
        val shouldShowMentionSuggestions: Boolean = false,
        val mentionSuggestionsLoading: Boolean = false,
        val mentionSuggestions: List<UserModel> = emptyList(),
        val shouldShowHashtagSuggestions: Boolean = false,
        val hashtagSuggestionsLoading: Boolean = false,
        val hashtagSuggestions: List<TagModel> = emptyList(),
        val inlineImagesSupported: Boolean = false,
        val quotePolicy: QuotePolicy = QuotePolicy.Public,
    )

    sealed interface Effect {
        sealed interface ValidationError : Effect {
            data object TextOrImagesOrPollMandatory : ValidationError

            data object InvalidVisibility : ValidationError

            data object CharacterLimitExceeded : ValidationError

            data object ScheduleDateInThePast : ValidationError

            data object InvalidPoll : ValidationError

            data object AltTextMissing : ValidationError

            data object VisibilityGreaterThanParent : ValidationError
        }

        data object Success : Effect

        data class Failure(val message: String? = null) : Effect

        data class OpenPreview(val post: PostModel) : Effect

        data class TriggerAttachmentEdit(val attachment: AttachmentModel) : Effect

        data class TriggerInlineImageEdit(val attachment: AttachmentModel) : Effect
    }
}

internal val ComposerMvi.State.supportsRichEditing: Boolean
    get() = markupMode.supportsRichEditing
