package year2024.day8

import utils.Vector2d
import utils.gcd
import utils.getAllPairs
import java.io.File

private val lines = File("src/year2024.day8/input.txt").readLines()
private val width = lines.first().count()
private val height = lines.count()

fun main() {
    val antennas = mutableMapOf<Char, List<Vector2d>>()

    lines.forEachIndexed { y, line ->
        line.forEachIndexed { x, char ->
            if (char != '.') {
                val positions = antennas.getOrDefault(char, listOf())
                antennas[char] = positions + Vector2d(x, y)
            }
        }
    }

    val count = antennas.flatMap { (_, positions) ->
        collectAntinodesPart2(positions)
    }.toSet().count { isInBounds(it) }

    println(count)
}

private fun isInBounds(point: Vector2d): Boolean {
    return point.x in 0..<width && point.y in 0..<height
}

private fun collectAntinodesPart1(positions: List<Vector2d>): List<Vector2d> {
    return positions.getAllPairs().flatMap { (first, second) ->
        val vector = second - first
        listOf(
            second + vector,
            first - vector,
        )
    }
}

private fun collectAntinodesPart2(positions: List<Vector2d>): List<Vector2d> {
    return positions.getAllPairs().flatMap { (first, second) ->
        var vector = second - first
        val multiplier = gcd(vector.x, vector.y)
        vector /= multiplier

        listOf(
            generateSequence(seed = first) { position -> position + vector }.takeWhile { isInBounds(it) }.toList(),
            generateSequence(seed = first) { position -> position - vector }.takeWhile { isInBounds(it) }.toList(),
        ).flatten()
    }
}
