package com.fattetl3bt.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class GameType(val title: String, val minPlayers: Int, val maxPlayers: Int) {
    TARNEEB("طرنيب", 4, 4),
    KONAN("كونان", 2, 6),
    HANDE("هاند", 2, 5),
    SAUDI_HANDE("هاند سعودي", 2, 5),
    TRIX("تريكس", 4, 4),
    TRIX_PARTNERSHIP("تريكس شراكة", 4, 4),
    ESTE3MAR("استعمار", 2, 8),
    BALOT("بلوت", 4, 4),
    YAHOUDIYA("يهودية", 2, 8),
    TOUSH("طوش", 2, 8)
}

data class Player(val id: String = UUID.randomUUID().toString(), val name: String)

data class ScoreLine(
    val playerId: String,
    val tricks: Int = 0,
    val queens: Int = 0,
    val otherPoints: Int = 0
)

data class RoundRecord(val number: Int, val lines: List<ScoreLine>)

data class GameSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val type: GameType,
    val players: List<Player>,
    val rounds: List<RoundRecord> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    fun pointsFor(playerId: String): Int = rounds.sumOf { round ->
        round.lines.firstOrNull { it.playerId == playerId }?.otherPoints ?: 0
    }

    fun tricksFor(playerId: String): Int = rounds.sumOf { round ->
        round.lines.firstOrNull { it.playerId == playerId }?.tricks ?: 0
    }

    fun queensFor(playerId: String): Int = rounds.sumOf { round ->
        round.lines.firstOrNull { it.playerId == playerId }?.queens ?: 0
    }

    fun partnershipPoints(team: Int): Int = players.mapIndexed { index, player ->
        if (index % 2 == team) pointsFor(player.id) else 0
    }.sum()

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("title", title); put("type", type.name); put("createdAt", createdAt)
        put("players", JSONArray().apply {
            players.forEach { put(JSONObject().put("id", it.id).put("name", it.name)) }
        })
        put("rounds", JSONArray().apply {
            rounds.forEach { round ->
                put(JSONObject().put("number", round.number).put("lines", JSONArray().apply {
                    round.lines.forEach { line ->
                        put(JSONObject().put("playerId", line.playerId).put("tricks", line.tricks)
                            .put("queens", line.queens).put("otherPoints", line.otherPoints))
                    }
                }))
            }
        })
    }

    companion object {
        fun fromJson(o: JSONObject): GameSession {
            val pj = o.getJSONArray("players")
            val players = (0 until pj.length()).map {
                val p = pj.getJSONObject(it); Player(p.getString("id"), p.getString("name"))
            }
            val rj = o.optJSONArray("rounds") ?: JSONArray()
            val rounds = (0 until rj.length()).map { i ->
                val r = rj.getJSONObject(i); val lj = r.optJSONArray("lines") ?: JSONArray()
                RoundRecord(r.getInt("number"), (0 until lj.length()).map { j ->
                    val l = lj.getJSONObject(j)
                    ScoreLine(l.getString("playerId"), l.optInt("tricks"), l.optInt("queens"), l.optInt("otherPoints"))
                })
            }
            return GameSession(o.getString("id"), o.getString("title"),
                GameType.valueOf(o.getString("type")), players, rounds, o.optLong("createdAt"))
        }
    }
}
