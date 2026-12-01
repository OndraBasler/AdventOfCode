package year2024.day19

import java.io.File

private val lines = File("src/year2024/day19/input.txt").readLines()
private val parts = lines.first().split(", ")
private val towels = lines.drop(2)

fun main() {
    println(
//        towels.sumOf {
//            validateTowel(it)
//        }
    )
}

//fun validateTowel(towel: String): Long {
//    val map = sortedMapOf(comparator = compareBy { -it.length }, towel to 1L)
//    var entry = map.pollFirstEntry()
//    while (entry != null && entry.key != "") {
//        val (rest, freq) = entry
//        parts.forEach { part ->
//            if (rest.startsWith(part)) {
//                val newRest = rest.removePrefix(part)
//                map[newRest] = map.getOrDefault(newRest, 0) + freq
//            }
//        }
//        entry = map.pollFirstEntry()
//    }
//    return entry?.value ?: 0
//}

// this is too slow for part 2
private fun combinePartsToFindAllTowels(): MutableSet<String> {
    val matchedTowels = mutableSetOf<String>()
    var prototypes = setOf("")
    while (prototypes.isNotEmpty()) {
        prototypes = prototypes.flatMap { prototype ->
            parts.map { part -> prototype + part }
        }.filter { newPrototype ->
            towels.any { it.startsWith(newPrototype) }
        }.toSet()

        matchedTowels.addAll(
            prototypes.filter {
                it in towels
            }
        )
        println(prototypes.count())
    }
    return matchedTowels
}