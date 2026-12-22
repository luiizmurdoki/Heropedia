package br.com.heropedia.core.data

import br.com.heropedia.core.data.remote.Candidate
import br.com.heropedia.core.data.remote.SparqlResponse
import br.com.heropedia.core.data.remote.candidatesQuery
import br.com.heropedia.core.data.remote.pickEntities
import br.com.heropedia.core.data.remote.toCandidates
import br.com.heropedia.core.data.remote.toWorks
import br.com.heropedia.core.model.WorkType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** As respostas em resources/ foram gravadas do Wikidata de verdade. */
class WikidataMappingTest {
    private val json = Json { ignoreUnknownKeys = true }
    private fun recorded(name: String) =
        json.decodeFromString<SparqlResponse>(javaClass.getResource("/$name")!!.readText())

    @Test
    fun `batman junta quadrinhos, animacao e games`() {
        val picked = pickEntities(recorded("candidates_batman.json").toCandidates(), "Batman", "Bruce Wayne")
        assertEquals("Q2695156", picked.first())
        assertTrue("DCAU", "Q64658410" in picked)
        assertTrue("Arkham", "Q10264700" in picked)
        assertEquals(picked.distinct(), picked)
    }

    @Test
    fun `thor da marvel ganha do deus nordico e traz o do cinema`() {
        val picked = pickEntities(recorded("candidates_thor.json").toCandidates(), "Thor", "Thor Odinson")
        assertEquals("Q717588", picked.first())
        assertTrue("MCU", "Q24046102" in picked)
        assertFalse("deus nórdico", "Q42952" in picked)
    }

    @Test
    fun `nome civil desempata codinome repetido`() {
        val barry = Candidate("Q1", "Barry Allen", listOf("Flash", "The Flash"), works = 22)
        val jay = Candidate("Q2", "Jay Garrick", listOf("The Flash"), works = 7)
        assertEquals(listOf("Q2"), pickEntities(listOf(barry, jay), "Flash", "Jay Garrick"))
    }

    @Test
    fun `sem candidato com obras nao inventa`() {
        val other = Candidate("Q9", "Outra pessoa", emptyList(), works = 50)
        val empty = Candidate("Q8", "Batman", emptyList(), works = 0)
        assertTrue(pickEntities(listOf(other, empty), "Batman", "Bruce Wayne").isEmpty())
    }

    @Test
    fun `classifica as obras e le o ano`() {
        val works = recorded("works_batman.json").toWorks()
        assertEquals(WorkType.entries.toSet(), works.map { it.type }.toSet())
        assertTrue(works.filter { it.type == WorkType.FILM }.all { it.tmdbId != null })
        assertTrue(works.mapNotNull { it.year }.all { it in 1930..2030 })
    }

    @Test
    fun `aspas no nome nao quebram a consulta`() {
        assertTrue("mwapi:search \"Edward \\\"Ned\\\" Leeds\"" in candidatesQuery("Edward \"Ned\" Leeds", null))
    }
}
