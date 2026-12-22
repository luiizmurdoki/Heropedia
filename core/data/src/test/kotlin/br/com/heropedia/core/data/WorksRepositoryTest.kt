package br.com.heropedia.core.data

import br.com.heropedia.core.data.remote.PosterApi
import br.com.heropedia.core.data.remote.PosterDto
import br.com.heropedia.core.data.remote.PosterRequest
import br.com.heropedia.core.data.remote.PosterResponse
import br.com.heropedia.core.data.remote.SparqlResponse
import br.com.heropedia.core.data.remote.WikidataApi
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.PowerStats
import br.com.heropedia.core.model.WorkType
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WorksRepositoryTest {
    @get:Rule val folder = TemporaryFolder()
    private val json = Json { ignoreUnknownKeys = true }
    private var clock = 0L
    private val batman = Character(
        70, "Batman", "Bruce Wayne", Alignment.HERO, "DC Comics", PowerStats(emptyMap()), "", "",
    )

    private inner class FakeWikidata : WikidataApi {
        var calls = 0
        var offline = false
        override suspend fun query(sparql: String): SparqlResponse {
            calls++
            if (offline) throw IOException("sem rede")
            val file = if ("EntitySearch" in sparql) "candidates_batman.json" else "works_batman.json"
            return json.decodeFromString(javaClass.getResource("/$file")!!.readText())
        }
    }

    private fun cache() = JsonFileCache(folder.root, json, Dispatchers.Unconfined) {
        System.currentTimeMillis() + clock
    }

    @Test
    fun `segunda leitura vem do cache`() = runTest {
        val wikidata = FakeWikidata()
        val repository = DefaultWorksRepository(wikidata, null, cache())
        val first = repository.worksOf(batman)
        assertEquals(first, repository.worksOf(batman))
        assertEquals(2, wikidata.calls)
        assertTrue(first.isNotEmpty())
    }

    @Test
    fun `sem rede usa cache vencido`() = runTest {
        val wikidata = FakeWikidata()
        val repository = DefaultWorksRepository(wikidata, null, cache())
        val fresh = repository.worksOf(batman)
        clock = 60L * 24 * 60 * 60 * 1000
        wikidata.offline = true
        assertEquals(fresh, repository.worksOf(batman))
    }

    @Test
    fun `sem rede e sem cache avisa o erro`() = runTest {
        val repository = DefaultWorksRepository(FakeWikidata().apply { offline = true }, null, cache())
        try {
            repository.worksOf(batman)
            fail("deveria falhar")
        } catch (_: IOException) {
        }
    }

    @Test
    fun `servidor preenche o poster e sua queda nao derruba a trilha`() = runTest {
        val withArt = object : PosterApi {
            override suspend fun posters(request: PosterRequest) =
                PosterResponse(films = request.films.associateWith { PosterDto("https://img/$it.jpg", 7.5, "Sinopse") })
        }
        val works = DefaultWorksRepository(FakeWikidata(), withArt, cache()).worksOf(batman)
        assertTrue(works.filter { it.type == WorkType.FILM }.all { it.posterUrl != null })

        folder.root.listFiles()!!.forEach { it.delete() }
        val broken = object : PosterApi {
            override suspend fun posters(request: PosterRequest): PosterResponse = throw IOException("caiu")
        }
        val plain = DefaultWorksRepository(FakeWikidata(), broken, cache()).worksOf(batman)
        assertEquals(works.size, plain.size)
        assertNull(plain.first().posterUrl)
    }
}
