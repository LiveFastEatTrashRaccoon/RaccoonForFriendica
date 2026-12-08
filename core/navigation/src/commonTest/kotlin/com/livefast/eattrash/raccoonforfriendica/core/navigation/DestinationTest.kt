package com.livefast.eattrash.raccoonforfriendica.core.navigation

import androidx.compose.runtime.saveable.SaverScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DestinationTest {

    private val allDestinations: List<Destination> = listOf(
        Destination.Main,
        Destination.PostDetail(postId = "1", swipeNavigationEnabled = false),
        Destination.PostDetail(postId = "2", swipeNavigationEnabled = true, otherInstance = "example.org"),
        Destination.ForumList(userId = "u1"),
        Destination.ForumList(userId = "u2", otherInstance = "example.org"),
        Destination.UserDetail(userId = "u1"),
        Destination.UserDetail(userId = "u2", otherInstance = "example.org"),
        Destination.Settings,
        Destination.HashTag(tag = "kotlin"),
        Destination.HashTag(tag = "kmp", otherInstance = "example.org"),
        Destination.UserList(type = 0),
        Destination.UserList(
            type = 1,
            userId = "u1",
            postId = "p1",
            enableExport = true,
            infoCount = 42,
            otherInstance = "example.org",
        ),
        Destination.Favorites,
        Destination.Bookmarks,
        Destination.QuotingPosts(postId = "p1", count = 3),
        Destination.QuotingPosts(postId = "p2", count = 5, otherInstance = "example.org"),
        Destination.FollowedHashtags,
        Destination.Composer(),
        Destination.Composer(
            inReplyToId = "p1",
            inReplyToUsername = "alice",
            inReplyToHandle = "@alice@example.org",
            quotedId = "p2",
            groupUsername = "devs",
            groupHandle = "@devs@example.org",
            editedPostId = "p3",
            scheduledPostId = "s1",
            draftId = "d1",
            urlToShare = "https://example.org",
            initialText = "hello",
            hasInitialAttachment = true,
        ),
        Destination.Search,
        Destination.Thread(postId = "p1", swipeNavigationEnabled = false),
        Destination.Thread(postId = "p2", swipeNavigationEnabled = true, otherInstance = "example.org"),
        Destination.ImageDetail(urls = listOf("https://example.org/a.png")),
        Destination.ImageDetail(
            urls = listOf("https://example.org/a.png", "https://example.org/b.mp4"),
            initialIndex = 1,
            videoIndices = listOf(1),
        ),
        Destination.ManageBlocks,
        Destination.Circles,
        Destination.CircleMembers(circleId = "c1"),
        Destination.CircleTimeline(circleId = "c2"),
        Destination.FollowRequests,
        Destination.EditProfile,
        Destination.NodeInfo,
        Destination.ConversationList,
        Destination.Conversation(otherUserId = "u1", parentUri = "https://example.org/conv/1"),
        Destination.Gallery,
        Destination.AlbumDetail(name = "Vacation"),
        Destination.Unpublished,
        Destination.CreateReport(userId = "u1"),
        Destination.CreateReport(userId = "u1", postId = "p1"),
        Destination.UserFeedback,
        Destination.Calendar,
        Destination.EventDetail(eventId = "e1"),
        Destination.Licences,
        Destination.WebView(url = "https://example.org"),
        Destination.Announcements,
        Destination.Acknowledgements,
        Destination.ShortcutList,
        Destination.ShortcutTimeline(node = "example.org"),
        Destination.Login(type = 1),
        Destination.LegacyLogin,
        Destination.NewAccount,
        Destination.ManageUserCircles(userId = "u1"),
        Destination.Explore,
        Destination.Inbox,
        Destination.Profile,
        Destination.ConfigureTimelineTypes,
    )

    @Test
    fun `given all destinations when saved and restored with Saver then original values are returned`() {
        val saverScope = SaverScope { true }

        for (destination in allDestinations) {
            with(Destination.Saver) {
                val saved = saverScope.save(destination)
                assertNotNull(saved)
                val restored = restore(saved)
                assertEquals(destination, restored)
            }
        }
    }

    @Test
    fun `given all destinations when serialized with SavedStateConfiguration then restored`() {
        val json = Json {
            serializersModule = Destination.SavedStateConfiguration.serializersModule
        }
        val serializer = PolymorphicSerializer(NavKey::class)

        for (destination in allDestinations) {
            val encoded = json.encodeToString(serializer, destination)
            val decoded = json.decodeFromString(serializer, encoded)
            assertEquals(destination, decoded)
        }
    }
}
