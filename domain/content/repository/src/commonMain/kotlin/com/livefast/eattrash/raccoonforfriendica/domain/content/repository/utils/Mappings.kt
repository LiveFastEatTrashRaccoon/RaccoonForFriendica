package com.livefast.eattrash.raccoonforfriendica.domain.content.repository.utils

import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Account
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Announcement
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.ContentVisibility
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.CredentialAccount
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.CustomEmoji
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Event
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Field
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.FriendicaCircle
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.FriendicaContact
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.FriendicaPhoto
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.FriendicaPrivateMessage
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.HistoryItem
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Instance
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.InstanceRule
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Markers
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.MediaAttachment
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.MediaType.AUDIO
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.MediaType.GIFV
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.MediaType.IMAGE
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.MediaType.UNKNOWN
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.MediaType.VIDEO
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Notification
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Poll
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.PollOption
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.PreviewCard
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.PreviewCardType
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Quote
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.QuoteApproval
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.QuotePolicyForCurrentUser
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.QuoteState
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Relationship
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.ScheduledPollParams
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.ScheduledStatus
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Status
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.StatusContext
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.StatusMention
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.StatusReaction
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.StatusSource
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.Tag
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.TrendsLink
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.UserList
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.UserListReplyPolicy
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.WebPush
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.extractDatePart
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.parseDate
import com.livefast.eattrash.raccoonforfriendica.core.utils.datetime.toEpochMillis
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AnnouncementModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.AttachmentModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.CircleModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.CircleReplyPolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.CircleType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.DirectMessageModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EmojiModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EventModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.EventType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.FieldModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.HashtagHistoryItem
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.LinkModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.MarkerModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.MarkerType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.MediaType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NodeInfoModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationPolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.NotificationType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PollModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PollOptionModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PostModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PreviewCardModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PreviewType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.PushNotificationModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuotePermission
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuotePolicy
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.QuoteStatus
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.ReactionModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RelationshipModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.ReportCategory
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.RuleModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.SearchResultType
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.TagModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.TimelineContextModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserModel
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.Visibility
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.MediaType as MediaTypeDto
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.NotificationPolicy as NotificationPolicyDto
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.NotificationType as NotificationTypeDto
import com.livefast.eattrash.raccoonforfriendica.core.api.dto.QuotePolicy as QuotePolicyDto

internal fun Status.toModelWithReply() = toModel().copy(
    inReplyTo =
    inReplyToStatus?.toModel() ?: inReplyToId?.let { parentId ->
        PostModel(
            id = parentId,
            creator = inReplyToAccountId?.let { userId -> UserModel(id = userId) },
            content = "",
        )
    },
    reblog =
    reblog?.let {
        it.toModel().copy(
            inReplyTo =
            it.inReplyToStatus?.toModel() ?: it.inReplyToId?.let { parentId ->
                PostModel(
                    id = parentId,
                    creator = inReplyToAccountId?.let { userId -> UserModel(id = userId) },
                    content = "",
                )
            },
        )
    },
    quoted = quote?.toModel(),
)

internal fun Status.toModel() = PostModel(
    attachments = attachments.map { it.toModel() },
    // taking HTML content from Friendica-specific add-ons if available (with embedded images)
    content = addons?.content.takeIf { !it.isNullOrBlank() } ?: content,
    bookmarked = bookmarked,
    card = card?.toModel(),
    created = createdAt,
    creator = account?.toModel(),
    dislikesCount = addons?.dislikesCount ?: 0,
    disliked = addons?.disliked == true,
    emojis = emojis?.map { it.toModel() }.orEmpty(),
    favorite = favourited,
    favoriteCount = favoritesCount,
    id = id,
    lang = lang,
    localOnly = localOnly ?: false,
    mentions = mentions.map { it.toModel() },
    parentId = inReplyToId,
    pinned = pinned,
    poll = poll?.toModel(),
    quoteCount = quotesCount,
    reblogCount = reblogsCount,
    reblogged = reblogged,
    replyCount = repliesCount,
    sensitive = sensitive,
    sourcePlatform =
    addons?.platform?.let { platform ->
        // workaround to detect BlueSky posts from Bridgy Fed
        if (url?.contains("bsky.brid.gy") == true) {
            "Bluesky"
        } else {
            platform
        }
    },
    sourceProtocol = addons?.network,
    // needed because, for compatibility, Friendica titles are replicated as spoilers on Mastodon
    spoiler = spoiler.takeIf { it != addons?.title },
    tags = tags.map { it.toModel() },
    // taking content from Friendica-specific add-ons if available
    title = addons?.title.takeIf { !it.isNullOrBlank() },
    updated = editedAt,
    url = url,
    visibility =
    visibility.toVisibility().let { visibility ->
        when (visibility) {
            Visibility.Unlisted if localOnly == true -> Visibility.LocalUnlisted
            Visibility.Public if localOnly == true -> Visibility.LocalPublic
            else -> visibility
        }
    },
    quotePermission = quoteApproval?.toQuotePermission(),
)

