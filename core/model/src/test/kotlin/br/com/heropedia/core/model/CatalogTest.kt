package br.com.heropedia.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    private fun character(id: Int, name: String, full: String? = null, alignment: Alignment = Alignment.HERO, vararg aliases: String) =
        Character(id, name, full, alignment, null, PowerStats(emptyMap()), "", "", aliases = aliases.toList())

    private val all = listOf(
        character(1, "Superior Spider-Man", "Otto Octavius"),
        character(620, "Spider-Man", "Peter Parker", Alignment.HERO, "Webhead"),
        character(70, "Batman", "Bruce Wayne"),
        character(370, "Joker", "Jack Napier", Alignment.VILLAIN),
    )

    @Test
    fun `ignora hifen e poe o nome exato primeiro`() =
        assertEquals(listOf(620, 1), all.search("spider man").map { it.id })

    @Test
    fun `acha por nome civil e apelido`() {
        assertEquals(listOf(70), all.search("bruce").map { it.id })
        assertEquals(listOf(620), all.search("WEBHEAD").map { it.id })
    }

    @Test
    fun `acha pelo nome brasileiro, com ou sem acento`() {
        val storm = character(638, "Storm").copy(brazilianName = "Tempestade")
        val panther = character(106, "Black Panther").copy(brazilianName = "Pantera Negra")
        val captain = character(149, "Captain America").copy(brazilianName = "Capitão América")
        val pool = all + storm + panther + captain
        assertEquals(listOf(638), pool.search("tempestade").map { it.id })
        assertEquals(listOf(149), pool.search("capitao america").map { it.id })
        assertEquals(listOf(149), pool.search("Capitão").map { it.id })
        assertEquals(listOf(106), pool.search("negra").map { it.id })
    }

    @Test
    fun `combina com o lado`() {
        assertEquals(listOf(370), all.search("", Alignment.VILLAIN).map { it.id })
        assertTrue(all.search("batman", Alignment.VILLAIN).isEmpty())
    }

    @Test
    fun `so simbolos nao devolve todo mundo`() = assertTrue(all.search("--").isEmpty())

    @Test
    fun `destaque e estavel no dia e muda no outro`() {
        assertEquals(all.featuredOn(100), all.featuredOn(100))
        assertNotEquals(all.featuredOn(100), all.featuredOn(101))
        assertNull(emptyList<Character>().featuredOn(1))
    }
}
