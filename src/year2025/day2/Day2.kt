package year2025.day2

import utils.isEven
import java.io.File
import java.math.BigInteger

private var sum: BigInteger = BigInteger.ZERO

// part1: 53420042388
fun main() {
    val ranges = File("src/year2025/day2/input.txt").readLines().first().split(",").map {
        val ends = it.split("-")
        ends.first().toLong()..ends.last().toLong()
    }

    ranges.forEach {
        for (number in it) {
            if (containsRepeatedSequence(number)) {
                sum += BigInteger(number.toString())
            }
        }
    }

    println(sum)
}

// part one strategy
private fun isStartTheSameAsEnd(number: Long): Boolean {
    val string = number.toString()
    val length = string.length
    if (!string.length.isEven) return false
    val start = string.take(length / 2)
    val end = string.drop(length / 2)
    return start == end
}

// part two strategy
private fun containsRepeatedSequence(number: Long): Boolean {
    val string = number.toString()
    val length = string.length
    if (length == 1) return false

    val maxSequenceLength = string.length / 2

    for (sequenceLength in 1..maxSequenceLength) {
        val sequence = string.take(sequenceLength)
        val canSequenceSpanNumber = length % sequenceLength == 0
        val sequenceTilesNumber = string.windowed(sequenceLength, sequenceLength).all { it == sequence }
        if (canSequenceSpanNumber && sequenceTilesNumber) {
            return true
        }
    }

    return false
}