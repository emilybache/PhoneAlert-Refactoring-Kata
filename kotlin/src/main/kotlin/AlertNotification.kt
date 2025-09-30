import java.util.UUID

data class AlertNotification(
    val templateId: String,
    val templateDataMap: Map<String, String>,
    val deeplink: String? = null,
    override val customerId: String,
    override val customDataMap: Map<String, String>,
    override val notificationId: UUID? = null,
) : Notification()
