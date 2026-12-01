package com.thept.app.data.local

import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.time.Instant

/** Emits a versioned, portable JSON snapshot of user-owned Room records. */
object LocalDataExporter {
    private val userTables = listOf("user_profile", "weight_entries", "food_entries", "exercise_entries")

    fun write(database: ThePTDatabase, output: OutputStream) {
        val snapshot = JSONObject()
            .put("format", "thept-local-data")
            .put("format_version", 1)
            .put("database_version", database.openHelper.readableDatabase.version)
            .put("exported_at", Instant.now().toString())
        val data = JSONObject()
        val sqlite = database.openHelper.readableDatabase
        userTables.forEach { table ->
            val rows = JSONArray()
            sqlite.query("SELECT * FROM `$table` ORDER BY rowid").use { cursor ->
                while (cursor.moveToNext()) rows.put(cursor.toJsonObject())
            }
            data.put(table, rows)
        }
        snapshot.put("data", data)
        OutputStreamWriter(output, Charsets.UTF_8).buffered().use { writer ->
            writer.write(snapshot.toString(2))
        }
    }

}
