package year2025.day7

import java.io.File

private val lines = File("src/year2025/day7/input.txt").readLines()
private val startIndex = lines.first().indexOf("S")
private val splitterSteps = lines
    .map { line ->
        line.withIndex()
            .filter { (index, value) -> value == '^' }
            .map { it.index }
    }.filter {
        it.isNotEmpty()
    }

// part1 1646
// part2 32451134474991
fun main() {
    println(solvePart1())
    println(solvePart2())
}

private fun solvePart1(): Int {
    var numberOfSplits = 0
    val beams = splitterSteps.fold(setOf(startIndex)) { beams, splitters ->
        beams.map { beamIndex ->
            if (beamIndex in splitters) {
                numberOfSplits++
                listOf(beamIndex - 1, beamIndex + 1)
            } else {
                listOf(beamIndex)
            }
        }.flatten().toSet()
    }
    return numberOfSplits
}

private fun solvePart2(): Long {
    val beams = splitterSteps.fold(setOf(BeamsInPosition(startIndex, 1))) { beams, splitters ->
        beams
            .map { beam ->
                val beamIndex = beam.index
                if (beamIndex in splitters) {
                    listOf(beam.copy(index = beamIndex - 1), beam.copy(index = beamIndex + 1))
                } else {
                    listOf(beam)
                }
            }.flatten()
            .groupBy { it.index }
            .map { (index, value) ->
                BeamsInPosition(index, value.sumOf { it.count })
            }.toSet()
    }
    return beams.sumOf { it.count }
}

data class BeamsInPosition(val index: Int, val count: Long)