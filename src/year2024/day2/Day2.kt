package year2024.day2

import java.io.File
import kotlin.math.abs

fun main() {
    println(computeSafeReportsCount())
    println(computeSafeReportsCountWithException())
}

fun computeSafeReportsCount(): Int {
    return lines().count { report ->
        isSafe(report)
    }
}

// brute force solution
fun computeSafeReportsCountWithException(): Int {
    return lines().count { report ->
        val isSafe = isSafe(report)

        if (!isSafe) {
            (0..report.lastIndex).any { index ->
                isSafe(report.toMutableList().apply { removeAt(index) })
            }
        } else {
            true
        }
    }
}

private fun isSafe(report: List<Int>): Boolean {
    if (report[0] == report[1]) return false
    val firstStep = (report[0] - report[1]) / abs(report[0] - report[1])
    return report.zipWithNext { a, b -> a - b }.all {
        firstStep * it in 1..3
    }
}


private fun lines(): List<List<Int>> {
    return File("src/year2024/day2/reports.txt")
        .readLines()
        .map { line ->
            line.split(" ").map { it.toInt() }
        }
}