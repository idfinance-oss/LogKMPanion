package com.idfinance.logkmpanion.domain

/** Does nothing: logs are not collected in this artifact. */
fun addToLogKMPanion(type: LogType, tag: String, message: String) {
}

/** Level of a log line, from the least to the most severe. */
enum class LogType {
    /** Treated as [DEBUG]. Kept so that existing callers still compile. */
    @Deprecated("Pass the real level of the line", ReplaceWith("LogType.DEBUG"))
    DEFAULT,
    VERBOSE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
}
