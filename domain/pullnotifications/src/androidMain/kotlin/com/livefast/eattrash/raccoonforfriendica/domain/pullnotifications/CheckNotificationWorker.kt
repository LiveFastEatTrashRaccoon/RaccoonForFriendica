package com.livefast.eattrash.raccoonforfriendica.domain.pullnotifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.livefast.eattrash.raccoonforfriendica.core.resources.CoreRes
import com.livefast.eattrash.raccoonforfriendica.core.resources.unread_notification_body
import com.livefast.eattrash.raccoonforfriendica.core.resources.unread_notification_title
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.repository.InboxManager
import dev.zacsweers.metrox.android.MetroApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import java.util.Collections.max

internal class CheckNotificationWorker(private val context: Context, parameters: WorkerParameters) :
    CoroutineWorker(context, parameters) {
    private val component: PullNotificationComponent get() =
        (applicationContext as? MetroApplication)?.appComponentProviders as? PullNotificationComponent
            ?: error("PullNotificationComponent not found in MetroApplication")
    private val inboxManager: InboxManager by lazy { component.inboxManager }

    private val notificationManager: NotificationManager
        get() = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    override suspend fun getForegroundInfo(): ForegroundInfo = ForegroundInfo(
        getNextNotificationId(),
        Notification
            .Builder(context, NotificationConstants.CHANNEL_ID)
            .setContentTitle("Raccoon")
            .setSmallIcon(R.drawable.ic_monochrome)
            .setContentIntent(getPendingIntent())
            .build(),
    )

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        inboxManager.refreshUnreadCount()
        val unread = inboxManager.unreadCount.value
        if (unread > 0) {
            sendNotification(unread)
        }
        Result.success()
    }

    private suspend fun sendNotification(count: Int) {
        safeCallSuspend {
            val notification =
                Notification
                    .Builder(context, NotificationConstants.CHANNEL_ID)
                    .setContentTitle(getString(CoreRes.string.unread_notification_title))
                    .setContentText(getPluralString(CoreRes.plurals.unread_notification_body, count, count))
                    .setSmallIcon(R.drawable.ic_monochrome)
                    .setContentIntent(getPendingIntent())
                    .setNumber(count)
                    .build()
            val notificationId = getNextNotificationId()
            notificationManager.notify(
                NotificationConstants.NOTIFICATION_TAG,
                notificationId,
                notification,
            )
        }
    }

    private fun getPendingIntent(): PendingIntent {
        val intent =
            Intent(
                context,
                Class.forName(ACTIVITY_NAME),
            ).apply {
                putExtra(InboxManager.OPEN_INBOX_AT_STARTUP, true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun getNextNotificationId(): Int {
        val activeNotifications =
            notificationManager.activeNotifications.filter { it.tag == context.packageName }
        return if (activeNotifications.isEmpty()) {
            0
        } else {
            max(activeNotifications.map { it.id }) + 1
        }
    }

    companion object {
        private const val ACTIVITY_NAME = "com.livefast.eattrash.raccoonforfriendica.MainActivity"
    }
}
