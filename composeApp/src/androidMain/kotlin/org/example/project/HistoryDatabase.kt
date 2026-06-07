package org.example.project

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class OpeningLog(
    val id: Long,
    val boxId: Int,
    val userId: String,
    val timestamp: Long,
    val status: String
)

data class Stats(
    val total: Int,
    val successful: Int,
    val lastLog: OpeningLog?,
    val mostUsedBoxId: Int?
)

class OpeningLogRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("opening_history", Context.MODE_PRIVATE)
    private val KEY = "logs"

    // ── Branje vseh logov iz SharedPreferences ───────────────────────────────

    fun getAllLogsSync(): List<OpeningLog> {
        val jsonString = prefs.getString(KEY, "[]") ?: "[]"
        val array = JSONArray(jsonString)
        val list = mutableListOf<OpeningLog>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                OpeningLog(
                    id        = obj.getLong("id"),
                    boxId     = obj.getInt("boxId"),
                    userId    = obj.getString("userId"),
                    timestamp = obj.getLong("timestamp"),
                    status    = obj.getString("status")
                )
            )
        }
        return list.sortedByDescending { it.timestamp }
    }

    // ── Shranjevanje novega loga ─────────────────────────────────────────────

    fun saveLog(boxId: Int, userId: String, status: String) {
        val existing = getAllLogsSync()
        val newLog = OpeningLog(
            id        = System.currentTimeMillis(),
            boxId     = boxId,
            userId    = userId,
            timestamp = System.currentTimeMillis(),
            status    = status
        )
        val updated = listOf(newLog) + existing

        val array = JSONArray()
        updated.forEach { log ->
            val obj = JSONObject().apply {
                put("id",        log.id)
                put("boxId",     log.boxId)
                put("userId",    log.userId)
                put("timestamp", log.timestamp)
                put("status",    log.status)
            }
            array.put(obj)
        }

        prefs.edit().putString(KEY, array.toString()).apply()
    }

    // ── Statistika ───────────────────────────────────────────────────────────

    fun getStats(): Stats {
        val logs = getAllLogsSync()
        val successful = logs.count { it.status == "uspesno" }
        val mostUsed = logs.groupBy { it.boxId }
            .maxByOrNull { it.value.size }?.key

        return Stats(
            total        = logs.size,
            successful   = successful,
            lastLog      = logs.firstOrNull(),
            mostUsedBoxId = mostUsed
        )
    }

    // ── Brisanje vseh logov ──────────────────────────────────────────────────

    fun deleteAll() {
        prefs.edit().putString(KEY, "[]").apply()
    }
}