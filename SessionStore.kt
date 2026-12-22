package com.fattetl3bt.app.data

import android.content.Context
import org.json.JSONArray

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("fattet_l3bt_store", Context.MODE_PRIVATE)

    fun load(): List<GameSession> = runCatching {
        val array = JSONArray(prefs.getString("sessions", "[]"))
        (0 until array.length()).map { GameSession.fromJson(array.getJSONObject(it)) }
    }.getOrDefault(emptyList())

    fun saveAll(sessions: List<GameSession>) {
        val array = JSONArray()
        sessions.forEach { array.put(it.toJson()) }
        prefs.edit().putString("sessions", array.toString()).apply()
    }
}
