package year2024.day1

import java.io.File
import kotlin.math.abs

fun main() {
    println(computeDistances())
    println(computeFrequencies())
}


fun computeDistances(): Int {
    val lines = lines()
    val leftSide = lines.map { it.first() }.sorted()
    val rightSide = lines.map { it.last() }.sorted()

    return leftSide.zip(rightSide).fold(0) { acc, (left, right) ->
        acc + abs(left - right)
    }
}

fun computeFrequencies(): Long {
    val lines = lines()
    val frequencies = mutableMapOf<Int,Long>()
    lines.map { it.last() }.forEach {
        frequencies[it] = frequencies.getOrDefault(it, 0) + 1
    }
    return lines.map { it.first() }.fold(0) { acc, i ->
        acc + i.toLong() * frequencies.getOrDefault(i, 0)
    }
}

private fun lines(): List<List<Int>> {
    val lines = File("src/year2024.day1/pairs.txt")
        .readLines()
        .map {
            it.split("   ").map { it.toInt() }
        }
    return lines
}
