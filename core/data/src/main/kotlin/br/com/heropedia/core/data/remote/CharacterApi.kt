package br.com.heropedia.core.data.remote

import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Attribute
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.PowerStats
import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Base estática de personagens: https://github.com/akabab/superhero-api */
interface CharacterApi {
    @GET("all.json")
    suspend fun all(): List<CharacterDto>
}

@Serializable
data class CharacterDto(
    val id: Int,
    val name: String,
    val powerstats: StatsDto = StatsDto(),
    val appearance: AppearanceDto = AppearanceDto(),
    val biography: BiographyDto = BiographyDto(),
    val work: WorkDto = WorkDto(),
    val connections: ConnectionsDto = ConnectionsDto(),
    val images: ImagesDto,
)

@Serializable
data class StatsDto(
    val intelligence: Int? = null,
    val strength: Int? = null,
    val speed: Int? = null,
    val durability: Int? = null,
    val power: Int? = null,
    val combat: Int? = null,
)

@Serializable
data class AppearanceDto(
    val gender: String? = null,
    val race: String? = null,
    val height: List<String> = emptyList(),
    val weight: List<String> = emptyList(),
    val eyeColor: String? = null,
    val hairColor: String? = null,
)

@Serializable
data class BiographyDto(
    val fullName: String? = null,
    val aliases: List<String> = emptyList(),
    val placeOfBirth: String? = null,
    val firstAppearance: String? = null,
    val publisher: String? = null,
    val alignment: String? = null,
)

@Serializable
data class WorkDto(val occupation: String? = null, val base: String? = null)

@Serializable
data class ConnectionsDto(val groupAffiliation: String? = null)

@Serializable
data class ImagesDto(val sm: String, val md: String, val lg: String)

/** A base usa "-", "null" e zeros para dizer "não sei". */
private fun String?.known(): String? =
    this?.trim()?.takeUnless { it.isEmpty() || it == "-" || it == "null" }

/** Alturas e pesos vêm como [imperial, métrico]; "0 cm" e "0 kg" significam desconhecido. */
private fun List<String>.metric(): String? =
    getOrNull(1).known()?.takeUnless { it.startsWith("0 ") }

fun CharacterDto.toModel() = Character(
    id = id,
    name = name,
    fullName = biography.fullName.known(),
    alignment = when (biography.alignment) {
        "good" -> Alignment.HERO
        "bad" -> Alignment.VILLAIN
        else -> Alignment.NEUTRAL
    },
    publisher = biography.publisher.known(),
    stats = PowerStats(
        mapOf(
            Attribute.INTELLIGENCE to (powerstats.intelligence ?: 0),
            Attribute.STRENGTH to (powerstats.strength ?: 0),
            Attribute.SPEED to (powerstats.speed ?: 0),
            Attribute.DURABILITY to (powerstats.durability ?: 0),
            Attribute.POWER to (powerstats.power ?: 0),
            Attribute.COMBAT to (powerstats.combat ?: 0),
        ),
    ),
    thumbnailUrl = images.md,
    imageUrl = images.lg,
    aliases = biography.aliases.mapNotNull { it.known() },
    placeOfBirth = biography.placeOfBirth.known(),
    firstAppearance = biography.firstAppearance.known(),
    gender = appearance.gender.known(),
    race = appearance.race.known(),
    height = appearance.height.metric(),
    weight = appearance.weight.metric(),
    eyeColor = appearance.eyeColor.known(),
    hairColor = appearance.hairColor.known(),
    occupation = work.occupation.known(),
    base = work.base.known(),
    affiliation = connections.groupAffiliation.known(),
)
