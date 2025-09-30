
interface DeviceTokenServicePort {
    suspend fun registerDeviceToken(device: Device)

    fun getActiveDevicesByCustomerId(customerId: String): List<Device>

    suspend fun archiveByDeviceToken(deviceToken: String)
}
