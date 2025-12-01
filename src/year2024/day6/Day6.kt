package year2024.day6

import year2024.day6.Orientation.*
import utils.Position
import java.io.File

private val initialMap: List<List<Char>> = File("src/year2024/day6/map.txt").readLines().map { it.toList() }

private lateinit var initialPosition: Position

fun main() {
    // prepare map
    initialMap.forEachIndexed outer@{ rowIndex, chars ->
        chars.forEachIndexed { columnIndex, char ->
            if (char == '^') {
                initialPosition = Position(x = columnIndex, y = rowIndex)
                return@outer
            }
        }
    }

    val collector = PathCollector(
        map = initialMap.map { it.toMutableList() }.toMutableList(),
        initialPosition = initialPosition
    )

    collector.printPathLength()

    val visitedPositions = collector.getVisitedPositions() - initialPosition

    visitedPositions.map { obstacle ->
        LoopDetector(
            map = initialMap.map { it.toMutableList() }.toMutableList(),
            initialPosition = initialPosition,
            obstacle = obstacle
        )
    }.filter {
        it.hasLoop()
    }.also {
        println(it.count())
    }
}

private class LoopDetector(
    val map: MutableList<MutableList<Char>>,
    val initialPosition: Position,
    val obstacle: Position
) {
    private var position = initialPosition
    private var orientation = UP

    private var loopHappened: Boolean = false

    private val path = mutableListOf<Step>()

    init {
        map[obstacle.y][obstacle.x] = '#'
    }

    fun hasLoop(): Boolean {
        while (isNotAtEndOfPath()) {
            path.add(Step(position, orientation))
            position = position.move(orientation)
        }
        return loopHappened
    }

    private fun isNotAtEndOfPath(): Boolean {
        while (true) {
            val nextPosition = position.move(orientation)
            val stepToTake = Step(position, orientation)
            when {
                isOutOfBounds(nextPosition) -> return false
                isSpaceOccupied(nextPosition) -> turn()
                stepToTake in path -> {
                    loopHappened = true
                    return false
                }

                else -> return true
            }
        }
    }

    private fun isSpaceOccupied(nextPosition: Position) = getSpace(nextPosition) == '#'

    private fun isOutOfBounds(position: Position): Boolean {
        return position.y !in 0..map.lastIndex || position.x !in 0..map.first().lastIndex
    }

    private fun getSpace(position: Position): Char {
        return map[position.y][position.x]
    }

    private fun turn() {
        orientation = when (orientation) {
            UP -> RIGHT
            RIGHT -> DOWN
            DOWN -> LEFT
            LEFT -> UP
        }
    }
}

private class PathCollector(
    val map: MutableList<MutableList<Char>>,
    val initialPosition: Position,
) {
    private var position = initialPosition
    private var orientation = UP

    init {
        markVisited(initialPosition)

        while (isNotAtEndOfPath()) {
            goOn()
        }
    }

    private fun isOutOfBounds(position: Position): Boolean {
        return position.y !in 0..map.lastIndex || position.x !in 0..map.first().lastIndex
    }

    private fun getSpace(position: Position): Char {
        return map[position.y][position.x]
    }

    private fun isNotAtEndOfPath(): Boolean {
        while (true) {
            val nextPosition = position.move(orientation)
            when {
                isOutOfBounds(nextPosition) -> return false
                isSpaceOccupied(nextPosition) -> turn()
                else -> return true
            }
        }
    }

    private fun goOn() {
        position = position.move(orientation)
        markVisited(position)
    }

    private fun markVisited(position: Position) {
        map[position.y][position.x] = 'X'
    }

    private fun isSpaceOccupied(nextPosition: Position) = getSpace(nextPosition) == '#'

    private fun turn() {
        orientation = when (orientation) {
            UP -> RIGHT
            RIGHT -> DOWN
            DOWN -> LEFT
            LEFT -> UP
        }
    }


    fun printPathLength() {
        val length = map.sumOf { row ->
            row.count { it == 'X' }
        }

        println(length)
    }

    fun getVisitedPositions(): List<Position> {
        val positions = mutableListOf<Position>()
        map.forEachIndexed outer@{ rowIndex, chars ->
            chars.forEachIndexed { columnIndex, char ->
                if (char == 'X') {
                    positions.add(Position(x = columnIndex, y = rowIndex))
                }
            }
        }
        return positions
    }
}


private enum class Orientation {
    UP,
    RIGHT,
    DOWN,
    LEFT,
}

private data class Step(
    val position: Position,
    val orientation: Orientation,
)

private fun Position.move(orientation: Orientation): Position {
    return when (orientation) {
        UP -> Position(x, y - 1)
        RIGHT -> Position(x + 1, y)
        DOWN -> Position(x, y + 1)
        LEFT -> Position(x - 1, y)
    }
}