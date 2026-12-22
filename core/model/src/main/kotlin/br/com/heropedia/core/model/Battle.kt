package br.com.heropedia.core.model

import kotlin.math.abs

/** Resultado do duelo. [winnerId] nulo é empate; [decisive] é o atributo que mais pesou. */
data class BattleResult(
    val winnerId: Int?,
    val leftWins: Int,
    val rightWins: Int,
    val decisive: Attribute?,
)

/** Vence quem ganha mais atributos. No empate, decide a soma dos atributos. */
fun battle(left: Character, right: Character): BattleResult {
    fun diff(attribute: Attribute) = left.stats[attribute] - right.stats[attribute]
    val leftWins = Attribute.entries.count { diff(it) > 0 }
    val rightWins = Attribute.entries.count { diff(it) < 0 }
    val score = (leftWins - rightWins).takeIf { it != 0 } ?: (left.stats.total - right.stats.total)
    val winner = when {
        score > 0 -> left
        score < 0 -> right
        else -> null
    }
    val decisive = winner?.let {
        val sign = if (winner === left) 1 else -1
        Attribute.entries.filter { diff(it) * sign > 0 }.maxByOrNull { abs(diff(it)) }
    }
    return BattleResult(winner?.id, leftWins, rightWins, decisive)
}
