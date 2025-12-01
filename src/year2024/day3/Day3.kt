package year2024.day3

import java.io.File

private val regex = Regex("mul\\((\\d{1,3}),(\\d{1,3})\\)")
private val firstEnabledSectorRegex = Regex("^([\\s\\S]*?)(?=don't\\(\\)|do\\(\\))")
private val enabledSectorRegex = Regex("do\\(\\)([\\s\\S]*?)(?=don't\\(\\)|do\\(\\))")
private val lastEnabledSectorRegex = Regex("do\\(\\)(?![\\s\\S]*?(don't\\(\\)|do\\(\\)))([\\s\\S]*)$")

private val test1 = "xmul(2,4)%&mul[3,7]!@^do_not_mul(5,5)+mul(32,64]then(mul(11,8)mul(8,5))"
private val test2 = "xmul(2,4)&mul[3,7]!^don't()_mul(5,5)+mul(32,64](mul(11,8)undo()?mul(8,5))"
private val fileString = File("src/year2024.day3/muls.txt").readText()

fun main() {
    val result = findEnabledSectors(fileString).sumOf { findMulsAndComputeIn(it) }

    println(result)
}

fun findEnabledSectors(text: String = test2): List<String> = buildList {
    firstEnabledSectorRegex.findAll(text).map { it.value }.let { addAll(it) }
    addAll(enabledSectorRegex.findAll(text).map { it.groupValues.last() })
    lastEnabledSectorRegex.findAll(text).map { it.groupValues.last() }.let { addAll(it)}
}

fun findMulsAndComputeIn(text: String): Long {
    return regex.findAll(text).sumOf { match ->
        match.groupValues[1].toLong() * match.groupValues[2].toLong()
    }
}