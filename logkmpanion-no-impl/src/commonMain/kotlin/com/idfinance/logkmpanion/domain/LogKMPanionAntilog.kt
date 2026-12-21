package com.idfinance.logkmpanion.domain

import io.github.aakira.napier.Antilog
import io.github.aakira.napier.LogLevel

/** Does nothing: logs are not collected in this artifact. */
class LogKMPanionAntilog : Antilog() {
    override fun performLog(priority: LogLevel, tag: String?, throwable: Throwable?, message: String?) {
    }
}
