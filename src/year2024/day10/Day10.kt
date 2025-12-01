package year2024.day10

import utils.Position
import java.io.File

private val lines = File("src/year2024/day10/input.txt").readLines()
private val map: List<List<Int>> = lines.map { line -> line.toList().map { it.toString().toInt() } }

private val width = map.first().size
private val height = map.size

fun main() {
    val trailHeads = mutableListOf<Path>()
    map.forEachIndexed { y, line ->
        line.forEachIndexed { x, value ->
            if (value == 0) {
                trailHeads.add(Path(listOf(Position(x, y))))
            }
        }
    }

    val scores = (1..9).fold(trailHeads.toList()) { paths, nextNumber ->
        paths.mapNotNull { path ->
            Path(
                positions = path.positions.flatMap { position ->
                    position.getNeighbours()
                        .filter { it.isInBounds() }
                        .filter { it.getElevation() == nextNumber }
                }
            ).takeUnless { it.isEmpty() }
        }
    }

    println(scores.map { it.positions.count() }.sum())
}

private fun Position.getElevation() = map[y][x]

private fun Position.getNeighbours(): List<Position> {
    return listOf(
        Position(x, y + 1),
        Position(x, y - 1),
        Position(x + 1, y),
        Position(x - 1, y),
    )
}

private fun Position.isInBounds(): Boolean {
    return y in 0..<height && x in 0..<width
}

/**
 * Use Set<Position> for part1 and List<Position> for part2
 */
private data class Path(
    val positions: List<Position>
) {
    fun isEmpty() = positions.isEmpty()
}