import java.util.UUID

sealed class Notification {
    abstract val customerId: String
    abstract val customDataMap: Map<String, String>
    abstract val notificationId: UUID?
}
