class NotificationReceiptOutboxSpy(val spy: StringBuilder) : NotificationReceiptOutbox {
    override fun publishNotificationReceiptEvent(
        notificationRecord: NotificationRecord,
        idempotenceKey: String
    ) {
        spy.append("""publish notification receipt event 
            NotificationRecord(
            |customerId=$notificationRecord.customerId, 
            |notificationDomain=$notificationRecord.notificationDomain, 
            |notificationType=$notificationRecord.notificationType, 
            |templateId=$notificationRecord.templateId, 
            |templateData=$notificationRecord.templateData, 
            |customData=$notificationRecord.customData, 
            |deeplink=$notificationRecord.deeplink, 
            |status=$notificationRecord.status, 
            |devicesReached=$notificationRecord.devicesReached, 
            |totalDevices=$notificationRecord.totalDevices, 
            |createdAt=$notificationRecord.createdAt, 
            |updatedAt=$notificationRecord.updatedAt, 
            |completedAt=$notificationRecord.completedAt)
             """.trimIndent())
    }

}
