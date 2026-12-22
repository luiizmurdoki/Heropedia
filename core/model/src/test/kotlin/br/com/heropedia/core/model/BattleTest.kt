package br.com.heropedia.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BattleTest {
    private fun fighter(id: Int, vararg stats: Int) = Character(
        id = id, name = "P$id", fullName = null, alignment = Alignment.HERO, publisher = null,
        stats = PowerStats(Attribute.entries.zip(stats.toList()).toMap()), thumbnailUrl = "", imageUrl = "",
    )

    @Test
    fun `vence quem ganha mais atributos mesmo com soma menor`() {
        val left = fighter(1, 60, 60, 60, 60, 10, 10)
        val right = fighter(2, 50, 50, 50, 50, 100, 100)
        val result = battle(left, right)
        assertEquals(1, result.winnerId)
        assertEquals(4, result.leftWins)
        assertEquals(2, result.rightWins)
    }

    @Test
    fun `atributo decisivo e o de maior vantagem do vencedor`() {
        val left = fighter(1, 50, 90, 55, 50, 50, 0)
        val right = fighter(2, 50, 50, 50, 50, 50, 100)
        assertEquals(Attribute.STRENGTH, battle(left, right).decisive)
        assertEquals(Attribute.STRENGTH, battle(right, left).decisive)
    }

    @Test
    fun `empate em atributos e decidido pela soma`() {
        val left = fighter(1, 100, 10, 50, 50, 50, 50)
        val right = fighter(2, 20, 20, 50, 50, 50, 50)
        assertEquals(1, battle(left, right).winnerId)
    }

    @Test
    fun `iguais empatam sem atributo decisivo`() {
        val result = battle(fighter(1, 50, 50, 50, 50, 50, 50), fighter(2, 50, 50, 50, 50, 50, 50))
        assertNull(result.winnerId)
        assertNull(result.decisive)
    }
}
