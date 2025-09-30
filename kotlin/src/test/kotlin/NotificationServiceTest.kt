
import exception.IosDeliveryException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.util.UUID

class NotificationServiceTest {
    private val notificationPersistencePortMock: NotificationPersistencePort = mockk()
    private val deviceTokenServiceMock: DeviceTokenServicePort = mockk()
    private val IOSNotificationPortMock: IOSNotificationPort = mockk()
    private val androidNotificationPortMock: AndroidNotificationPort = mockk()
    private val huaweiNotificationPortMock: HuaweiNotificationPort = mockk()
    private val notificationReceiptOutboxMock: NotificationReceiptOutbox = mockk()
    private val templateProcessor = TemplateProcessor()
    private val notificationService =
        NotificationService(
            deviceTokenService = deviceTokenServiceMock,
            notificationPersistencePort = notificationPersistencePortMock,
            templateProcessor = templateProcessor,
            iosNotificationPort = IOSNotificationPortMock,
            androidNotificationPort = androidNotificationPortMock,
            huaweiNotificationPort = huaweiNotificationPortMock,
            receiptOutbox = notificationReceiptOutboxMock,
        )

    @Test
    fun `sendNotification - it should send with a correct alert notification to iOS devices`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.IOS),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.IOS),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            IOSNotificationPortMock.sendAlertNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit
        coEvery {
            IOSNotificationPortMock.sendAlertNotification(
                "device_token_2",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendAlertNotification(
                deviceToken.first().deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendAlertNotification(
                deviceToken[1].deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
    }

    @Test
    fun `sendNotification - it should send with a correct alert notification to Android devices`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1"
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.ANDROID),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.ANDROID),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            androidNotificationPortMock.sendAlertNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit
        coEvery {
            androidNotificationPortMock.sendAlertNotification(
                "device_token_2",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendAlertNotification(
                deviceToken.first().deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendAlertNotification(
                deviceToken[1].deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
    }

    @Test
    fun `sendNotification - it should send a high prio alert notification to Android devices`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
                "android_channel_id" to "high_priority",
                "android_priority" to "high",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.ANDROID),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            androidNotificationPortMock.sendHighPrioNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendHighPrioNotification(
                deviceToken.first().deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
    }

    @Test
    fun `sendNotification - it should send with a correct alert notification to Huawei devices`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.HUAWEI),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.HUAWEI),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            huaweiNotificationPortMock.sendAlertNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit
        coEvery {
            huaweiNotificationPortMock.sendAlertNotification(
                "device_token_2",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            huaweiNotificationPortMock.sendAlertNotification(
                deviceToken.first().deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
        coVerify(exactly = 1) {
            huaweiNotificationPortMock.sendAlertNotification(
                deviceToken[1].deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
    }

    @Test
    fun `sendNotification - it should send to all kinds of devices`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "ios_token_1", deviceOS = DeviceOS.IOS),
                Device(customerId = "customer_1", deviceToken = "android_token_1", deviceOS = DeviceOS.ANDROID),
                Device(customerId = "customer_1", deviceToken = "huawei_token_1", deviceOS = DeviceOS.HUAWEI),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            IOSNotificationPortMock.sendAlertNotification(
                "ios_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit
        coEvery {
            androidNotificationPortMock.sendAlertNotification(
                "android_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit
        coEvery {
            huaweiNotificationPortMock.sendAlertNotification(
                "android_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendAlertNotification(
                "ios_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendAlertNotification(
                "android_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
        coVerify(exactly = 1) {
            huaweiNotificationPortMock.sendAlertNotification(
                "huawei_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
    }

    @Test
    fun `sendNotification - when no device token is found, it should not send alert notification`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken = listOf<Device>()
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 0) {
            IOSNotificationPortMock.sendAlertNotification(
                any(),
                any(),
                customDataMap = any(),
            )
        }
        coVerify(exactly = 0) {
            androidNotificationPortMock.sendAlertNotification(
                any(),
                any(),
                customDataMap = any(),
            )
        }
        coVerify(exactly = 0) {
            huaweiNotificationPortMock.sendAlertNotification(
                any(),
                any(),
                customDataMap = any(),
            )
        }
    }

    @Test
    fun `sendNotification - when the first token fails, the rest alert notification should be sent successfully`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.IOS),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.IOS),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            IOSNotificationPortMock.sendAlertNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } throws IosDeliveryException("Failed to send notification")

        coEvery {
            IOSNotificationPortMock.sendAlertNotification(
                "device_token_2",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendAlertNotification(
                deviceToken.first().deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendAlertNotification(
                deviceToken[1].deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        }
    }

    @Test
    fun `sendNotification - when iOS alert notification fails due to device token being invalid, the device should be archived`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.IOS),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            IOSNotificationPortMock.sendAlertNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } throws IosDeliveryException("Failed to send notification", true)

        coEvery { deviceTokenServiceMock.archiveByDeviceToken(any()) } returns Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendAlertNotification(
                deviceToken[0].deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
            deviceTokenServiceMock.archiveByDeviceToken(deviceToken[0].deviceToken)
        }
    }

    @Test
    fun `sendNotification - when Android alert notification fails due to Unregistered, the device should be archived`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.ANDROID),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        // Reasons code from apns documentations for Invalid/Expired/Unregistered device token
        // "BadDeviceToken", "ExpiredToken", "Unregistered"

        coEvery {
            androidNotificationPortMock.sendAlertNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } throws
            AndroidDeliveryException(
                "Failed to send notification",
                null,
                true,
            )

        coEvery { deviceTokenServiceMock.archiveByDeviceToken(any()) } returns Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendAlertNotification(
                deviceToken[0].deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
            deviceTokenServiceMock.archiveByDeviceToken(deviceToken[0].deviceToken)
        }
    }

    @Test
    fun `sendNotification - when Huawei alert notification fails due to Unregistered, the device should be archived`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            AlertNotification(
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
        val template = "You spent \$amount \$currency at \$description"
        every { notificationPersistencePortMock.getTemplateByTemplateId("template_1") } returns template

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.HUAWEI),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            huaweiNotificationPortMock.sendAlertNotification(
                "device_token_1",
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
        } throws
            HuaweiDeliveryException(
                "Failed to send notification",
                true,
            )

        coEvery { deviceTokenServiceMock.archiveByDeviceToken(any()) } returns Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            huaweiNotificationPortMock.sendAlertNotification(
                deviceToken[0].deviceToken,
                "You spent 10.0 EUR at description",
                customDataMap = customData,
            )
            deviceTokenServiceMock.archiveByDeviceToken(deviceToken[0].deviceToken)
        }
    }

    @Test
    fun `sendNotification - it should send with a correct silent notification to iOS devices`() {
        // given
        val customData = mapOf("notification_event_name" to "event-1")
        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.IOS),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.IOS),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            IOSNotificationPortMock.sendSilentNotification(
                "device_token_1",
                customData,
            )
        } returns
            Unit
        coEvery {
            IOSNotificationPortMock.sendSilentNotification(
                "device_token_2",
                customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendSilentNotification(
                deviceToken.first().deviceToken,
                customData,
            )
        }
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendSilentNotification(
                deviceToken[1].deviceToken,
                customData,
            )
        }
    }

    @Test
    fun `sendNotification - it should send with a correct silent notification to Android devices`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event-1",
            )
        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.ANDROID),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.ANDROID),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            androidNotificationPortMock.sendSilentNotification(
                "device_token_1",
                customData,
            )
        } returns
            Unit
        coEvery {
            androidNotificationPortMock.sendSilentNotification(
                "device_token_2",
                customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendSilentNotification(
                deviceToken.first().deviceToken,
                customData,
            )
        }
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendSilentNotification(
                deviceToken[1].deviceToken,
                customData,
            )
        }
    }

    @Test
    fun `sendNotification - it should send with a correct silent notification to Huawei devices`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event-1",
            )
        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.HUAWEI),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.HUAWEI),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            huaweiNotificationPortMock.sendSilentNotification(
                "device_token_1",
                customData,
            )
        } returns
            Unit
        coEvery {
            huaweiNotificationPortMock.sendSilentNotification(
                "device_token_2",
                customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            huaweiNotificationPortMock.sendSilentNotification(
                deviceToken.first().deviceToken,
                customData,
            )
        }
        coVerify(exactly = 1) {
            huaweiNotificationPortMock.sendSilentNotification(
                deviceToken[1].deviceToken,
                customData,
            )
        }
    }

    @Test
    fun `sendNotification - when no device token is found, it should not send silent notification`() {
        // given
        val customData = mapOf("notification_event_name" to "event-1")
        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )

        val deviceToken = listOf<Device>()
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 0) {
            IOSNotificationPortMock.sendSilentNotification(
                any(),
                any(),
            )
        }
        coVerify(exactly = 0) {
            androidNotificationPortMock.sendSilentNotification(
                any(),
                any(),
            )
        }
    }

    @Test
    fun `sendNotification - when the first token fails, the rest silent notification should be sent successfully`() {
        // given
        val customData = mapOf("notification_event_name" to "event-1")

        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.IOS),
                Device(customerId = "customer_1", deviceToken = "device_token_2", deviceOS = DeviceOS.IOS),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            IOSNotificationPortMock.sendSilentNotification(
                "device_token_1",
                customData,
            )
        } throws IosDeliveryException("Failed to send notification")

        coEvery {
            IOSNotificationPortMock.sendSilentNotification(
                "device_token_2",
                customData,
            )
        } returns
            Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendSilentNotification(
                deviceToken.first().deviceToken,
                customData,
            )
        }
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendSilentNotification(
                deviceToken[1].deviceToken,
                customData,
            )
        }
    }

    @Test
    fun `sendNotification - when iOS silent notification fails due to device token being invalid, the device should be archived`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )

        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.IOS),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        // Reasons code from apns documentations for Invalid/Expired/Unregistered device token
        // "BadDeviceToken", "ExpiredToken", "Unregistered"
        coEvery {
            IOSNotificationPortMock.sendSilentNotification(
                "device_token_1",
                customDataMap = customData,
            )
        } throws IosDeliveryException("Failed to send notification", true)

        coEvery { deviceTokenServiceMock.archiveByDeviceToken(any()) } returns Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            IOSNotificationPortMock.sendSilentNotification(
                deviceToken[0].deviceToken,
                customDataMap = customData,
            )
            deviceTokenServiceMock.archiveByDeviceToken(deviceToken[0].deviceToken)
        }
    }

    @Test
    fun `sendNotification - when Android silent notification fails due to invalid device token, the device should be archived`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )
        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.ANDROID),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            androidNotificationPortMock.sendSilentNotification(
                "device_token_1",
                customDataMap = customData,
            )
        } throws
            AndroidDeliveryException(
                "Failed to send notification",
                null,
                true,
            )

        coEvery { deviceTokenServiceMock.archiveByDeviceToken(any()) } returns Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            androidNotificationPortMock.sendSilentNotification(
                deviceToken[0].deviceToken,
                customDataMap = customData,
            )
            deviceTokenServiceMock.archiveByDeviceToken(deviceToken[0].deviceToken)
        }
    }

    @Test
    fun `sendNotification - when Huawei silent notification fails due to invalid device token, the device should be archived`() {
        // given
        val customData =
            mapOf(
                "notification_event_name" to "event_1",
                "custom_key_1" to "custom_value_1",
            )
        val input =
            SilentNotification(
                customerId = "customer_1",
                customDataMap = customData,
            )
        val deviceToken =
            listOf(
                Device(customerId = "customer_1", deviceToken = "device_token_1", deviceOS = DeviceOS.HUAWEI),
            )
        every { deviceTokenServiceMock.getActiveDevicesByCustomerId("customer_1") } returns deviceToken

        coEvery {
            huaweiNotificationPortMock.sendSilentNotification(
                "device_token_1",
                customDataMap = customData,
            )
        } throws
            HuaweiDeliveryException(
                "Failed to send notification",
                true,
            )

        coEvery { deviceTokenServiceMock.archiveByDeviceToken(any()) } returns Unit

        // when
        runTest {
            notificationService.sendNotification(UUID.randomUUID().toString(), input)
        }

        // then
        coVerify(exactly = 1) {
            huaweiNotificationPortMock.sendSilentNotification(
                deviceToken[0].deviceToken,
                customDataMap = customData,
            )
            deviceTokenServiceMock.archiveByDeviceToken(deviceToken[0].deviceToken)
        }
    }
}
