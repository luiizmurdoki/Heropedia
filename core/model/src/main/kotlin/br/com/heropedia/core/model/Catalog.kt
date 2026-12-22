package br.com.heropedia.core.model

/** Personagens que abrem o app, na ordem da vitrine. São IDs da superhero-api. */
val famousIds: List<Int> = listOf(
    70, 620, 720, 346, 717, 370, 659, 644, 638, 655, 309, 106, 213, 423, 165, 149, 687, 226,
    332, 208, 107, 414, 201, 263, 579, 38, 480, 522, 567, 561, 678, 322, 729, 418,
)

fun List<Character>.famous(): List<Character> {
    val byId = associateBy { it.id }
    return famousIds.mapNotNull { byId[it] }
}

/** Muda uma vez por dia e é o mesmo para todo mundo. */
fun List<Character>.featuredOn(epochDay: Long): Character? =
    famous().ifEmpty { this }.let { if (it.isEmpty()) null else it[Math.floorMod(epochDay, it.size)] }

private fun String.searchable() = lowercase().filter { it.isLetterOrDigit() }

/**
 * Busca local por codinome, nome civil e apelidos. Ignora hífen, espaço e maiúsculas,
 * então "spiderman" acha "Spider-Man". Quem começa com o termo aparece primeiro.
 */
fun List<Character>.search(query: String, alignment: Alignment? = null): List<Character> {
    val pool = if (alignment == null) this else filter { it.alignment == alignment }
    val term = query.searchable()
    if (term.isEmpty()) return if (query.isBlank()) pool else emptyList()
    fun rank(character: Character): Int {
        val name = character.name.searchable()
        return when {
            name == term -> 0
            name.startsWith(term) -> 1
            term in name -> 2
            character.fullName?.searchable()?.contains(term) == true -> 3
            character.aliases.any { term in it.searchable() } -> 4
            else -> Int.MAX_VALUE
        }
    }
    return pool.map { it to rank(it) }.filter { it.second != Int.MAX_VALUE }.sortedBy { it.second }.map { it.first }
}
