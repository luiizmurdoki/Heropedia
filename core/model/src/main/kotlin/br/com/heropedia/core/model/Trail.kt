package br.com.heropedia.core.model

data class TrailYear(val year: Int?, val works: List<Work>)

/**
 * Trilha do personagem: as obras ano a ano e o ponto em que a pessoa está.
 *
 * [nextId] é a parada marcada com "Você está aqui": a primeira obra não concluída
 * depois da última marcada. Sem nada marcado, é por onde começar.
 */
data class Trail(
    val years: List<TrailYear>,
    val doneCount: Int,
    val total: Int,
    val nextId: String?,
) {
    val started: Boolean get() = doneCount > 0
}

fun buildTrail(works: List<Work>, done: Set<String>, filter: WorkType? = null): Trail {
    val ordered = works
        .filter { filter == null || it.type == filter }
        .sortedWith(compareBy<Work, Int?>(nullsLast()) { it.year }.thenBy { it.type }.thenBy { it.title })
    val lastDone = ordered.indexOfLast { it.id in done }
    val next = ordered.drop(lastDone + 1).firstOrNull { it.id !in done }
        ?: ordered.firstOrNull { it.id !in done }
    return Trail(
        years = ordered.groupBy { it.year }.map { (year, items) -> TrailYear(year, items) },
        doneCount = ordered.count { it.id in done },
        total = ordered.size,
        nextId = next?.id,
    )
}
