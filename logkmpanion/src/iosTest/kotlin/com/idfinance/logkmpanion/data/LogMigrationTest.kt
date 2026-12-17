package com.idfinance.logkmpanion.data

import com.idfinance.logkmpanion.data.model.Log
import com.idfinance.logkmpanion.data.model.level
import com.idfinance.logkmpanion.domain.LogType
import com.idfinance.logkmpanion.realmConfiguration
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PersistedName
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.Test
import kotlin.test.assertEquals

/** The `Log` table as it was before levels. */
@PersistedName("Log")
internal class LogWithoutLevel : RealmObject {
    @PrimaryKey
    var _id = ObjectId()
    var tag: String = ""
    var message: String = ""
    var isError: Boolean = false
    var time: Long = 0
}

class LogMigrationTest {

    private val directory = NSTemporaryDirectory() + NSUUID().UUIDString

    @Test
    fun logsSavedBeforeLevels_openWithALevelAfterTheUpdate() {
        for (oldVersion in 0L..1L) {
            val name = "v$oldVersion.realm"
            val old = RealmConfiguration.Builder(setOf(LogWithoutLevel::class))
                .directory(directory)
                .name(name)
                .schemaVersion(oldVersion)
                .build()
            with(Realm.open(old)) {
                writeBlocking {
                    copyToRealm(LogWithoutLevel().apply { message = "failed"; isError = true })
                    copyToRealm(LogWithoutLevel().apply { message = "started" })
                }
                close()
            }

            val realm = Realm.open(realmConfiguration().directory(directory).name(name).build())
            val levels = realm.query<Log>().find().associate { it.message to it.level }
            realm.close()

            assertEquals(mapOf("failed" to LogType.ERROR, "started" to LogType.DEBUG), levels)
        }
    }
}
