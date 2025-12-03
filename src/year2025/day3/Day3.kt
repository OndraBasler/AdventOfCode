package year2025.day3

import java.io.File

// part1: 17332
// part2: 172516781546707
fun main() {
    val lines = File("src/year2025/day3/input.txt").readLines()

    val sum = lines.sumOf { line ->
        val numbers = line.map { it.digitToInt() }
        getMaximumJoltage(numbers, 12)
    }

    println(sum)
}

private fun getMaximumJoltage(numbers: List<Int>, length: Int): Long {
    val maxDigit = numbers.dropLast(length - 1).max()
    val maxDigitOccurrences = numbers.dropLast(length - 1).withIndex().filter { it.value == maxDigit }

    if (length == 1) return maxDigit.toLong()

    val subJoltage = maxDigitOccurrences.map { it.index }.maxOf { index ->
        val newNumber = numbers.drop(index + 1)
        getMaximumJoltage(newNumber, length - 1)
    }

    return "$maxDigit$subJoltage".toLong()
}