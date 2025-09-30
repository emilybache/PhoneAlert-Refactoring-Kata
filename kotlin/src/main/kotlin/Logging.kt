import java.util.UUID

class Logger {
    fun info(msg: String, args: Any?) {
        println(msg);
    }
    fun info(msg: String, arg1: Any?, arg2: Any?) {
        println(msg);
    }

    fun warn(msg: String, vararg args: Any?) {
        println(msg);
    }

    fun error(msg: String, vararg args: Any?) {
        println(msg);
    }
}

interface Logging {
    fun getLogger(): Logger
}
