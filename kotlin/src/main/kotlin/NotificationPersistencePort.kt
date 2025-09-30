import java.util.UUID

interface NotificationPersistencePort {
    fun getTemplateByTemplateId(templateId: String): String

    fun save(notification: NotificationRecord): NotificationRecord

    fun find(notificationId: UUID): NotificationRecord?

    fun update(notification: NotificationRecord): NotificationRecord
}
