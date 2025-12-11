package year2025.day10

import java.io.File


private val machines = File("src/year2025/day10/input.txt").readLines().map { line ->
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

    fun solve(): Int {
        return 0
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