import java.util.UUID

data class SilentNotification(
    override val customerId: String,
    override val customDataMap: Map<String, String>,
    override val notificationId: UUID? = null,
) : Notification()
