package br.com.heropedia.core.data

import br.com.heropedia.core.data.remote.CharacterApi
import br.com.heropedia.core.data.remote.CharacterDto
import br.com.heropedia.core.data.remote.toModel
import br.com.heropedia.core.model.Character
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.builtins.ListSerializer

interface CharacterRepository {
    suspend fun all(): List<Character>
    suspend fun byId(id: Int): Character? = all().firstOrNull { it.id == id }
}

@Singleton
class DefaultCharacterRepository @Inject constructor(
    private val api: CharacterApi,
    private val cache: JsonFileCache,
    private val sheets: PortugueseSheets,
) : CharacterRepository {
    private val mutex = Mutex()
    private var memory: List<Character>? = null

    /** A versão da base é fixa na URL, então o que foi baixado uma vez não vence. */
    override suspend fun all(): List<Character> = mutex.withLock {
        memory ?: load().also { memory = it }
    }

    private suspend fun load(): List<Character> {
        val serializer = ListSerializer(CharacterDto.serializer())
        val dtos = cache.read(KEY, serializer)
            ?: api.all().also { cache.write(KEY, serializer, it) }
        val portuguese = sheets.load()
        return dtos.map { it.toModel(portuguese[it.id]) }
    }

    private companion object {
        const val KEY = "characters-0.3.0"
    }
}
