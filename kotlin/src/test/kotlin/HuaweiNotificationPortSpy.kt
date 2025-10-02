class HuaweiNotificationPortSpy(val spy: StringBuilder): HuaweiNotificationPort {
    override fun sendAlertNotification(
        deviceToken: String,
        content: String,
        deeplink: String?,
        customDataMap: Map<String, String>
    ) {
        spy.append("""send alert notification to $deviceToken
             $content
             deeplink $deeplink
             custom data $customDataMap
""")
    }

    override suspend fun sendSilentNotification(
        deviceToken: String,
        customDataMap: Map<String, String>
    ) {
        spy.append("""send silent alert notification to $deviceToken
             custom data $customDataMap
             """.trimIndent())
    }
}
