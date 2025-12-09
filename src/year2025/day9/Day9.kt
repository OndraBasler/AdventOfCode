package year2025.day9

import utils.Position
import utils.getAllPairs
import utils.intRangeIntersect
import java.io.File
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private val positions = File("src/year2025/day9/input.txt").readLines()
    .map {
        val coords = it.split(",").map { it.toInt() }
        Position(coords[0], coords[1])
    }

private val edges = (positions + positions[0]).windowed(2).map {
    Edge(it[0], it[1])
}.sortedBy { it.size }.reversed()

private val horizontalEdges = edges.findHorizontalEdges()
private val verticalEdges = edges.findVerticalEdges()

private val rectangles = positions.getAllPairs().map { (a, b) ->
    Rectangle(a, b)
}.sortedBy { it.size }.reversed()

// part1 4725826296
// part2 1637556834
fun main() {
    println("part1: ${rectangles.first().size}")

    val maxRectangle = rectangles.first { rectangle ->
        isInsideShape(rectangle)
    }

    println("part2: ${maxRectangle.size}")
}

private fun isInsideShape(rectangle: Rectangle): Boolean {
    return !hasEdgeInside(rectangle)
}

private fun hasEdgeInside(rectangle: Rectangle): Boolean {
    return horizontalEdges.any {
        rectangle.isCutByEdge(it)
    } || verticalEdges.any {
        rectangle.isCutByEdge(it)
    }
}

private fun List<Edge>.findHorizontalEdges(): List<HorizontalEdge> {
    return filter { it.isHorizontal }.map { HorizontalEdge(it.a.x, it.b.x, it.a.y) }
}

private fun List<Edge>.findVerticalEdges(): List<VerticalEdge> {
    return filter { !it.isHorizontal }.map { VerticalEdge(it.a.y, it.b.y, it.a.x) }
}

private data class Edge(
    val a: Position,
    val b: Position,
) {
    val isHorizontal = a.y == b.y
    val size = abs(a.x - b.x) + abs(a.y - b.y)
}

private data class HorizontalEdge(
    private val xStart: Int,
    private val xEnd: Int,
    val y: Int
) {
    val xRange = min(xStart, xEnd)..max(xStart, xEnd)
}

private data class VerticalEdge(
    private val yStart: Int,
    private val yEnd: Int,
    val x: Int
) {
    val yRange = min(yStart, yEnd)..max(yStart, yEnd)
}

private data class Rectangle(
    val a: Position,
    val b: Position,
) {
    private val left = minOf(a.x, b.x)
    private val right = maxOf(a.x, b.x)
    private val top = min(a.y, b.y)
    private val bottom = max(a.y, b.y)

    val xRange = left..right
    val yRange = top..bottom

    val size = abs(right - left + 1).toLong() * abs(bottom - top + 1).toLong()

    fun isCutByEdge(edge: VerticalEdge): Boolean {
        return if (edge.x in xRange && edge.x != xRange.first && edge.x != xRange.last) {
            val intersect = yRange.intRangeIntersect(edge.yRange)
            intersect != null && intersect.start != intersect.endInclusive
        } else {
            false
        }
    }

    fun isCutByEdge(edge: HorizontalEdge): Boolean {
        return if (edge.y in yRange && edge.y != yRange.first && edge.y != yRange.last) {
            val intersect = xRange.intRangeIntersect(edge.xRange)
            intersect != null && intersect.start != intersect.endInclusive
        } else {
            false
        }
    }
}