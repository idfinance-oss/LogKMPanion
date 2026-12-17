package com.idfinance.logkmpanion.domain

/** The levels a user can choose from: every [LogType] except the deprecated `DEFAULT`. */
internal val logLevels: List<LogType> = LogType.entries.filter { it == it.level }

/** The type itself, or [LogType.DEBUG] for the deprecated `DEFAULT`. */
@Suppress("DEPRECATION")
internal val LogType.level: LogType
    get() = if (this == LogType.DEFAULT) LogType.DEBUG else this
