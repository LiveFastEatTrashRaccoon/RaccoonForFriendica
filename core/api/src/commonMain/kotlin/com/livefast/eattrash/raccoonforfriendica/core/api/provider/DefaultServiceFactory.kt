package com.livefast.eattrash.raccoonforfriendica.core.api.provider

import com.livefast.eattrash.raccoonforfriendica.core.api.service.AnnouncementService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.AnnouncementServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.AppService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.AppServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.CollectionService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.CollectionServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.DirectMessageService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.DirectMessageServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.EventService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.EventServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.FollowRequestService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.FollowRequestServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.InstanceService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.InstanceServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.ListService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.ListServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.MarkerService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.MarkerServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.MediaService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.MediaServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.NotificationService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.NotificationServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PhotoAlbumService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PhotoAlbumServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PhotoService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PhotoServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PollService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PollServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PushService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.PushServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.ReportService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.ReportServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.SearchService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.SearchServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.StatusService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.StatusServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.TagsService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.TagsServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.TimelineService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.TimelineServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.TrendsService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.TrendsServiceFactory
import com.livefast.eattrash.raccoonforfriendica.core.api.service.UserService
import com.livefast.eattrash.raccoonforfriendica.core.api.service.UserServiceFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import kotlin.reflect.KClass
import kotlin.reflect.cast

@ContributesBinding(AppScope::class)
@Inject
class DefaultServiceFactory(
    announcementServiceFactory: AnnouncementServiceFactory,
    appServiceFactory: AppServiceFactory,
    collectionServiceFactory: CollectionServiceFactory,
    directMessageServiceFactory: DirectMessageServiceFactory,
    eventServiceFactory: EventServiceFactory,
    followRequestServiceFactory: FollowRequestServiceFactory,
    instanceServiceFactory: InstanceServiceFactory,
    listServiceFactory: ListServiceFactory,
    markerServiceFactory: MarkerServiceFactory,
    mediaServiceFactory: MediaServiceFactory,
    notificationServiceFactory: NotificationServiceFactory,
    photoAlbumServiceFactory: PhotoAlbumServiceFactory,
    photoServiceFactory: PhotoServiceFactory,
    pollServiceFactory: PollServiceFactory,
    pushServiceFactory: PushServiceFactory,
    reportServiceFactory: ReportServiceFactory,
    searchServiceFactory: SearchServiceFactory,
    statusServiceFactory: StatusServiceFactory,
    tagsServiceFactory: TagsServiceFactory,
    timelineServiceFactory: TimelineServiceFactory,
    trendsServiceFactory: TrendsServiceFactory,
    userServiceFactory: UserServiceFactory,
) : ServiceFactory {

    private val factoryMap: Map<KClass<*>, (String, HttpClient) -> Any> = mapOf(
        AnnouncementService::class to announcementServiceFactory::create,
        AppService::class to appServiceFactory::create,
        CollectionService::class to collectionServiceFactory::create,
        DirectMessageService::class to directMessageServiceFactory::create,
        EventService::class to eventServiceFactory::create,
        FollowRequestService::class to followRequestServiceFactory::create,
        InstanceService::class to instanceServiceFactory::create,
        ListService::class to listServiceFactory::create,
        MarkerService::class to markerServiceFactory::create,
        MediaService::class to mediaServiceFactory::create,
        NotificationService::class to notificationServiceFactory::create,
        PhotoAlbumService::class to photoAlbumServiceFactory::create,
        PhotoService::class to photoServiceFactory::create,
        PollService::class to pollServiceFactory::create,
        PushService::class to pushServiceFactory::create,
        ReportService::class to reportServiceFactory::create,
        SearchService::class to searchServiceFactory::create,
        StatusService::class to statusServiceFactory::create,
        TagsService::class to tagsServiceFactory::create,
        TimelineService::class to timelineServiceFactory::create,
        TrendsService::class to trendsServiceFactory::create,
        UserService::class to userServiceFactory::create,
    )

    override fun <T : Any> create(clazz: KClass<T>, baseUrl: String, client: HttpClient): T {
        val creator = requireNotNull(factoryMap[clazz]) { "Unknown service class: ${clazz.simpleName}" }
        return clazz.cast(creator(baseUrl, client))
    }
}
