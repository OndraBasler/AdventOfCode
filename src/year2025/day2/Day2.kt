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
            if (isStartTheSameAsEnd(number)) {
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