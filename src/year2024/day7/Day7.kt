package year2024.day7

import java.io.File

private val lines = File("src/year2024.day7/input.txt").readLines()

fun main() {
    val sum = lines
        .map { line ->
            val parts = line.split(": ")
            val result = parts.first().toLong()
            val numbers = parts.last().split(" ").map { it.toLong() }
            EquationTemplate(result, numbers)
        }.filter { verifyEquation(it) }
        .sumOf { it.result }

    println(sum)
}

data class EquationTemplate(
    val result: Long,
    val numbers: List<Long>,
)

fun verifyEquation(equation: EquationTemplate): Boolean {
    val firstNumber = equation.numbers.first()
    val otherNumbers = equation.numbers.drop(1)
    val possibleResults = otherNumbers.fold(listOf(firstNumber)) { possibleResults, number ->
        possibleResults.flatMap { result ->
            listOf(
                result + number,
                result * number,
                (result.toString() + number.toString()).toLong()
            )
        }
    }

    return equation.result in possibleResults
}