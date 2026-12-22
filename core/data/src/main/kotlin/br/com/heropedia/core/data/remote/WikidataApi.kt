package br.com.heropedia.core.data.remote

import br.com.heropedia.core.model.WorkType
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface WikidataApi {
    @Headers("Accept: application/sparql-results+json")
    @GET("sparql")
    suspend fun query(@Query("query") sparql: String): SparqlResponse
}

@Serializable
data class SparqlResponse(val results: SparqlResults)

@Serializable
data class SparqlResults(val bindings: List<Map<String, SparqlValue>>)

@Serializable
data class SparqlValue(val value: String)

private fun Map<String, SparqlValue>.text(key: String): String? = this[key]?.value?.takeIf { it.isNotBlank() }

internal data class Candidate(val id: String, val label: String, val aliases: List<String>, val works: Int)

@Serializable
internal data class WorkRef(
    val id: String,
    val type: WorkType,
    val title: String,
    val year: Int?,
    val tmdbId: String? = null,
    val igdbSlug: String? = null,
)

internal fun SparqlResponse.toCandidates(): List<Candidate> = results.bindings.mapNotNull { row ->
    Candidate(
        id = row.text("c")?.substringAfterLast('/') ?: return@mapNotNull null,
        label = row.text("label") ?: return@mapNotNull null,
        aliases = row.text("aliases")?.split('|').orEmpty(),
        works = row.text("n")?.toIntOrNull() ?: 0,
    )
}

internal fun SparqlResponse.toWorks(): List<WorkRef> = results.bindings.mapNotNull { row ->
    val film = row.text("film")
    val series = row.text("series")
    val game = row.text("game")
    WorkRef(
        id = row.text("w")?.substringAfterLast('/') ?: return@mapNotNull null,
        type = when {
            film != null -> WorkType.FILM
            series != null -> WorkType.SERIES
            game != null -> WorkType.GAME
            else -> WorkType.COMIC
        },
        title = row.text("title") ?: return@mapNotNull null,
        year = row.text("date")?.take(4)?.toIntOrNull(),
        tmdbId = film ?: series,
        igdbSlug = game,
    )
}

private fun normalize(name: String) = name.lowercase().removePrefix("the ").trim()

/**
 * Escolhe os registros do Wikidata que são este personagem.
 *
 * Quem combina com o codinome e com o nome civil ganha de quem combina com um só: assim
 * "Flash (Jay Garrick)" não vira Barry Allen. As outras versões do mesmo personagem
 * (cinema, animação, games) entram juntas, porque cada uma lista obras diferentes.
 */
internal fun pickEntities(candidates: List<Candidate>, name: String, fullName: String?): List<String> {
    val wanted = listOfNotNull(name, fullName).map(::normalize).distinct()
    fun score(candidate: Candidate): Int {
        val names = (candidate.aliases + candidate.label).map(::normalize).toSet()
        return wanted.count { it in names }
    }
    val matching = candidates
        .groupBy { it.id }
        .map { (_, same) -> same.first().copy(aliases = same.flatMap { it.aliases + it.label }) }
        .filter { it.works > 0 && score(it) > 0 }
        .sortedWith(compareByDescending<Candidate> { score(it) }.thenByDescending { it.works })
    val best = matching.firstOrNull() ?: return emptyList()
    val sameCharacter = setOfNotNull(normalize(best.label), fullName?.let(::normalize))
    return matching
        .filter { it.id == best.id || (score(it) == score(best) && normalize(it.label) in sameCharacter) }
        .map { it.id }
        .take(MAX_ENTITIES)
}

private const val MAX_ENTITIES = 6

private fun escape(text: String) = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")

/** Busca por nome e conta em quantas obras cada candidato aparece. */
internal fun candidatesQuery(name: String, fullName: String?): String {
    val searches = listOfNotNull(name, fullName).distinct().joinToString(" UNION ") { term ->
        """{ SERVICE wikibase:mwapi {
            bd:serviceParam wikibase:endpoint "www.wikidata.org"; wikibase:api "EntitySearch";
              mwapi:search "${escape(term)}"; mwapi:language "en"; mwapi:limit "10".
            ?c wikibase:apiOutputItem mwapi:item. } }"""
    }
    // As subconsultas nomeadas são o que mantém isso em ~3 s: sem elas o Wikidata estoura 60 s.
    return """
        SELECT ?c ?label ?n (GROUP_CONCAT(DISTINCT ?alias; separator="|") AS ?aliases)
        WITH { SELECT DISTINCT ?c WHERE { $searches } } AS %found
        WITH { SELECT ?c (COUNT(DISTINCT ?w) AS ?n) WHERE {
          INCLUDE %found hint:Prior hint:runFirst true.
          { ?w wdt:P674 ?c } UNION { ?c wdt:P1441 ?w }
        } GROUP BY ?c } AS %counted
        WHERE {
          INCLUDE %counted
          ?c rdfs:label ?label. FILTER(LANG(?label) IN ("en","mul"))
          OPTIONAL { ?c skos:altLabel ?alias. FILTER(LANG(?alias) IN ("en","mul")) }
        } GROUP BY ?c ?label ?n
    """.trimIndent()
}

/** Filmes e séries com ID do TMDB, jogos com ID do IGDB e quadrinhos em que os personagens aparecem. */
internal fun worksQuery(entities: List<String>): String = """
    SELECT ?w (SAMPLE(?name) AS ?title) (MIN(?d) AS ?date) (SAMPLE(?f) AS ?film)
           (SAMPLE(?s) AS ?series) (SAMPLE(?g) AS ?game) WHERE {
      VALUES ?c { ${entities.joinToString(" ") { "wd:$it" }} }
      { ?w wdt:P674 ?c } UNION { ?c wdt:P1441 ?w }
      OPTIONAL { ?w wdt:P4947 ?f } OPTIONAL { ?w wdt:P4983 ?s } OPTIONAL { ?w wdt:P5794 ?g }
      OPTIONAL { ?w wdt:P31 ?k. VALUES ?k {
        wd:Q14406742 wd:Q1760610 wd:Q725377 wd:Q21198342 wd:Q3297186 wd:Q867335 wd:Q1004 wd:Q838795 wd:Q21202185
      } }
      FILTER(BOUND(?f) || BOUND(?s) || BOUND(?g) || BOUND(?k))
      OPTIONAL { ?w wdt:P577|wdt:P580 ?d }
      OPTIONAL { ?w rdfs:label ?br. FILTER(LANG(?br) = "pt-br") }
      OPTIONAL { ?w rdfs:label ?pt. FILTER(LANG(?pt) = "pt") }
      OPTIONAL { ?w rdfs:label ?en. FILTER(LANG(?en) = "en") }
      OPTIONAL { ?w rdfs:label ?mul. FILTER(LANG(?mul) = "mul") }
      BIND(COALESCE(?br, ?pt, ?en, ?mul) AS ?name)
    } GROUP BY ?w
""".trimIndent()
