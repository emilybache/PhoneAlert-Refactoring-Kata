import exception.IosDeliveryException

class IOSNotificationPortSpy(val spy: StringBuilder) : IOSNotificationPort {
    var throwsExceptionsFor: HashMap<String, Boolean> = HashMap()

    fun setThrowsExceptionsFor(deviceId: String) {
        throwsExceptionsFor[deviceId] = true
    }

    override fun sendAlertNotification(
        deviceToken: String,
        content: String,
        deeplink: String?,
        customDataMap: Map<String, String>
    ) {
        if (throwsExceptionsFor.containsKey(deviceToken) && throwsExceptionsFor[deviceToken] == true) {
            spy.append("Throwing exception for device $deviceToken\n")
            throw IosDeliveryException("Cannot send notification")
        }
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
        if (throwsExceptionsFor.containsKey(deviceToken) && throwsExceptionsFor[deviceToken] == true) {
            spy.append("Throwing exception for device $deviceToken\n")
            throw IosDeliveryException("Cannot send notification")
        }
        spy.append("""send silent alert notification to $deviceToken
             custom data $customDataMap
             """.trimIndent())
    }

}
