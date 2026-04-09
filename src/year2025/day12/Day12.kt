package year2025.day12

import java.io.File


private val nodes = File("src/year2025/day11/input.txt").readLines().map { line ->
    val regex = Regex("(\\w+)x(\\w+): (.+)")

    val values = regex.find(line)!!.groupValues.drop(1)
    GridConfig(
        width = values[0].toInt(),
        height = values[1].toInt(),
        numbersOfShapes = values[2].split(" ").map { it.toInt() }
    )
}

// part1 782
// part2 401398751986160
fun main() {
    nodes.forEach {
        println(it)
    }
}

data class GridConfig(
    val width: Int,
    val height: Int,
    val numbersOfShapes: List<Int>,
)