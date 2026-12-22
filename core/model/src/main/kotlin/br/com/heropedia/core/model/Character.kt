package br.com.heropedia.core.model

enum class Alignment { HERO, VILLAIN, NEUTRAL }

enum class Attribute { INTELLIGENCE, STRENGTH, SPEED, DURABILITY, POWER, COMBAT }

data class PowerStats(val values: Map<Attribute, Int>) {
    operator fun get(attribute: Attribute): Int = values[attribute] ?: 0
    val total: Int get() = Attribute.entries.sumOf { this[it] }
}

/** Resumo em português, com o endereço do artigo de onde veio. */
data class Biography(val text: String, val sourceUrl: String)

data class Character(
    val id: Int,
    val name: String,
    val fullName: String?,
    val alignment: Alignment,
    val publisher: String?,
    val stats: PowerStats,
    val thumbnailUrl: String,
    val imageUrl: String,
    val aliases: List<String> = emptyList(),
    val placeOfBirth: String? = null,
    val firstAppearance: String? = null,
    val gender: String? = null,
    val race: String? = null,
    val height: String? = null,
    val weight: String? = null,
    val eyeColor: String? = null,
    val hairColor: String? = null,
    val occupation: String? = null,
    val base: String? = null,
    val affiliation: String? = null,
    /** Nome usado no Brasil, só quando é diferente do original. */
    val brazilianName: String? = null,
    val biography: Biography? = null,
)
