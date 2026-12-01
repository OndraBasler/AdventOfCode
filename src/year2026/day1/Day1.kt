package year2026.day1

import utils.unsignedModule
import java.io.File
import kotlin.math.abs

private val map = HashMap<Int, Long>()

fun main() {
    val lines = File("src/year2026/day1/input.txt").readLines()
        .map { it.toInt() }

    lines.forEach {
        map[it] = map.getOrDefault(it, 0) + 1
    }

    val sortedEntries = part2()

    val first3 = sortedEntries.take(3)
    println(sortedEntries)
    println(first3.fold(1L) { acc, i -> acc * i.key.toLong() })
}

fun part1() = map.entries.toList().sortedBy { -it.value }
fun part2() = map.entries.toList().sortedBy { -it.value }.reversed()