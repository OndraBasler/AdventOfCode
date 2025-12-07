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

// part1
// part2
fun main() {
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
    println(numberOfSplits)
}