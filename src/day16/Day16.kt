package day16

import utils.Position
import utils.findPositionsInMatrix
import java.io.File

private val map = File("src/day16/input.txt").readLines().map { it.toList() }

private val positionScores = mutableMapOf<Position, Map<Orientation, Int>>()

fun main() {
    val startPosition = map.findPositionsInMatrix { 'S' == it }.first()
    val endPosition = map.findPositionsInMatrix { 'E' == it }.first()

    setupPositionScores(startPosition)
    var border = setOf(startPosition)

    while (border.isNotEmpty()) {
        val steps = border.flatMap { position ->
            positionScores[position].orEmpty().toList()
                .map { (orientation, score) ->
                    Step(position.move(orientation), orientation, score + 1)
                }
                .filter { getSpace(it.position) != '#' }
                .filter { step ->
                    val scores = step.lookAround()
                    positionScores[step.position]?.let { oldScores ->
                        if (Orientation.entries.all { oldScores[it]!! <= scores[it]!! }) {
                            false
                        } else {
                            val updatedScores = oldScores.toMutableMap().apply {
                                Orientation.entries.forEach {
                                    put(it, if (scores[it]!! < oldScores[it]!!) scores[it]!! else oldScores[it]!!)
                                }
                            }
                            positionScores[step.position] = updatedScores
                            true
                        }
                    } ?: run {
                        positionScores[step.position] = scores
                        true
                    }
                }

        }
        border = steps.map { it.position }.toSet()
    }

    val minimalScoreAtEnd = positionScores[endPosition]!!.toList().minOf { (orientation, score) -> score }
    println(minimalScoreAtEnd)
}

private fun setupPositionScores(startPosition: Position) {
    val scores = mapOf(
        Orientation.RIGHT to 0,
        Orientation.LEFT to 2000,
        Orientation.UP to 1000,
        Orientation.DOWN to 1000,
    )
    positionScores[startPosition] = scores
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

private data class ScorePosition(
    val position: Position,
    val scores: Map<Orientation, Int>
)

private data class Step(
    val position: Position,
    val orientation: Orientation,
    val score: Int,
) {
    fun lookAround(): Map<Orientation, Int> {
        (orientation.ordinal + 4)

        return mapOf(
            orientation to score,
            Orientation.getAtOrdinal(((orientation.ordinal + 4) + 1) % 4) to (score + 1000),
            Orientation.getAtOrdinal(((orientation.ordinal + 4) - 1) % 4) to (score + 1000),
            Orientation.getAtOrdinal(((orientation.ordinal + 4) + 2) % 4) to (score + 2000),
        )

    }
}

private enum class Orientation {
    UP,
    RIGHT,
    DOWN,
    LEFT;

    companion object {
        fun getAtOrdinal(ord: Int): Orientation = Orientation.entries[ord]
    }
}