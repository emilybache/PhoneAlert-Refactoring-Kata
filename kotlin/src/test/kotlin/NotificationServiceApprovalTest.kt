import kotlinx.coroutines.test.runTest
import org.approvaltests.Approvals
import org.junit.jupiter.api.Test
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NotificationServiceApprovalTest {

    val template = "You spent \$amount \$currency at \$description"
    private val notificationPersistencePortMock: NotificationPersistencePortFake =
        NotificationPersistencePortFake("template_1", template)
    private val deviceTokenServiceMock: DeviceTokenServiceFake = DeviceTokenServiceFake()
    private val spy = kotlin.text.StringBuilder()
    private val IOSNotificationPortMock: IOSNotificationPortSpy = IOSNotificationPortSpy(spy)
    private val androidNotificationPortMock: AndroidNotificationPortSpy = AndroidNotificationPortSpy(spy)
    private val huaweiNotificationPortMock: HuaweiNotificationPortSpy = HuaweiNotificationPortSpy(spy)
    private val notificationReceiptOutboxMock: NotificationReceiptOutbox = NotificationReceiptOutboxSpy(spy)
    private val templateProcessor = TemplateProcessor()

    val notificationService = NotificationService(
        deviceTokenServiceMock,
        notificationPersistencePortMock,
        templateProcessor,
        IOSNotificationPortMock,
        androidNotificationPortMock,
        huaweiNotificationPortMock,
        notificationReceiptOutboxMock
    )
    val iosDevice1 = Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.IOS)
    val iosDevice2 = Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.IOS)
    val androidDevice1 = Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.ANDROID)
    val androidDevice2 = Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.ANDROID)


    val standardCustomData =
        mapOf(
            "notification_event_name" to "event_1",
            "custom_key_1" to "custom_value_1",
        )

    fun alertNotificationWithCustomData(customData: Map<String, String>): AlertNotification {
        return AlertNotification(
            customerId = "customer_1",
            templateId = "template_1",
            templateDataMap =
                mapOf(
                    "amount" to "10.0",
                    "currency" to "EUR",
                    "description" to "description",
                ),
            customDataMap = customData,
        )
    }

    @Test
    fun `sendNotification - it should send with a correct alert notification to iOS devices`() = runTest {
        // given
        deviceTokenServiceMock.registerDeviceToken(iosDevice1)
        deviceTokenServiceMock.registerDeviceToken(iosDevice2)

        // when
        notificationService.sendNotification(
            UUID.randomUUID().toString(),
            alertNotificationWithCustomData(standardCustomData)
        )

        // then
        Approvals.verify(spy)
    }

    @Test
    fun `sendNotification - when no device token is found, it should not send alert notification`() = runTest {
        // Register no devices
        val devices = deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1")
        assertTrue(devices.isEmpty())

        // when
        notificationService.sendNotification(
            UUID.randomUUID().toString(),
            alertNotificationWithCustomData(standardCustomData)
        )

        // then
        assertEquals("", spy.toString())
    }


    @Test
    fun `sendNotification - it should send with a correct alert notification to Android devices`() = runTest {
        // given
        val highprioAndroidCustomData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
                "android_channel_id" to "high_priority",
                "android_priority" to "high",
            )

        deviceTokenServiceMock.registerDeviceToken(androidDevice1)
        deviceTokenServiceMock.registerDeviceToken(androidDevice2)

        // when
        notificationService.sendNotification(
            UUID.randomUUID().toString(),
            alertNotificationWithCustomData(highprioAndroidCustomData)
        )

        // then
        Approvals.verify(spy)
    }

    @Test
    fun `sendNotification - when the first token fails, the rest silent notification should be sent successfully`() =
        runTest {
            // given
            val customData = mapOf("notification_event_name" to "event-1")

            val input =
                SilentNotification(
                    customerId = "customer_1",
                    customDataMap = customData,
                )

            deviceTokenServiceMock.registerDeviceToken(iosDevice1)
            deviceTokenServiceMock.registerDeviceToken(iosDevice2)

            IOSNotificationPortMock.setThrowsExceptionsFor("device_token_1")

            // when
            notificationService.sendNotification(UUID.randomUUID().toString(), input)

            // then
            Approvals.verify(spy)
        }

}