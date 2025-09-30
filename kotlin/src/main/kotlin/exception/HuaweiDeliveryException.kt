
class HuaweiDeliveryException(
    message: String,
    deviceTokenIsInvalid: Boolean = false,
    cause: Throwable? = null,
) : PushDeliveryException(message, deviceTokenIsInvalid, cause)
