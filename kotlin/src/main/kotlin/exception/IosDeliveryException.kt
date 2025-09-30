package exception

import PushDeliveryException

class IosDeliveryException(
    message: String,
    deviceTokenIsInvalid: Boolean = false,
    cause: Throwable? = null,
) : PushDeliveryException(message, deviceTokenIsInvalid, cause)