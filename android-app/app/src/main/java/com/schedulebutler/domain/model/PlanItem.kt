package com.schedulebutler.domain.model

import org.json.JSONArray
import org.json.JSONObject

data class PlanItem(
    val title: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationMinutes: Int,
    val manual: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("title", title)
        put("startTimeMillis", startTimeMillis)
        put("endTimeMillis", endTimeMillis)
        put("durationMinutes", durationMinutes)
        put("manual", manual)
    }

    companion object {
        fun fromJson(json: JSONObject): PlanItem = PlanItem(
            title = json.getString("title"),
            startTimeMillis = json.getLong("startTimeMillis"),
            endTimeMillis = json.getLong("endTimeMillis"),
            durationMinutes = json.getInt("durationMinutes"),
            manual = json.optBoolean("manual", false)
        )

        fun listToJson(items: List<PlanItem>): String {
            val array = JSONArray()
            items.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun listFromJson(raw: String): List<PlanItem> {
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            return buildList {
                for (i in 0 until array.length()) {
                    add(fromJson(array.getJSONObject(i)))
                }
            }
        }
    }
}
