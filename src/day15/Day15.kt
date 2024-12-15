package day15

import utils.Position
import utils.findPositionsInMatrix
import java.io.File

private val lines = File("src/day15/input.txt").readLines()
private val map = lines.takeWhile { it.isNotBlank() }.map { it.toMutableList() }.toMutableList()
private val steps = lines.reversed().takeWhile { it.isNotBlank() }.reversed().joinToString("").toList()
    .map { step -> Orientation.entries.first { it.char == step } }

private const val FREE_SPACE = '.'
private const val WALL_SPACE = '#'
private const val BOX_SPACE = 'O'

fun main() {
    var position = map.findPositionsInMatrix { it == '@' }.first()
    updatePlace(position, '.')

    steps.forEach { orientation ->
        val result = canMove(position, orientation)
        if (result is FreeSpacePeekResult.FreeSpace) {
            position = position.move(orientation)
            updatePlace(result.position, getSpace(position))
            updatePlace(position, FREE_SPACE)
        }
    }

    val sum = map.findPositionsInMatrix { it == BOX_SPACE }.sumOf {
        it.y * 100 + it.x
    }
    println(sum)
    showRoom()
}

private fun showRoom() {
    map.forEach {
        println(it.joinToString(""))
    }
    println()
}

private fun canMove(position: Position, orientation: Orientation): FreeSpacePeekResult {
    var peek = position
    var space: Char
    do {
        peek = peek.move(orientation)
        space = getSpace(peek)
    } while (space !in setOf(FREE_SPACE, WALL_SPACE))

    return if (space == FREE_SPACE) {
        FreeSpacePeekResult.FreeSpace(peek)
    } else {
        FreeSpacePeekResult.NoFreeSpace
    }
}

sealed class FreeSpacePeekResult {
    data object NoFreeSpace : FreeSpacePeekResult()
    data class FreeSpace(
        val position: Position,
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
    return map[position.y][position.x]
}

private fun updatePlace(position: Position, char: Char) {
    map[position.y][position.x] = char
}

private enum class Orientation(val char: Char) {
    UP('^'),
    DOWN('v'),
    LEFT('<'),
    RIGHT('>'),
}