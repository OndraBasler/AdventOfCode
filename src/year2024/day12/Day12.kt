package year2024.day12

import utils.Position
import utils.iterateMatrix
import java.io.File
import kotlin.time.measureTime

private val map = File("src/year2024/day12/input.txt").readLines().map { it.toList() }
private val width = map.first().size
private val height = map.size

fun main() {
    val types = mutableMapOf<Char, Set<Position>>()

    map.iterateMatrix { x, y, value ->
        types[value] = types.getOrDefault(value, setOf()).toMutableSet() + Position(x, y)
    }

    println(
        measureTime {
            val price = types.toList().sumOf { (type, positions) ->
                findSectorsAndCalculatePrice(type, positions.toMutableSet())
            }
            println(price)
        }
    )
}

fun findSectorsAndCalculatePrice(type: Char, positions: MutableSet<Position>): Int {
    val sectionList = mutableListOf<Set<PositionWithFence>>()
    while (positions.isNotEmpty()) {
        val position = positions.first()
        val sectionBorder = mutableSetOf(position)
        val section = mutableSetOf<PositionWithFence>()
        while (sectionBorder.isNotEmpty()) {
            val positionInBorder = sectionBorder.first()
            sectionBorder.remove(positionInBorder)
            positions.remove(positionInBorder)
            val neighbours = positionInBorder.getNeighbours()
                .filter { it.first.isInBounds() && it.first.getType() == type }

            val fences = FenceOrientation.entries - neighbours.map { it.second }.toSet()

            section.add(PositionWithFence(positionInBorder, fences.map { Fence(positionInBorder, it) }))

            sectionBorder.addAll(
                neighbours.map { it.first }
                    .filter { it in positions }
                    .toSet()
            )
        }
        sectionList.add(section)
    }

    return sectionList.sumOf {
        it.computePricePart2()
    }
}

private fun Set<PositionWithFence>.computePricePart1(): Int {
    val area = count()
    val border = sumOf { it.fenceCount }
    return area * border
}

private fun Set<PositionWithFence>.computePricePart2(): Int {
    val area = count()
    val borders = flatMap { it.fences }
    val border: Int = FenceOrientation.entries.sumOf { orientation ->
        val bordersInGivenRowOrColumn = borders.filter { it.orientation == orientation }.groupBy { it.rowOrColumn }
        bordersInGivenRowOrColumn.asSequence().toList().sumOf { (_, fences) ->
            fences.asSequence().map { it.positionInRowOrColumn }.sorted()
                .mapIndexed { index, i -> i - index }.toSet().count()
        }

    }
    return area * border
}


private fun Position.getNeighbours(): List<Pair<Position, FenceOrientation>> {
    return listOf(
        Position(x, y - 1) to FenceOrientation.TOP,
        Position(x, y + 1) to FenceOrientation.BOTTOM,
        Position(x + 1, y) to FenceOrientation.RIGHT,
        Position(x - 1, y) to FenceOrientation.LEFT,
    )
}

private fun Position.isInBounds(): Boolean {
    return y in 0..<height && x in 0..<width
}

private fun Position.getType() = map[y][x]

private data class PositionWithFence(
    val position: Position,
    val fences: List<Fence>,
) {
    val fenceCount = fences.count()
}

private data class Fence(
    val position: Position,
    val orientation: FenceOrientation,
) {
    val rowOrColumn = if (orientation.isVertical) position.x else position.y
    val positionInRowOrColumn = if (orientation.isVertical) position.y else position.x
}

private enum class FenceOrientation(val isVertical: Boolean) {
    TOP(isVertical = false),
    RIGHT(isVertical = true),
    LEFT(isVertical = true),
    BOTTOM(isVertical = false)
}