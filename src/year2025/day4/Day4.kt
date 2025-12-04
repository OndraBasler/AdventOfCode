package year2025.day4

import utils.Position
import java.io.File

private val map = File("src/year2025/day4/input.txt").readLines().map { it.toList() }
private const val ROLL = '@'
private const val FREE = '.'
private const val ROLL_PLACE_LIMIT = 4

private val rowIndexRange = 0..map.lastIndex
private val columnIndexRange = 0..map[0].lastIndex

private var counter = 0

fun main() {

    map.forEachIndexed { rowIndex, row ->
        row.forEachIndexed { columnIndex, place ->
            val position = Position(columnIndex, rowIndex)
            if (place == ROLL && checkSurroundings(position)) {
                counter++
            }
        }
    }

    println(counter)
}

private fun checkSurroundings(position: Position): Boolean {
    val positionsAround = with(position) {
        listOf(
            position.copy(x = x - 1),
            position.copy(x = x - 1, y = y - 1),
            position.copy(x = x - 1, y = y + 1),
            position.copy(y = y - 1),
            position.copy(y = y + 1),
            position.copy(x = x + 1),
            position.copy(x = x + 1, y = y - 1),
            position.copy(x = x + 1, y = y + 1),
        )
    }.filter { isPositionInMap(it) }

    return positionsAround
        .map { map[it.y][it.x] }
        .count { it == ROLL } < ROLL_PLACE_LIMIT
}

private fun isPositionInMap(position: Position): Boolean {
    return position.x in columnIndexRange && position.y in rowIndexRange
}