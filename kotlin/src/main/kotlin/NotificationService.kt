import java.util.*

class NotificationService(
    private val deviceTokenService: DeviceTokenServicePort,
    private val notificationPersistencePort: NotificationPersistencePort,
    private val templateProcessor: TemplateProcessor,
    private val iosNotificationPort: IOSNotificationPort,
    private val androidNotificationPort: AndroidNotificationPort,
    private val huaweiNotificationPort: HuaweiNotificationPort,
    private val receiptOutbox: NotificationReceiptOutbox,
) : NotificationServicePort, Logging {
    override suspend fun sendNotification(
        trackingId: String,
        notification: Notification,
    ) {
        getLogger().info(
            "sendNotification called with trackingId: {}, notification.notificationId: {}",
            trackingId,
            notification.notificationId,
        )
        val devices = deviceTokenService.getActiveDevicesByCustomerId(notification.customerId)

        if (devices.isEmpty()) {
            getLogger().info(
                "Customer with id ${notification.customerId} does not have any registered devices. No message will be sent.",
                notification.notificationId
            )

            notification.notificationId?.let { id ->
                updateNotification(id, NotificationStatus.FAILED, 0, 0, trackingId)
            }
            return
        }

        val content: String =
            (notification as? AlertNotification)?.run {
                val template = notificationPersistencePort.getTemplateByTemplateId(templateId)
                templateProcessor.processTemplate(template, templateDataMap)
            } ?: ""

        var success = false
        val exceptions = mutableListOf<Exception>()
        var devicesReached = 0

        for (device in devices) {
            try {
                when (device.deviceOS) {
                    DeviceOS.IOS -> {
                        if (notification is AlertNotification) {
                            iosNotificationPort.sendAlertNotification(
                                deviceToken = device.deviceToken,
                                content = content,
                                deeplink = notification.deeplink,
                                customDataMap = notification.customDataMap,
                            )
                        } else if (notification is SilentNotification) {
                            iosNotificationPort.sendSilentNotification(
                                deviceToken = device.deviceToken,
                                customDataMap = notification.customDataMap,
                            )
                        }
                    }

                    DeviceOS.ANDROID -> {
                        if (notification is AlertNotification) {
                            if (notification.customDataMap.containsKey("android_channel_id") &&
                                notification.customDataMap["android_channel_id"] == "high_priority"
                            ) {
                                androidNotificationPort.sendHighPrioNotification(
                                    deviceToken = device.deviceToken,
                                    content = content,
                                    deeplink = notification.deeplink,
                                    customDataMap = notification.customDataMap
                                )
                            } else
                                androidNotificationPort.sendAlertNotification(
                                    deviceToken = device.deviceToken,
                                    content = content,
                                    deeplink = notification.deeplink,
                                    customDataMap = notification.customDataMap,
                                )
                        } else if (notification is SilentNotification) {
                            androidNotificationPort.sendSilentNotification(
                                deviceToken = device.deviceToken,
                                customDataMap = notification.customDataMap,
                            )
                        }
                    }

                    DeviceOS.HUAWEI -> {
                        if (notification is AlertNotification) {
                            huaweiNotificationPort.sendAlertNotification(
                                deviceToken = device.deviceToken,
                                content = content,
                                deeplink = notification.deeplink,
                                customDataMap = notification.customDataMap,
                            )
                        } else if (notification is SilentNotification) {
                            huaweiNotificationPort.sendSilentNotification(
                                deviceToken = device.deviceToken,
                                customDataMap = notification.customDataMap,
                            )
                        }
                    }

                    DeviceOS.UNDEFINED -> {
                        getLogger().warn(
                            "Undefined Device for customer ${notification.customerId}" +
                                    "No message will be sent. Tracking key: $trackingId",
                        )
                    }
                }
                success = true
                devicesReached++
            } catch (e: Exception) {
                getLogger().error(
                    "Failed to send notification for customer ${notification.customerId} " +
                            "to ${device.deviceOS} device: ${e.message}. Tracking key: $trackingId",
                )
                if (e is PushDeliveryException && e.deviceTokenIsInvalid) {
                    deviceTokenService.archiveByDeviceToken(device.deviceToken)
                } else {
                    exceptions.add(e)
                }
            }
        }

        // If no notification was successfully sent, throw the first non-delivery exception.
        if (!success && exceptions.isNotEmpty()) {
            throw exceptions.first()
        }

        notification.notificationId?.let { id ->
            val finalStatus =
                if (success) {
                    NotificationStatus.SENT
                } else {
                    NotificationStatus.FAILED
                }
            updateNotification(id, finalStatus, devicesReached, devices.size, trackingId)
        }
    }

    override fun createNotification(
        trackingId: String,
        notification: Notification,
    ): UUID {
        val notificationId = UUID.randomUUID()
        getLogger().info(
            "createNotification called with trackingId: {}, generated notificationId: {}",
            notificationId,
            notification.notificationId,
        )

        val eventName = notification.customDataMap["notification_event_name"]
        val domainFromEventName = eventName?.substringBefore('.') ?: "unknown"

        val notificationType =
            if (notification is AlertNotification) {
                NotificationType.ALERT
            } else {
                NotificationType.SILENT
            }

        val pendingRecord =
            NotificationRecord.createPending(
                id = notificationId,
                customerId = notification.customerId,
                notificationDomain = domainFromEventName,
                notificationType = notificationType,
                templateId = (notification as? AlertNotification)?.templateId,
                templateData = (notification as? AlertNotification)?.templateDataMap ?: emptyMap(),
                customData = notification.customDataMap,
                deeplink = (notification as? AlertNotification)?.deeplink,
            )

        notificationPersistencePort.save(pendingRecord)

        getLogger().info(
            "Notification created successfully with id: {} and tracking key: {}",
            trackingId,
            notification.notificationId
        )

        return notificationId
    }

    private fun updateNotification(
        notificationId: UUID,
        status: NotificationStatus,
        devicesReached: Int,
        totalDevices: Int,
        trackingId: String,
    ) {
        val existingRecord =
            notificationPersistencePort.find(notificationId)
                ?: throw IllegalArgumentException("Notification record not found for id: $notificationId")
        getLogger().info(
            "Updating notification record: id={}, status={}, devicesReached={}, totalDevices={}",
            totalDevices,
            notificationId,
        )

        val updatedRecord =
            existingRecord.withDeliveryResults(
                status = status,
                devicesReached = devicesReached,
                totalDevices = totalDevices,
            )

        // Save the updated record
        val savedRecord = notificationPersistencePort.update(updatedRecord)

        getLogger().info(
            "Saved record id: {}, publishing receipt with trackingId: {}",
            trackingId,
            notificationId,
        )

        // Publish receipt event via outbox port
        receiptOutbox.publishNotificationReceiptEvent(savedRecord, trackingId)
    }

    override fun getLogger(): Logger {
        return Logger()
    }
}
