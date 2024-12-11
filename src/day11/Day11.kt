package day11

import java.io.File
import kotlin.time.measureTime

private val input = File("src/day11/input.txt").readLines()
private val test = File("src/day11/test.txt").readLines()

fun main() {
    val initialStones = input.first().split(" ").map { it.toLong() }
    val numberOfBlinks = 75

    //solveNaively(numberOfBlinks, initialStones)
    println(measureTime { solve(numberOfBlinks, initialStones) })
}

fun solve(numberOfBlinks: Int, initialStones: List<Long>) {
    val initialStoneMap = initialStones.associateWith { 1L }
    (1..numberOfBlinks).fold(initialStoneMap) { stoneMap, _ ->
        val map = mutableMapOf<Long, Long>()
        stoneMap.forEach { (oldStone, count) ->
            generateStones(oldStone).forEach { newStone ->
                map[newStone] = map.getOrDefault(newStone, 0) + count
            }
        }
        map
    }.also { map ->
        println(map.toList().sumOf { it.second })
    }
}

private fun solveNaively(numberOfBlinks: Int, initialStones: List<Long>) {
    (1..numberOfBlinks).fold(initialStones) { stones, turn ->
        stones.flatMap {
            generateStones(it)
        }
    }.also {
        println(it.count())
    }
}

private fun generateStones(stone: Long): List<Long> {
    return when {
        stone == 0L -> listOf(1)
        stone.numberOfDigits.isEven -> stone.splitDigits()
        else -> listOf(stone * 2024)
    }
}

fun Long.splitDigits(): List<Long> {
    val string = toString()
    return listOf(
        string.substring(0, string.length / 2).toLong(),
        string.substring(string.length / 2).toLong()
    )
}

val Long.numberOfDigits: Int get() = this.toString().count()
val Long.isEven: Boolean get() = (this % 2) == 0L
val Int.isEven: Boolean get() = (this % 2) == 0
