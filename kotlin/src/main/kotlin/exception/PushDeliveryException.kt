
abstract class PushDeliveryException(
    message: String,
    val deviceTokenIsInvalid: Boolean = false,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