internal fun Quote.toModel(): PostModel? = quotedStatus?.toModel()?.copy(quoteStatus = state?.toQuotedStatus())
    ?: quotedStatusId?.let { id ->
        PostModel(id = id, content = "", quoteStatus = state?.toQuotedStatus())
    }

internal fun QuotePolicy.toDto(): QuotePolicyDto = when (this) {
    QuotePolicy.Followers -> QuotePolicyDto.Followers
    QuotePolicy.Nobody -> QuotePolicyDto.Nobody
    QuotePolicy.Public -> QuotePolicyDto.Public
}

internal fun QuotePolicyDto.toModel(): QuotePolicy? = when (this) {
    QuotePolicyDto.Public -> QuotePolicy.Public
    QuotePolicyDto.Followers -> QuotePolicy.Followers
    QuotePolicyDto.Nobody -> QuotePolicy.Nobody
    else -> null
}

private fun QuoteState.toQuotedStatus(): QuoteStatus = when (this) {
    QuoteState.Pending -> QuoteStatus.Pending
    QuoteState.Accepted -> QuoteStatus.Accepted
    QuoteState.Rejected -> QuoteStatus.Rejected
    QuoteState.Deleted -> QuoteStatus.Deleted
    QuoteState.BlockedAccount -> QuoteStatus.BlockedAccount
    QuoteState.BlockedDomain -> QuoteStatus.BlockedDomain
    QuoteState.MutedAccount -> QuoteStatus.MutedAccount
    else -> QuoteStatus.Unauthorized
}

private fun QuoteApproval.toQuotePermission(): QuotePermission {
    /*
     * From https://docs.joinmastodon.org/client/quotes/#interpreting-quote-policies
     *
     * For reference, the Mastodon Web UI uses the current_user, automatic and manual values as follows:
     *
     * - if current_user is automatic, allow quoting the post and label the button "Quote"
     * - if the current_user is manual, allow quoting the post and label the button
     *   "Request to quote" / "Author will manually review"
     * - if the current_user is unknown or denied, disallow quoting, and display either
     *   "Only followers can quote this post" or "You are not allowed to quote this post"
     *   depending on the presence of followers in the policies
     */
    return when (currentUser) {
        QuotePolicyForCurrentUser.Automatic -> QuotePermission.AutomaticallyApprove

        QuotePolicyForCurrentUser.Manual -> QuotePermission.ManualApprove

        else -> {
            if (automatic.contains(QuotePolicyDto.Followers) || manual.contains(QuotePolicyDto.Followers)) {
                QuotePermission.OnlyFollowers
            } else {
                QuotePermission.Unauthorized
            }
        }
    }
}

private fun StatusMention.toModel() = UserModel(
    id = id,
    username = username,
    handle = acct,
    url = url,
)

internal fun StatusSource.toModel() = PostModel(
    content = text.orEmpty(),
    id = id,
    spoiler = spoilerText,
)

internal fun PreviewCard.toModel() = PreviewCardModel(
    title = title,
    description = description,
    type =
    when (type) {
        PreviewCardType.LINK -> PreviewType.Link
        PreviewCardType.PHOTO -> PreviewType.Photo
        PreviewCardType.VIDEO -> PreviewType.Video
        else -> PreviewType.Unknown
    },
    url = url,
    image = image,
    providerName = providerName,
)

