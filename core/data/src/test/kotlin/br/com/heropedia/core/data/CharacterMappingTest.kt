package br.com.heropedia.core.data

import br.com.heropedia.core.data.remote.CharacterDto
import br.com.heropedia.core.data.remote.toModel
import br.com.heropedia.core.model.Alignment
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
