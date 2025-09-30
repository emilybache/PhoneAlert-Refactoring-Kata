

import Notification
import java.util.UUID

interface NotificationServicePort {
    suspend fun sendNotification(
        trackingId: String,
        notification: Notification,
    )

    fun createNotification(
        trackingId: String,
        notification: Notification,
    ): UUID
}
