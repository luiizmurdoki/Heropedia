package br.com.heropedia.core.model

enum class WorkType { FILM, SERIES, GAME, COMIC }

/** Obra em que o personagem aparece. [id] é o identificador no Wikidata. */
data class Work(
    val id: String,
    val type: WorkType,
    val title: String,
    val year: Int?,
    val posterUrl: String? = null,
    val rating: Double? = null,
    val synopsis: String? = null,
)
