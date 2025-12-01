package year2024.day20

import utils.Position
import utils.findPositionsInMatrix
import java.io.File
import kotlin.math.abs

private val map = File("src/year2024/day20/input.txt").readLines().map { it.toList() }

private val track = mutableListOf<Position>()
private const val FREE_SPACE = '.'
private const val END_SPACE = 'E'
private const val START_SPACE = 'S'
private val freeSpaces = listOf(FREE_SPACE, START_SPACE, END_SPACE).toCharArray()

private const val cheatLength = 20

private val shortcutSizes = mutableMapOf<Int,Int>()

fun main() {
    val startPosition = map.findPositionsInMatrix { START_SPACE == it }.first()
    val endPosition = map.findPositionsInMatrix { END_SPACE == it }.first()

    prepareTrack(startPosition, endPosition)

    track.forEachIndexed { index, position ->
        if (position == endPosition) return@forEachIndexed
        (index+1..track.lastIndex).forEach { shortcutIndex ->
            val shortcutPosition = track[shortcutIndex]
            val distance = computeDistance(position, shortcutPosition)
            val shortcutSize = shortcutIndex - index - distance
            if (distance <= cheatLength && shortcutSize > 0) {
                shortcutSizes[shortcutSize] = shortcutSizes.getOrDefault(shortcutSize, 0) + 1
            }
        }
    }

//    shortcutSizes.filterKeys { it >= 50 }.toSortedMap().forEach {
//        println(it)
//    }

    println(shortcutSizes.filterKeys { it >= 100 }.values.sum())
}

private fun prepareTrack(startPosition: Position, endPosition: Position) {
    var currentPosition = startPosition
    track.add(currentPosition)
    while (currentPosition != endPosition) {
        currentPosition = currentPosition.getPositionsAround()
            .first { it.isOfType(*freeSpaces) && it !in track }
        track.add(currentPosition)
    }
}

private fun Position.getPositionsAround(): Set<Position> {
    return setOf(Position(x, y - 1), Position(x + 1, y), Position(x, y + 1), Position(x - 1, y))
}

private fun getSpace(position: Position): Char {
    return map[position.y][position.x]
}

private fun Position.isOfType(vararg chars: Char): Boolean {
    return getSpace(this) in chars
}

private fun computeDistance(first: Position, second: Position): Int {
    return abs(first.x - second.x) + abs(first.y - second.y)
}