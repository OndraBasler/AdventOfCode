package year2024.day14

import utils.Vector2d
import java.io.File

private val regex = Regex("p=(.+),(.+) v=(.+),(.+)")
private val fileContent = File("src/year2024/day14/input.txt").readText()

private const val height = 103
private const val width = 101
private const val steps = 100

private var leftTop = 0
private var rightTop = 0
private var leftBottom = 0
private var rightBottom = 0

private val robots = regex.findAll(fileContent).map { result ->
    val position = Vector2d(result.groupValues[1].toInt(), result.groupValues[2].toInt())
    val velocity = Vector2d(result.groupValues[3].toInt(), result.groupValues[4].toInt())
    RobotMomentum(position, velocity)
}

fun main() {
    solvePart1(calculatePosition(steps))
    showPart2(calculatePosition(7603))
}

fun showPart2(positions: Sequence<Vector2d>) {
    val set = positions.toSet()
    List(width) { column ->
        List(height) { row ->
            if (Vector2d(row, column) in set) {
                print("*")
            } else {
                print(" ")
            }
        }
        print("\n")
    }
}

private fun solvePart1(finalPositions: Sequence<Vector2d>) {
    finalPositions.forEach { finalPosition ->
        locateInQuadrant(finalPosition)
    }
    println(leftTop * rightTop * leftBottom * rightBottom)
}

private fun calculatePosition(steps: Int): Sequence<Vector2d> {
    return robots.map { (position, velocity) ->
        val finalPosition = position + (velocity * steps)
        Vector2d(
            x = constrainToDimension(finalPosition.x, width),
            y = constrainToDimension(finalPosition.y, height)
        )
    }
}


private fun locateInQuadrant(finalPosition: Vector2d) {
    if (finalPosition.y < height / 2) {
        if (finalPosition.x < width / 2) {
            leftTop++
        } else if (finalPosition.x > width / 2) {
            rightTop++
        }
    } else if (finalPosition.y > height / 2) {
        if (finalPosition.x < width / 2) {
            leftBottom++
        } else if (finalPosition.x > width / 2) {
            rightBottom++
        }
    }
}

private fun constrainToDimension(dimension: Int, dimensionLimit: Int): Int {
    val constraint = dimension % dimensionLimit
    return if (constraint < 0) {
        constraint + dimensionLimit
    } else {
        constraint
    }
}

private data class RobotMomentum(
    val position: Vector2d,
    val velocity: Vector2d,
)