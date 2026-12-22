package br.com.heropedia.core.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

/** Servidor próprio (supabase/functions/posters), que guarda as chaves do TMDB e do IGDB. */
interface PosterApi {
    @POST("posters")
    suspend fun posters(@Body request: PosterRequest): PosterResponse
}

@Serializable
data class PosterRequest(val films: List<String>, val series: List<String>, val games: List<String>)

@Serializable
data class PosterResponse(
    val films: Map<String, PosterDto> = emptyMap(),
    val series: Map<String, PosterDto> = emptyMap(),
    val games: Map<String, PosterDto> = emptyMap(),
)

@Serializable
data class PosterDto(val poster: String? = null, val rating: Double? = null, val synopsis: String? = null)
