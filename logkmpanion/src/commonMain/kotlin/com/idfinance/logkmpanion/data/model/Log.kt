package com.idfinance.logkmpanion.data.model

import com.idfinance.logkmpanion.domain.LogType
import com.idfinance.logkmpanion.domain.level
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

internal class Log() : RealmObject {
    @PrimaryKey
    var _id = ObjectId()
    var tag: String = ""
    var message: String = ""
    var isError: Boolean = false
    var levelName: String = ""
    var time: Long = 0

    constructor(
        tag: String = "",
        message: String = "",
        type: LogType = LogType.DEBUG,
        time: Long = 0
    ) : this() {
        this.tag = tag
        this.message = message
        this.isError = type == LogType.ERROR
        this.levelName = type.level.name
        this.time = time
    }
}

/** Records saved before levels were introduced have no [Log.levelName], only the error flag. */
internal val Log.level: LogType
    get() = LogType.entries.firstOrNull { it.name == levelName }
        ?: if (isError) LogType.ERROR else LogType.DEBUG
