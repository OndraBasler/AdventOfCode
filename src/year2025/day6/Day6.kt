package year2025.day6

import utils.flipMatrix
import java.io.File

private val lines = File("src/year2025/day6/input.txt").readLines()

// part1 6171290547579
// part2 8811937976367
fun main() {
    val result = solvePart2()
    println(result)
}

private fun solvePart2(): Long {
    val processedLines = lines

    val operations = processedLines.last()
        .split(Regex(" +"))
        .filter { it.isNotBlank() }
    val numbersInLines = processedLines
        .dropLast(1)
        .map { it.toList() }
        .flipMatrix()
        .map { it.joinToString("") }

    var result = 0L
    var operationIndex = 0
    var operation = operations[operationIndex]
    var semiResult = when(operation) {
        "*" -> 1L
        else -> 0L
    }

    numbersInLines.forEach { line ->
        if (line.isBlank()) {
            operationIndex++
            result += semiResult
            if (operationIndex <= operations.lastIndex) {
                operation = operations[operationIndex]
            }
            semiResult = when(operation) {
                "*" -> 1L
                else -> 0L
            }
        } else {
            val number = line.filter { !it.isWhitespace() }.toLong()
            when(operation) {
                "*" -> semiResult *= number
                else -> semiResult += number
            }
        }
    }

    result += semiResult
    return result
}

private fun solvePart1(): Long {
    val processedLines = lines.map { line ->
        line.split(Regex(" +")).filter { it.isNotBlank() }
    }
    val numbersInLines = processedLines
        .dropLast(1)
        .map { line -> line.map { it.toLong() } }
        .flipMatrix()

    val operations = processedLines.last()

    return operations.mapIndexed { index, operation ->
        val numbers = numbersInLines[index]
        when (operation) {
            "+" -> numbers.sum()
            "*" -> numbers.fold(1L) { a, b -> a * b }
            else -> error("Unsupported operation!")
        }
    }.sum()
}