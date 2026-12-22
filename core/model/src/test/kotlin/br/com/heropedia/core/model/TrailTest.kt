package br.com.heropedia.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class TrailTest {
    private val film89 = Work("f89", WorkType.FILM, "Filme", 1989)
    private val comic40 = Work("c40", WorkType.COMIC, "HQ", 1940)
    private val game09 = Work("g09", WorkType.GAME, "Jogo", 2009)
    private val undated = Work("x", WorkType.FILM, "Sem data", null)
    private val works = listOf(game09, undated, film89, comic40)

    @Test
    fun `ordena por ano e deixa sem data no fim`() {
        assertEquals(listOf(1940, 1989, 2009, null), buildTrail(works, emptySet()).years.map { it.year })
    }

    @Test
    fun `sem nada marcado aponta por onde comecar`() {
        val trail = buildTrail(works, emptySet())
        assertEquals("c40", trail.nextId)
        assertFalse(trail.started)
    }

    @Test
    fun `parada atual vem depois da ultima marcada, mesmo com lacuna atras`() {
        val trail = buildTrail(works, setOf("f89"))
        assertEquals("g09", trail.nextId)
        assertEquals(1, trail.doneCount)
    }

    @Test
    fun `terminando o fim volta para a lacuna`() {
        assertEquals("c40", buildTrail(works, setOf("f89", "g09", "x")).nextId)
    }

    @Test
    fun `trilha completa nao tem proxima parada`() {
        assertNull(buildTrail(works, works.map { it.id }.toSet()).nextId)
    }

    @Test
    fun `filtro conta so o tipo escolhido`() {
        val trail = buildTrail(works, setOf("c40"), WorkType.FILM)
        assertEquals(2, trail.total)
        assertEquals(0, trail.doneCount)
        assertEquals("f89", trail.nextId)
    }
}
