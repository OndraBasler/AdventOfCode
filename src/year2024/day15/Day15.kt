package year2024.day15

import utils.Position
import utils.findPositionsInMatrix
import java.io.File

private val lines = File("src/year2024.day15/input.txt").readLines()
private val map = lines.takeWhile { it.isNotBlank() }.map { it.toMutableList() }.toMutableList()
private val wideMap = map.map { line ->
    line.flatMap {
        when (it) {
            '#' -> "##"
            'O' -> "[]"
            '.' -> ".."
            '@' -> "@."
            else -> error("unsupported char $it")
        }.toMutableList()
    }.toMutableList()
}
private val steps = lines.reversed().takeWhile { it.isNotBlank() }.reversed().joinToString("").toList()
    .map { step -> Orientation.entries.first { it.char == step } }

private const val FREE_SPACE = '.'
private const val WALL_SPACE = '#'
private const val BOX_SPACE = '['

fun main() {
    var position = wideMap.findPositionsInMatrix { it == '@' }.first()
    updatePlace(position, '.')

    steps.forEach { orientation ->
        val result = canMove(position, orientation)
        if (result is FreeSpacePeekResult.FreeSpace) {
            result.positionsToMove.map {
                (it to getSpace(it))
            }.onEach { (position, _) ->
                updatePlace(position, FREE_SPACE)
            }.filter {
                it.second != FREE_SPACE
            }.forEach { (position, objekt) ->
                updatePlace(position.move(orientation), objekt)
            }
            position = position.move(orientation)
        }
    }

    val sum = wideMap.findPositionsInMatrix { it == BOX_SPACE }.sumOf {
        it.y * 100 + it.x
    }
    println(sum)
}

private fun showRoom(currentPosition: Position) {
    wideMap.forEachIndexed { y, line ->
        line.forEachIndexed { x, c ->
            val value = if (Position(x,y) == currentPosition) '@' else c
            print(value)
        }
        print("\n")
    }
    println()
}

private fun canMove(position: Position, orientation: Orientation): FreeSpacePeekResult {
    var positionsAtBorder = setOf(position)
    val positionsToMove = mutableSetOf<Position>()
    var objectsAtBorder: Set<Char>
    do {
        positionsToMove.addAll(positionsAtBorder)
        positionsAtBorder = positionsAtBorder.map { it.move(orientation) }.toSet()
        positionsAtBorder = if (orientation in setOf(Orientation.UP, Orientation.DOWN)) {
            positionsAtBorder.flatMap {
                when (getSpace(it)) {
                    '[' -> listOf(it, it.move(Orientation.RIGHT))
                    ']' -> listOf(it, it.move(Orientation.LEFT))
                    else -> listOf(it)
                }
            }.toSet()
        } else {
            positionsAtBorder
        }.filter { getSpace(it) != FREE_SPACE }.toSet()
        objectsAtBorder = positionsAtBorder.map { getSpace(it) }.toMutableSet()
    } while (objectsAtBorder.any { it != FREE_SPACE } && objectsAtBorder.none { it == WALL_SPACE })

    return if (objectsAtBorder.all { it == FREE_SPACE }) {
        FreeSpacePeekResult.FreeSpace(positionsToMove)
    } else {
        FreeSpacePeekResult.NoFreeSpace
    }
}

sealed class FreeSpacePeekResult {
    data object NoFreeSpace : FreeSpacePeekResult()
    data class FreeSpace(
        val positionsToMove: Set<Position>,
    ) : FreeSpacePeekResult()
}

private fun Position.move(orientation: Orientation): Position {
    return when (orientation) {
        Orientation.UP -> Position(x, y - 1)
        Orientation.RIGHT -> Position(x + 1, y)
        Orientation.DOWN -> Position(x, y + 1)
        Orientation.LEFT -> Position(x - 1, y)
    }
}

private fun getSpace(position: Position): Char {
    return wideMap[position.y][position.x]
}

private fun updatePlace(position: Position, char: Char) {
    wideMap[position.y][position.x] = char
}

private enum class Orientation(val char: Char) {
    UP('^'),
    DOWN('v'),
    LEFT('<'),
    RIGHT('>'),
}