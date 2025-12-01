package year2024.day13

import java.io.File
import java.math.BigInteger
import kotlin.time.measureTime

private val regex =
    Regex("Button A: X\\+(\\d+), Y\\+(\\d+)\\nButton B: X\\+(\\d+), Y\\+(\\d+)\\nPrize: X=(\\d+), Y=(\\d+)")
private val equations = File("src/year2024/day13/input.txt").readText()

fun main() {
    measureTime {
        regex.findAll(equations).map {
            SystemLinearEquations(
                Equation(
                    listOf(it.groupValues[1].toBigInteger(), it.groupValues[3].toBigInteger()),
                    it.groupValues[5].toBigInteger()
                ),
                Equation(
                    listOf(it.groupValues[2].toBigInteger(), it.groupValues[4].toBigInteger()),
                    it.groupValues[6].toBigInteger()
                ),
            )
                .fuckUpEquations() // Remove to get results for part1
                .solve()
        }.sumOf {
            when (it) {
                Result.NoSolution -> BigInteger.ZERO
                is Result.Solution -> 3.toBigInteger() * it.solution.first() + it.solution.last()
            }
        }.also {
            println(it)
        }
    }.also { println(it) }
}

private data class SystemLinearEquations(
    val ekv1: Equation,
    var ekv2: Equation,
) {
    fun solve(): Result {
        val mult1 = ekv1.coefs.first()
        val mult2 = ekv2.coefs.first()

        ekv1 * mult2
        ekv2 * mult1
        ekv2 -= ekv1

        if (ekv2.result % ekv2.coefs.last() != BigInteger.ZERO) return Result.NoSolution

        val y = ekv2.result / ekv2.coefs.last()
        val xTimesCoef = ekv1.result - (ekv1.coefs.last() * y)

        if (xTimesCoef % ekv1.coefs.first() != BigInteger.ZERO) return Result.NoSolution

        val x = xTimesCoef / ekv1.coefs.first()
        return Result.Solution(listOf(x, y))
    }

    fun fuckUpEquations(): SystemLinearEquations {
        ekv1.fuckItUp()
        ekv2.fuckItUp()
        return this
    }
}

private sealed interface Result {
    data object NoSolution : Result
    data class Solution(val solution: List<BigInteger>) : Result
}

private data class Equation(
    var coefs: List<BigInteger>,
    var result: BigInteger,
) {
    operator fun times(multiplier: BigInteger) {
        coefs = coefs * multiplier
        result *= multiplier
    }

    operator fun minus(other: Equation): Equation {
        return Equation(
            coefs = coefs.zip(other.coefs).map { (i, j) -> i - j },
            result = result - other.result
        )
    }

    fun fuckItUp() {
        result += BigInteger("10000000000000")
    }
}

private operator fun List<BigInteger>.times(multiplier: BigInteger): List<BigInteger> {
    return map { it * multiplier }
}

private operator fun List<BigInteger>.div(divider: BigInteger): List<BigInteger> {
    return map { it / divider }
}
