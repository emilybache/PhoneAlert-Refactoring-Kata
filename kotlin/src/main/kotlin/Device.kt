enum class DeviceOS {
    IOS,
    ANDROID,
    HUAWEI,
    UNDEFINED,
}

data class Device(
    val deviceToken: String,
    val customerId: String,
    val deviceOS: DeviceOS,
)
