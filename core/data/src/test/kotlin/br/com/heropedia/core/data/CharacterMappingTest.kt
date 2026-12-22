package br.com.heropedia.core.data

import br.com.heropedia.core.data.remote.CharacterDto
import br.com.heropedia.core.data.remote.toModel
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.famousIds
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterMappingTest {
    @Test
    fun `valores vazios da base viram nulo`() {
        val dto = Json.decodeFromString<CharacterDto>(
            """{"id":1,"name":"X","appearance":{"race":"null","height":["-","0 cm"],"weight":["200 lb","90 kg"]},
               "biography":{"fullName":"","aliases":["-"],"placeOfBirth":"-","alignment":"bad"},
               "images":{"sm":"s","md":"m","lg":"l"}}""",
        )
        val model = dto.toModel()
        assertNull(model.fullName)
        assertNull(model.placeOfBirth)
        assertNull(model.race)
        assertNull(model.height)
        assertEquals("90 kg", model.weight)
        assertEquals(emptyList<String>(), model.aliases)
        assertEquals(Alignment.VILLAIN, model.alignment)
        assertEquals("l", model.imageUrl)
    }

    private val magneto = Json.decodeFromString<CharacterDto>(
        """{"id":423,"name":"Magneto","work":{"occupation":"Conqueror","base":"unknown"},
           "images":{"sm":"s","md":"m","lg":"l"}}""",
    )

    @Test
    fun `sem ficha em portugues fica o original`() {
        assertEquals("Conqueror", magneto.toModel().occupation)
        assertNull(magneto.toModel().biography)
    }

    @Test
    fun `ficha em portugues vale por inteiro`() {
        val sheet = PortugueseSheet(
            brazilianName = "Magneto",
            occupation = "Conquistador",
            bio = PortugueseSheet.Bio("Vilão dos X-Men.", "https://pt.wikipedia.org/wiki/Magneto"),
        )
        val model = magneto.toModel(sheet)
        assertEquals("Conquistador", model.occupation)
        assertNull("valor descartado na tradução não volta em inglês", model.base)
        assertNull("nome igual ao original não se repete", model.brazilianName)
        assertEquals("Vilão dos X-Men.", model.biography?.text)
    }

    /** Confere o arquivo que vai no app: todo mundo tem ficha e todo resumo aponta para a fonte. */
    @Test
    fun `arquivo de fichas esta completo`() = runTest {
        val json = Json { ignoreUnknownKeys = false }
        val sheets = PortugueseSheets(json, Dispatchers.Unconfined) { File("src/main/assets/fichas-pt.json").inputStream() }.load()
        assertEquals(563, sheets.size)
        val summaries = sheets.values.mapNotNull { it.bio }
        assertTrue(summaries.size > 250)
        assertTrue(summaries.all { it.url.startsWith("https://pt.wikipedia.org/wiki/") && it.text.length > 40 })
        assertEquals("Coringa", sheets.getValue(370).brazilianName)
        assertTrue(famousIds.all { sheets.getValue(it).bio != null })
    }
}
