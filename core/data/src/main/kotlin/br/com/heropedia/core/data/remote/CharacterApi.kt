package br.com.heropedia.core.data.remote

import br.com.heropedia.core.data.PortugueseSheet
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Attribute
import br.com.heropedia.core.model.Biography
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

/**
 * Com ficha em português, ela vale por inteiro: um campo ausente nela é um valor da base
 * que foi descartado na tradução, e não um motivo para voltar ao inglês.
 */
fun CharacterDto.toModel(sheet: PortugueseSheet? = null) = Character(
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
    placeOfBirth = if (sheet != null) sheet.placeOfBirth else biography.placeOfBirth.known(),
    firstAppearance = if (sheet != null) sheet.firstAppearance else biography.firstAppearance.known(),
    gender = appearance.gender.known(),
    race = if (sheet != null) sheet.race else appearance.race.known(),
    height = appearance.height.metric(),
    weight = appearance.weight.metric(),
    eyeColor = appearance.eyeColor.known(),
    hairColor = appearance.hairColor.known(),
    occupation = if (sheet != null) sheet.occupation else work.occupation.known(),
    base = if (sheet != null) sheet.base else work.base.known(),
    affiliation = if (sheet != null) sheet.affiliation else connections.groupAffiliation.known(),
    brazilianName = sheet?.brazilianName?.takeIf { it != name },
    biography = sheet?.bio?.let { Biography(it.text, it.url) },
)
