import java.time.Instant
import java.util.UUID

/**
 * Domain model for notification records stored in database
 * Represents the complete lifecycle of a notification from creation to delivery
 */
data class NotificationRecord(
    val id: UUID,
    val customerId: String,
    val notificationDomain: String,
    val notificationType: NotificationType,
    val templateId: String? = null,
    val templateData: Map<String, String> = emptyMap(),
    val customData: Map<String, String> = emptyMap(),
    val deeplink: String? = null,
    val status: NotificationStatus,
    val devicesReached: Int = 0,
    val totalDevices: Int = 0,
    val createdAt: Instant,
    val updatedAt: Instant,
    val completedAt: Instant? = null,
) {
    companion object {
        /**
         * Create a new pending notification record
         */
        fun createPending(
            id: UUID,
            customerId: String,
            notificationDomain: String,
            notificationType: NotificationType,
            templateId: String? = null,
            templateData: Map<String, String> = emptyMap(),
            customData: Map<String, String> = emptyMap(),
            deeplink: String? = null,
        ): NotificationRecord {
            val now = Instant.now()
            return NotificationRecord(
                id = id,
                customerId = customerId,
                notificationDomain = notificationDomain,
                notificationType = notificationType,
                templateId = templateId,
                templateData = templateData,
                customData = customData,
                deeplink = deeplink,
                status = NotificationStatus.PENDING,
                devicesReached = 0,
                totalDevices = 0,
                createdAt = now,
                updatedAt = now,
                completedAt = null,
            )
        }
    }

    /**
     * Update notification status with delivery results
     */
    fun withDeliveryResults(
        status: NotificationStatus,
        devicesReached: Int,
        totalDevices: Int,
    ): NotificationRecord {
        return copy(
            status = status,
            devicesReached = devicesReached,
            totalDevices = totalDevices,
            updatedAt = Instant.now(),
            completedAt = if (status != NotificationStatus.PENDING) Instant.now() else null,
        )
    }

}