internal fun StatusContext.toModel() = TimelineContextModel(
    ancestors = ancestors.map { it.toModelWithReply() },
    descendants = descendants.map { it.toModelWithReply() },
)

internal fun MediaAttachment.toModel() = AttachmentModel(
    blurHash = blurHash,
    description = description,
    id = id,
    originalHeight = meta?.original?.height,
    originalWidth = meta?.original?.width,
    previewUrl = previewUrl,
    type = type.toModel(),
    url = url,
)

internal fun MediaTypeDto.toModel(): MediaType = when (this) {
    IMAGE -> MediaType.Image
    VIDEO -> MediaType.Video
    GIFV -> MediaType.Image
    AUDIO -> MediaType.Audio
    UNKNOWN -> MediaType.Unknown
}

internal fun String.toVisibility(): Visibility = when (this) {
    ContentVisibility.PUBLIC -> Visibility.Public
    ContentVisibility.UNLISTED -> Visibility.Unlisted
    ContentVisibility.PRIVATE -> Visibility.Private
    ContentVisibility.DIRECT -> Visibility.Direct
    else -> Visibility.Circle(id = this)
}

internal fun Visibility.toDto(): String = when (this) {
    Visibility.Direct -> ContentVisibility.DIRECT
    Visibility.Private -> ContentVisibility.PRIVATE
    Visibility.Public -> ContentVisibility.PUBLIC
    Visibility.LocalPublic -> ContentVisibility.PUBLIC
    Visibility.Unlisted -> ContentVisibility.UNLISTED
    Visibility.LocalUnlisted -> ContentVisibility.UNLISTED
    is Visibility.Circle -> id.orEmpty()
}

internal fun Account.toModel() = UserModel(
    avatar = avatar,
    bio = note,
    bot = bot,
    created = createdAt,
    discoverable = discoverable ?: true,
    displayName = displayName,
    emojis = emojis?.map { it.toModel() }.orEmpty(),
    postCount = statusesCount,
    fields = fields.map { it.toModel() },
    followers = followersCount,
    following = followingCount,
    group = group,
    handle = acct,
    header = header,
    id = id,
    locked = locked,
    noIndex = noIndex,
    url = url,
    username = username,
)

internal fun CredentialAccount.toModel() = UserModel(
    avatar = avatar,
    bio = source?.note ?: note,
    bot = bot,
    created = createdAt,
    discoverable = discoverable ?: true,
    displayName = displayName,
    postCount = statusesCount,
    fields = (source?.fields ?: fields).map { it.toModel() },
    followers = followersCount,
    following = followingCount,
    group = group,
    handle = acct,
    header = header,
    id = id,
    locked = locked,
    noIndex = noIndex,
    quotePolicy = source?.quotePolicy?.toModel(),
    url = url,
    username = username,
)

internal fun Field.toModel() = FieldModel(
    key = name,
    value = value,
    verified = verifiedAt != null,
)

internal fun HistoryItem.toModel() = HashtagHistoryItem(
    day = day,
    users = accounts,
    uses = uses,
)

internal fun Tag.toModel() = TagModel(
    history = history?.map { it.toModel() }.orEmpty(),
    following = following,
    name = name,
    url = url,
)

internal fun NotificationTypeDto.toModel(): NotificationType = when (this) {
    NotificationTypeDto.MENTION -> NotificationType.Mention
    NotificationTypeDto.STATUS -> NotificationType.Post
    NotificationTypeDto.REBLOG -> NotificationType.Reblog
    NotificationTypeDto.FOLLOW -> NotificationType.Follow
    NotificationTypeDto.FOLLOW_REQUEST -> NotificationType.FollowRequest
    NotificationTypeDto.FAVOURITE -> NotificationType.Favorite
    NotificationTypeDto.POLL -> NotificationType.Poll
    NotificationTypeDto.UPDATE -> NotificationType.Update
    NotificationTypeDto.QUOTE -> NotificationType.Quote
    NotificationTypeDto.QUOTED_UPDATE -> NotificationType.QuotedUpdate
    else -> NotificationType.Unknown
}

