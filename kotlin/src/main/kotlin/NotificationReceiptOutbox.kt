
interface NotificationReceiptOutbox {
    fun publishNotificationReceiptEvent(
        notificationRecord: NotificationRecord,
        trackingId: String,
    )
}
