package year2026.day3

import java.io.File

fun main() {
    println(SquareCounter("test1.txt").count() == 30)
    println(SquareCounter("test2.txt").count() == 5)
    println(SquareCounter("test3.txt").count() == 2)
    println(GeneralSquareCounter("test4.txt").count() == 196)
    println(GeneralSquareCounter("test5.txt").count() == 5)

    println(SquareCounter("input.txt").count())
    println(GeneralSquareCounter("input.txt").count())
}


class GeneralSquareCounter(fileName: String) {
    val grid = File("src/year2026/day3/$fileName").readLines().map { it.toList() }

    fun count(): Int {
        var sum = 0
        for (lineIndex in grid.indices) {
            val line = grid[lineIndex]
            for (cellIndex in line.indices) {
                sum += findAllSquares(lineIndex, cellIndex)
            }
        }

        return sum
    }

    private fun findAllSquares(lineIndex: Int, cellIndex: Int): Int {
        val cell = grid[lineIndex][cellIndex]
        if (cell != '#') return 0
        val line = grid[lineIndex]

        val maxSumOfLengths = grid.lastIndex - lineIndex

        if (maxSumOfLengths == 0) return 0

        var count = 0
        for (sum in 1..maxSumOfLengths) {
            val yMax = minOf(sum, cellIndex)
            for (y in 0..yMax) {
                val x = sum - y

                if (
                    x > 0 &&
                    cellIndex + x <= line.lastIndex
                    && grid[lineIndex + y][cellIndex + x] == '#'
                    && grid[lineIndex + sum][cellIndex + x - y] == '#'
                    && grid[lineIndex + x][cellIndex - y] == '#'
                ) {
                    count++
                }
            }
        }

        return count
    }
}


class SquareCounter(fileName: String) {
    val grid = File("src/year2026/day3/$fileName").readLines().map { it.toList() }

    fun count(): Int {
        var sum = 0
        for (lineIndex in grid.indices) {
            val line = grid[lineIndex]
            for (cellIndex in line.indices) {
                sum += findAllSquares(lineIndex, cellIndex)
            }
        }

        return sum
    }

    private fun findAllSquares(lineIndex: Int, cellIndex: Int): Int {
        val cell = grid[lineIndex][cellIndex]
        if (cell != '#') return 0
        val line = grid[lineIndex]

        val maxSize = minOf(grid.lastIndex - lineIndex, line.lastIndex - cellIndex)

        if (maxSize == 0) return 0

        var count = 0
        for (size in 1..maxSize) {
            if (
                grid[lineIndex + size][cellIndex + size] == '#'
                && grid[lineIndex + size][cellIndex] == '#'
                && grid[lineIndex][cellIndex + size] == '#'
            ) {
                count++
            }
        }

        return count
    }
}

