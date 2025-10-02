import kotlinx.coroutines.CoroutineDispatcher

class DeviceTokenServiceFake : DeviceTokenServicePort {

    private val devices: HashMap<String, ArrayList<Device>> = HashMap()

    override suspend fun registerDeviceToken(device: Device) {
        if (!devices.containsKey(device.customerId)) {
            devices[device.customerId] = ArrayList()
        }
        devices[device.customerId]?.add(device)
    }

    override fun getActiveDevicesByCustomerId(customerId: String): List<Device> {
        return devices[customerId]?.toList() ?: ArrayList()
    }

    override suspend fun archiveByDeviceToken(deviceToken: String) {

    }

}
