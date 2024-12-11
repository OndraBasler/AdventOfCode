package utils

fun <T> List<T>.getAllPairs(): List<Pair<T, T>> {
    return mapIndexed { index, first ->
        subList(index + 1, count()).map { second ->
            first to second
        }
    }.flatten()
}

fun <T> List<List<T>>.findPositionsInMatrix(predicate: (T) -> Boolean): List<Position> {
    val positions = mutableListOf<Position>()
    forEachIndexed { y, row ->
        row.forEachIndexed { x, value ->
            if (predicate(value)) {
                positions.add(Position(x, y))
            }
        }
    }
    return positions
}