internal fun NotificationType.toDto(): NotificationTypeDto? = when (this) {
    NotificationType.Post -> NotificationTypeDto.STATUS
    NotificationType.Favorite -> NotificationTypeDto.FAVOURITE
    NotificationType.Follow -> NotificationTypeDto.FOLLOW
    NotificationType.FollowRequest -> NotificationTypeDto.FOLLOW_REQUEST
    NotificationType.Mention -> NotificationTypeDto.MENTION
    NotificationType.Poll -> NotificationTypeDto.POLL
    NotificationType.Quote -> NotificationTypeDto.QUOTE
    NotificationType.QuotedUpdate -> NotificationTypeDto.QUOTED_UPDATE
    NotificationType.Reblog -> NotificationTypeDto.REBLOG
    NotificationType.Update -> NotificationTypeDto.UPDATE
    else -> null
}

internal fun NotificationPolicy.toDto(): NotificationPolicyDto = when (this) {
    NotificationPolicy.All -> NotificationPolicyDto.ALL
    NotificationPolicy.Followed -> NotificationPolicyDto.FOLLOWED
    NotificationPolicy.Follower -> NotificationPolicyDto.FOLLOWER
    NotificationPolicy.None -> NotificationPolicyDto.NONE
}

internal fun Notification.toModel() = NotificationModel(
    post = status?.toModelWithReply(),
    id = id,
    read = dismissed,
    type = type.toModel(),
    user = account?.toModel(),
)

internal fun WebPush.toModel() = PushNotificationModel(
    id = id.toString(),
    type = type.toModel(),
    title = title,
    body = body,
)

internal fun Relationship.toModel() = RelationshipModel(
    blocking = blocking,
    followedBy = followedBy,
    following = following,
    id = id,
    muting = muting,
    mutingNotifications = mutingNotifications,
    note = note,
    notifying = notifying,
    requested = requested,
    requestedBy = requestedBy,
)

internal fun TrendsLink.toModel() = LinkModel(
    authorName = authorName,
    description = description,
    image = image,
    title = title.orEmpty(),
    url = url.orEmpty(),
)

internal fun FriendicaPhoto.toModel() = AttachmentModel(
    album = album,
    description = desc,
    id = id,
    mediaId = mediaId.orEmpty(),
    thumbnail = thumb,
    type = MediaType.Image,
    url = link.firstOrNull().orEmpty(),
)

internal fun UserListReplyPolicy.toModel(): CircleReplyPolicy = when (this) {
    UserListReplyPolicy.FOLLOWED -> CircleReplyPolicy.Followed
    UserListReplyPolicy.LIST -> CircleReplyPolicy.List
    UserListReplyPolicy.NONE -> CircleReplyPolicy.None
}

internal fun CircleReplyPolicy.toDto(): String = when (this) {
    CircleReplyPolicy.Followed -> "followed"
    CircleReplyPolicy.List -> "list"
    CircleReplyPolicy.None -> "none"
}

internal fun UserList.toModel() = CircleModel(
    exclusive = exclusive,
    id = id,
    name = title,
    replyPolicy = repliesPolicy?.toModel() ?: CircleReplyPolicy.List,
    type = id.toCircleType(),
)

private fun String.toCircleType(): CircleType = when {
    startsWith("channel:") -> CircleType.Predefined
    startsWith("group:") -> CircleType.Group
    else -> CircleType.UserDefined
}

internal fun FriendicaCircle.toModel() = CircleModel(
    id = id,
    name = title,
)

internal fun Poll.toModel() = PollModel(
    expired = expired,
    expiresAt = expiresAt,
    id = id,
    multiple = multiple,
    options = options.map { it.toModel() },
    ownVotes = ownVotes,
    voted = voted,
    voters = votersCount ?: 0,
    votes = votesCount ?: 0,
)

internal fun PollOption.toModel() = PollOptionModel(
    title = title,
    votes = votesCount,
)

internal fun Instance.toModel() = NodeInfoModel(
    activeUsers = usage?.users?.activeMonth,
    attachmentLimit = configuration?.statuses?.maxMediaAttachments,
    characterLimit = configuration?.statuses?.maxCharacters,
    contact = contact?.account?.toModel(),
    description = description,
    domain = domain,
    languages = languages,
    rules = rules.map { it.toModel() },
    sourceUrl = sourceUrl,
    thumbnail = thumbnail?.url,
    title = title,
    uri = uri,
    vapidKey = configuration?.vapid?.publicKey,
    version = version,
)

