
class AndroidDeliveryException(
    message: String,
    cause: Throwable? = null,
    deviceTokenIsInvalid: Boolean = false,
) : PushDeliveryException(message, deviceTokenIsInvalid, cause)
