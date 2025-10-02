import java.util.UUID

class NotificationPersistencePortFake : NotificationPersistencePort {
    constructor(templateId: String, template: String) {
        this.templates[templateId] = template
        this.notificationRecords = HashMap()
    }

    val templates: HashMap<String, String> = HashMap()
    val notificationRecords: HashMap<UUID, NotificationRecord>

    override fun getTemplateByTemplateId(templateId: String): String {
        return templates[templateId].toString()
    }

    override fun save(notification: NotificationRecord): NotificationRecord {
        notificationRecords[notification.id] = notification;
        return notification
    }

    override fun find(notificationId: UUID): NotificationRecord? {
        return notificationRecords[notificationId]
    }

    override fun update(notification: NotificationRecord): NotificationRecord {
        save(notification)
        return notification
    }

}
