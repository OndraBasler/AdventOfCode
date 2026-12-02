package year2026.day2

import java.io.File

private val trainingGround = "roygbvroygbv"
private val stepMap = HashMap<Char, HashMap<Char, Int>>()
private val instructionTypes = "roygbv".toList()
private val preprocessedOrdering = "rvbgyo"

fun main() {
    val instructions = part2Instructions()
    println(instructions)

    for (start in instructionTypes) {
        for (end in instructionTypes) {
            val indexOfFirst = trainingGround.indexOfFirst { it == start }
            val indexOfEnd = trainingGround.drop(indexOfFirst + 1).indexOfFirst { it == end } + indexOfFirst + 1
            stepMap[start] = stepMap.getOrDefault(start, HashMap()).apply {
                put(end, indexOfEnd - indexOfFirst)
            }
        }
    }

    var start = 'r'
    var sum = 0
    instructions.forEach { instruction ->
        sum += stepMap[start]!![instruction] ?: 0

        start = instruction
    }

    println(stepMap)
    println(sum)
}

fun part1Instructions() = File("src/year2026/day2/input.txt").readLines().first().toList()
fun part2Instructions() = File("src/year2026/day2/input.txt").readLines().first().toList().sortedBy { char ->
    preprocessedOrdering.indexOfFirst { it == char }
}
