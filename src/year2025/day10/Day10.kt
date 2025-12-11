package year2025.day10

import utils.flipMatrix
import java.io.File


private val machines = File("src/year2025/day10/test.txt").readLines().map { line ->
    val lightConfigRegex = Regex("\\[(.+)]")
    val joltageRegex = Regex("\\{(.+)}")
    val buttonRegex = Regex("\\(([^)]*)\\)")

    Machine(
        lightJoltages = joltageRegex.find(line)?.groupValues[1]!!.split(",").map { it.toInt() },
        buttons = buttonRegex.findAll(line).map { it.groupValues[1] }.toList().map {
            Button(it.split(",").map { it.toInt() })
        },
        targetConfiguration = LightConfiguration(lightConfigRegex.find(line)!!.groupValues[1]),
    )
}

private val splitConfigCache = hashMapOf(
    SplitConfig(1, 1) to listOf(listOf(1))
)

// part1
// part2
fun main() {
    val sum = machines.sumOf {
        ButtonClickSolver(it).solve()
    }
    println("part1: $sum")

    val sum2 = machines.sumOf {
        JoltageSolver(it).solve().also { println(it) }
    }
    println("part2: $sum2")
}

private class JoltageSolver(val machine: Machine) {

    val sums = machine.lightJoltages
    val rowsWithResult = machine.buttons.map {
        List(machine.numberOfLights) { index ->
            if (index in it.lightIndexes) 1 else 0
        }
    }.flipMatrix().mapIndexed { index, row ->
        RowWithSum(row, sums[index])
    }

    fun solve(): Int {
        val initialSolution = Solution(List(machine.buttons.size) { null })

        val solutions = rowsWithResult.fold(listOf(initialSolution)) { solutions, rowWithSum ->
            val sum = rowWithSum.sum

            solutions.mapNotNull { solution ->
                val calculatedRest = solution.list.zip(rowWithSum.row).fold(0) { s, pair ->
                    val (x, coef) = pair
                    val product = if (x == null) 0 else x * coef
                    s + product
                }
                val semiSum = sum - calculatedRest
                if (semiSum < 0) {
                    null
                } else {
                    val newSolutionIndexes = rowWithSum.row.withIndex().filter { (index, value) ->
                        value != 0 && solution.list[index] == null
                    }.map { it.index }

                    if (newSolutionIndexes.isNotEmpty()) {
                        val splits = calculateSplits(SplitConfig(semiSum, newSolutionIndexes.count()))
                        splits.map { split ->
                            val solutionList = solution.list.toMutableList()
                            newSolutionIndexes.zip(split).forEach { (index, value) ->
                                solutionList[index] = value
                            }
                            Solution(solutionList)
                        }
                    } else {
                        listOf(solution)
                    }
                }
            }.flatten()
        }

        return solutions.minOf { it.getSize() }
    }
}

private class ButtonClickSolver(val machine: Machine) {
    var step = 0
    val hashMap = mutableMapOf(
        LightConfiguration(List(machine.numberOfLights) { false }) to 0
    )

    fun solve(): Int {
        while (true) {
            step += 1
            val nextGeneration = hashMap.keys.flatMap { configuration ->
                machine.buttons.map { button ->
                    configuration.clickButton(button)
                }
            }.toSet().minus(hashMap.keys)
            if (nextGeneration.contains(machine.targetConfiguration)) {
                return step
            } else {
                hashMap.putAll(nextGeneration.associateWith { step })
            }
        }
    }
}

private data class Machine(
    val targetConfiguration: LightConfiguration,
    val buttons: List<Button>,
    val lightJoltages: List<Int>,
) {
    val numberOfLights = lightJoltages.count()
}

private data class Button(
    val lightIndexes: List<Int>
)

private data class LightConfiguration(
    val turnedOnLights: List<Boolean>
) {
    constructor(config: String) : this(
        config.map { it == '#' }
    )

    fun clickButton(button: Button): LightConfiguration {
        val buttonSwitches = List(turnedOnLights.size) { index ->
            index in button.lightIndexes
        }
        return LightConfiguration(
            buttonSwitches.zip(turnedOnLights).map { (a, b) -> a.xor(b) }
        )
    }
}

private fun calculateSplits(config: SplitConfig): List<List<Int>> {
    val cache = splitConfigCache.get(config)
    if (cache != null) return cache

    val result = if (config.splitCount == 1) {
        listOf(listOf(config.sum))
    } else {
        List(config.sum + 1) { num ->
            val newConfig = SplitConfig(sum = config.sum - num, splitCount = config.splitCount - 1)
            calculateSplits(newConfig).map { listOf(num) + it }
        }.flatten()
    }

    splitConfigCache[config] = result
    return result
}

private data class SplitConfig(
    val sum: Int,
    val splitCount: Int
)

private data class Solution(
    val list: List<Int?>,
) {
    fun getSize() = list.filterNotNull().sumOf { it }
}

private data class RowWithSum(
    val row: List<Int>,
    val sum: Int,
)