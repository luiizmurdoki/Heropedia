package br.com.heropedia.core.data

import java.io.InputStream
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Uma ficha traduzida. O arquivo é gerado por tools/fichas/traduzir.py. */
@Serializable
data class PortugueseSheet(
    val brazilianName: String? = null,
    val occupation: String? = null,
    val base: String? = null,
    val affiliation: String? = null,
    val placeOfBirth: String? = null,
    val race: String? = null,
    val firstAppearance: String? = null,
    val bio: Bio? = null,
) {
    @Serializable
    data class Bio(val text: String, val url: String)
}

/** Fichas em português que vão dentro do app, por id do personagem. */
class PortugueseSheets(
    private val json: Json,
    private val io: CoroutineDispatcher,
    private val open: () -> InputStream,
) {
    suspend fun load(): Map<Int, PortugueseSheet> = withContext(io) {
        json.decodeFromString(open().bufferedReader().use { it.readText() })
    }
}
