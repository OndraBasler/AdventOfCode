package year2025.day8

import utils.Position3d
import utils.getAllPairs
import java.io.File

private val positions = File("src/year2025/day8/input.txt").readLines().map {
    val coords = it.split(",").map { it.toInt() }
    Position3d(coords[0], coords[1], coords[2])
}

private val connections = positions.getAllPairs().map { (a, b) ->
    Connection(
        a = a,
        b = b,
        distance = (b.x - a.x).toLong().times((b.x - a.x).toLong())
                + (b.y - a.y).toLong().times((b.y - a.y).toLong())
                + (b.z - a.z).toLong().times((b.z - a.z).toLong())
    )
}.sorted()

private val circuits = positions.map { listOf(it) }.toMutableList()

// part1
// part2
fun main() {
    connections.forEachIndexed { connectionIndex, connection ->
        val a = connection.a
        val b = connection.b

        val circuitAIndex = circuits.indexOfFirst { a in it }
        val circuitBIndex = circuits.indexOfFirst { b in it }

        if (circuitAIndex != circuitBIndex) {
            circuits[circuitAIndex] = circuits[circuitAIndex] + circuits[circuitBIndex]
            circuits.removeAt(circuitBIndex)
        }

        if (part1Predicate(connectionIndex)) {
            println(calculatePart1())
        }

        if (part2Predicate()) {
            println(calculatePart2(connection))
            return
        }
    }
}

private fun calculatePart2(connection: Connection) = connection.a.x.toLong() * connection.b.x.toLong()

private fun calculatePart1(): Long = circuits
    .sortedBy { it.size }
    .reversed()
    .map { it.size
    }.take(3)
    .fold(1L) { x, y -> x * y }

private data class Connection(
    val a: Position3d,
    val b: Position3d,
    val distance: Long
) : Comparable<Connection> {
    override fun compareTo(other: Connection): Int {
        val subtraction = distance - other.distance
        return when {
            subtraction > 0 -> 1
            subtraction < 0 -> -1
            else -> 0
        }
    }
}

private fun part1Predicate(connectionIndex: Int) = connectionIndex == 999
private fun part2Predicate() = circuits.size == 1