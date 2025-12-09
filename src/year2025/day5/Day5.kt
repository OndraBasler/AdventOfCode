package year2025.day5

import utils.rangeIntersect
import utils.minus
import java.io.File

private val lines = File("src/year2025/day5/input.txt").readLines()

private val ranges = lines.takeWhile { it.isNotBlank() }.map { line ->
    val numbers = line.split('-').map { it.toLong() }
    FreshIngredients.Range(
        numbers.first()..numbers.last()
    )
}.toMutableList<FreshIngredients>()

private val candidates = lines.takeLastWhile { it.isNotBlank() }.map {
    it.toLong()
}

// part1 661
// part2 359526404143208
fun main() {
    processRanges()
    val part1Result = candidates.count { candidate ->
        ranges.filterIsInstance<FreshIngredients.Range>().any { candidate in it.range }
    }
    println("part1 result: $part1Result")
    val part2result = ranges.sumOf { it.size }
    println("part2 result: $part2result")
}

private fun processRanges() {
    for(index in 0..ranges.lastIndex) {
        if (index != ranges.lastIndex) {
            for (secondRangeIndex in (index + 1)..ranges.lastIndex) {
                val range = ranges[index]
                if (range !is FreshIngredients.Range) break
                val secondRange = ranges[secondRangeIndex]
                if (secondRange is FreshIngredients.Range) {
                    when (val intersection = range.range.rangeIntersect(secondRange.range)) {
                        range.range -> ranges[index] = FreshIngredients.Empty
                        secondRange.range -> ranges[secondRangeIndex] = FreshIngredients.Empty
                        null -> Unit // no-op
                        else -> ranges[index] = FreshIngredients.Range(range.range - intersection)
                    }
                }
            }
        }
    }
}

private sealed interface FreshIngredients {
    val size: Long

    data class Range(val range: ClosedRange<Long>) : FreshIngredients {
        override val size: Long
            get() = range.endInclusive - range.start + 1
    }
    data object Empty : FreshIngredients {
        override val size: Long = 0
    }
}