internal fun InstanceRule.toModel() = RuleModel(
    id = id,
    text = text,
)

internal fun FriendicaContact.toModel() = UserModel(
    avatar = profileImageUrl,
    bio = description,
    displayName = screenName,
    id = id.toString(),
    url = url,
    username = name,
)

internal fun FriendicaPrivateMessage.toModel() = DirectMessageModel(
    created =
    createdAt?.let { date ->
        parseDate(
            value = date,
            format = FriendicaDateFormats.PRIVATE_MESSAGES,
        )
    },
    id = id.toString(),
    parentUri = parentUri,
    read = seen ?: true,
    recipient = recipient?.toModel(),
    sender = sender?.toModel(),
    text = text,
    title = title,
)

internal fun SearchResultType.toDto(): String = when (this) {
    SearchResultType.Posts -> "statuses"
    SearchResultType.Hashtags -> "hashtags"
    SearchResultType.Users -> "accounts"
}

internal fun ScheduledPollParams.toModel() = PollModel(
    id = "",
    multiple = multiple,
    options = options.map { PollOptionModel(title = it) },
)

internal fun ScheduledStatus.toModel() = PostModel(
    attachments = attachments.map { it.toModel() },
    content = params?.text.orEmpty(),
    id = id,
    parentId = params?.inReplyToId,
    poll = params?.poll?.toModel(),
    scheduled = scheduledAt,
    sensitive = params?.sensitive == true,
    spoiler = params?.spoilerText,
    visibility = params?.visibility?.toVisibility() ?: Visibility.Public,
)

internal fun ReportCategory.toDto(): String = when (this) {
    ReportCategory.Legal -> "legal"
    ReportCategory.Other -> "other"
    ReportCategory.Spam -> "spam"
    ReportCategory.Violation -> "violation"
}

internal fun CustomEmoji.toModel() = EmojiModel(
    url = url,
    code = shortCode,
    staticUrl = staticUrl,
    category = category,
    visibleInPicker = visibleInPicker,
)

private object FriendicaDateFormats {
    const val PRIVATE_MESSAGES = "EEE MMM dd HH:mm:ss xxxx yyyy"
    const val EVENTS = "yyyy-MM-dd HH:mm:ss"
}

internal fun MarkerType.toDto(): String = when (this) {
    MarkerType.Home -> "home"
    MarkerType.Notifications -> "notifications"
}

internal fun Markers.toModel(): List<MarkerModel> = buildList {
    this@toModel.home?.lastReadId?.also { lastReadId ->
        this +=
            MarkerModel(
                type = MarkerType.Home,
                lastReadId = lastReadId,
            )
    }
    this@toModel.notifications?.lastReadId?.also { lastReadId ->
        this +=
            MarkerModel(
                type = MarkerType.Notifications,
                lastReadId = lastReadId,
            )
    }
}

private fun String?.toEventType(): EventType = when (this) {
    "birthday" -> EventType.Birthday
    else -> EventType.Event
}

internal fun Event.toModel() = EventModel(
    id = id.toString(),
    uri = uri,
    title = name,
    description = description,
    startTime =
    parseDate(
        value = startTime,
        format = FriendicaDateFormats.EVENTS,
        withLocalTimezone = true,
    ),
    endTime =
    endTime?.let { date ->
        parseDate(
            value = date,
            format = FriendicaDateFormats.EVENTS,
            withLocalTimezone = true,
        ).takeIf {
            val t = it.toEpochMillis()
            val year = t.extractDatePart().year
            year > 1970
        }
    },
    type = type.toEventType(),
    ongoing = noFinish != 0,
    place = place,
)

internal fun StatusReaction.toModel() = ReactionModel(
    count = count,
    isMe = me == true,
    name = name,
    staticUrl = staticUrl,
    url = url,
)

internal fun Announcement.toModel() = AnnouncementModel(
    id = id,
    content = content,
    emojis = emojis.map { it.toModel() },
    published = publishedAt,
    reactions = reactions.map { it.toModel() },
    reactionsAllowed = reactionsAllowed ?: true,
    read = read,
    updated = updatedAt,
)
