package br.com.heropedia.core.data

import br.com.heropedia.core.data.remote.PosterApi
import br.com.heropedia.core.data.remote.PosterRequest
import br.com.heropedia.core.data.remote.PosterResponse
import br.com.heropedia.core.data.remote.WikidataApi
import br.com.heropedia.core.data.remote.WorkRef
import br.com.heropedia.core.data.remote.candidatesQuery
import br.com.heropedia.core.data.remote.pickEntities
import br.com.heropedia.core.data.remote.toCandidates
import br.com.heropedia.core.data.remote.toWorks
import br.com.heropedia.core.data.remote.worksQuery
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Work
import br.com.heropedia.core.model.WorkType
import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import retrofit2.HttpException

interface WorksRepository {
    suspend fun worksOf(character: Character): List<Work>
}

class DefaultWorksRepository(
    private val wikidata: WikidataApi,
    private val posters: PosterApi?,
    private val cache: JsonFileCache,
) : WorksRepository {

    override suspend fun worksOf(character: Character): List<Work> {
        val refs = references(character)
        val art = art(character.id, refs)
        return refs.map { ref ->
            val poster = when (ref.type) {
                WorkType.FILM -> art.films[ref.tmdbId]
                WorkType.SERIES -> art.series[ref.tmdbId]
                WorkType.GAME -> art.games[ref.igdbSlug]
                WorkType.COMIC -> null
            }
            Work(ref.id, ref.type, ref.title, ref.year, poster?.poster, poster?.rating, poster?.synopsis)
        }
    }

    private suspend fun references(character: Character): List<WorkRef> {
        val key = "works-v1-${character.id}"
        val serializer = ListSerializer(WorkRef.serializer())
        cache.read(key, serializer, MAX_AGE_MS)?.let { return it }
        return try {
            val candidates = wikidata.query(candidatesQuery(character.name, character.fullName)).toCandidates()
            val entities = pickEntities(candidates, character.name, character.fullName)
            val works = if (entities.isEmpty()) emptyList() else wikidata.query(worksQuery(entities)).toWorks()
            works.also { cache.write(key, serializer, it) }
        } catch (error: IOException) {
            cache.read(key, serializer) ?: throw error
        } catch (error: HttpException) {
            cache.read(key, serializer) ?: throw error
        }
    }

    /** Pôster é enfeite: se o servidor falhar, a trilha aparece sem ele. */
    private suspend fun art(characterId: Int, refs: List<WorkRef>): PosterResponse {
        val api = posters ?: return PosterResponse()
        val key = "posters-v1-$characterId"
        cache.read(key, PosterResponse.serializer(), MAX_AGE_MS)?.let { return it }
        fun ids(type: WorkType, id: (WorkRef) -> String?) = refs.filter { it.type == type }.mapNotNull(id)
        val request = PosterRequest(
            films = ids(WorkType.FILM) { it.tmdbId },
            series = ids(WorkType.SERIES) { it.tmdbId },
            games = ids(WorkType.GAME) { it.igdbSlug },
        )
        if (request.films.isEmpty() && request.series.isEmpty() && request.games.isEmpty()) return PosterResponse()
        return try {
            api.posters(request).also { cache.write(key, PosterResponse.serializer(), it) }
        } catch (_: IOException) {
            PosterResponse()
        } catch (_: HttpException) {
            PosterResponse()
        } catch (_: SerializationException) {
            PosterResponse()
        }
    }

    private companion object {
        const val MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000
    }
}
