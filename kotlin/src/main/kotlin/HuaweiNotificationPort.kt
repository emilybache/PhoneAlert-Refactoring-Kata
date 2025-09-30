interface HuaweiNotificationPort {
     fun sendAlertNotification(
        deviceToken: String,
        content: String,
        deeplink: String? = null,
        customDataMap: Map<String, String> = mapOf(),
    )

    suspend fun sendSilentNotification(
        deviceToken: String,
        customDataMap: Map<String, String> = mapOf(),
    )
}
