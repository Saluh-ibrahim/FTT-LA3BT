package com.fattetl3bt.app.logic

import com.fattetl3bt.app.data.GameSession
import com.fattetl3bt.app.data.GameType

/**
 * محرك التسجيل العام.
 * لا نفرض معادلة واحدة على كل ألعاب الورق؛ نسجل اللطشات والبنات والنقاط
 * كلّاً على حدة، ويمكن إدخال نقاط اللعبة كما تُحسب على طاولتكم.
 * تُضاف معادلات كل نسخة لعبة بعد اعتماد قواعدها الدقيقة.
 */
object ScoreEngine {
    fun totalPoints(session: GameSession, playerId: String): Int = session.pointsFor(playerId)
    fun totalTricks(session: GameSession, playerId: String): Int = session.tricksFor(playerId)
    fun totalQueens(session: GameSession, playerId: String): Int = session.queensFor(playerId)

    fun partnershipTotals(session: GameSession): Pair<Int, Int> {
        require(session.type == GameType.TRIX_PARTNERSHIP)
        return session.partnershipPoints(0) to session.partnershipPoints(1)
    }
}
