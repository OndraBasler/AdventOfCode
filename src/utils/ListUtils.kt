package utils

fun <T> List<T>.getAllPairs(): List<Pair<T, T>> {
    return mapIndexed { index, first ->
        subList(index + 1, count()).map { second ->
            first to second
        }
    }.flatten()
}