package year2024.day18

import utils.Position
import java.io.File

private val allObstacles = File("src/year2024.day18/input.txt").readLines().map { line ->
    val coordinates = line.split(",").map { it.toInt() }
    Position(coordinates.first(), coordinates.last())
}
private const val size = 71

private val startPosition = Position(0, 0)
private val endPosition = Position(size - 1, size - 1)

fun main() {
    var lowIndex = 0
    var topIndex = allObstacles.count()
    while (topIndex - lowIndex > 1) {
        val middle = (lowIndex + topIndex) / 2
        if (canFinishTheMaze(middle)) {
            lowIndex = middle
        } else {
            topIndex = middle
        }
    }

    println(allObstacles[lowIndex])
    println(allObstacles[topIndex])
}

private fun canFinishTheMaze(obstacleCount: Int): Boolean {
    val positionScores = mutableMapOf<Position, Int>()

    val obstacles = allObstacles.take(obstacleCount)

    var border = setOf(startPosition)
    positionScores[startPosition] = 0

    while (border.isNotEmpty()) {
        border = border.flatMap { position ->
            val score = positionScores.getOrDefault(position, Int.MAX_VALUE) + 1
            Orientation.entries.map { position.move(it) }
                .filter { it.isInBounds() && it !in obstacles }
                .filter {
                    if (score < positionScores.getOrDefault(it, Int.MAX_VALUE)) {
                        positionScores[it] = score
                        true
                    } else {
                        false
                    }
                }
        }.toSet()
    }

    return positionScores[endPosition] != null
}

private fun Position.move(orientation: Orientation): Position {
    return when (orientation) {
        Orientation.UP -> Position(x, y - 1)
        Orientation.RIGHT -> Position(x + 1, y)
        Orientation.DOWN -> Position(x, y + 1)
        Orientation.LEFT -> Position(x - 1, y)
    }
}

private fun Position.isInBounds(): Boolean {
    return x in 0..<size && y in 0..<size
}

private enum class Orientation {
    UP,
    RIGHT,
    DOWN,
    LEFT;
}