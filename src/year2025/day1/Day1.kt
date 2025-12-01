package year2025.day1

import utils.unsignedModule
import java.io.File
import kotlin.math.abs

private var counter = 0
private var position = 50
private var wasOnZero = false

// part1: 964
// part2: 5872

fun main() {
    val lines = File("src/year2025/day1/input.txt").readLines()
        .map { SafeRotation(it[0], it.substring(1).toInt()) }

    lines.forEach {
        wasOnZero = position == 0
        when (it.direction) {
            'L' -> position -= it.steps
            'R' -> position += it.steps
        }
        strategyPart2()
        position = position.unsignedModule(100)
    }

    println(counter)
}

fun strategyPart1() {
    if (position % 100 == 0) counter++
}

fun strategyPart2() {
    val counts = when {
        position > 0 -> position / 100
        wasOnZero -> abs(position / 100)
        else -> abs(position / 100) + 1
    }

    counter += counts
}

private data class SafeRotation(
    val direction: Char,
    val steps: Int
) {
    override fun toString(): String = "$direction$steps"
}