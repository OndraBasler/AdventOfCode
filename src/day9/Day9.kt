package day9

import java.io.File

private val lines = File("src/day9/input.txt").readLines()

fun main() {
    val result = Sequence { RowIterator(lines.first().map { it.toString().toInt() }) }
        .mapIndexed { index, i -> (index * i).toLong() }
        .sum()

    println(result)
}

class RowIterator(private val fileSystem: List<Int>) : Iterator<Int> {
    private var leftIndex = 0
    private var leftSubIndex = 0

    private var rightIndex = fileSystem.lastIndex - fileSystem.lastIndex.mod(2)
    private var rightSubIndex = 0

    override fun hasNext(): Boolean {
        while (fileSystem[leftIndex] == 0) {
            leftIndex++
        }
        while (fileSystem[rightIndex] == 0) {
            rightIndex -= 2
        }

        return when {
            leftIndex < rightIndex -> true
            leftIndex == rightIndex -> leftSubIndex + rightSubIndex < fileSystem[leftIndex] // TODO not sure about equation
            else -> false
        }
    }

    override fun next(): Int {
        return if (isAtEmptyPosition) {
            computeFileId(rightIndex).also {
                moveLeftIndex()
                moveRightIndex()
            }
        } else {
            computeFileId(leftIndex).also {
                moveLeftIndex()
            }
        }
    }

    private fun computeFileId(index: Int): Int {
        return index / 2
    }

    private fun moveRightIndex() {
        if (rightSubIndex + 1 >= fileSystem[rightIndex]) {
            rightSubIndex = 0
            rightIndex -= 2
        } else {
            rightSubIndex++
        }
    }

    private fun moveLeftIndex() {
        if (leftSubIndex + 1 >= fileSystem[leftIndex]) {
            leftSubIndex = 0
            leftIndex++
        } else {
            leftSubIndex++
        }
    }

    val isAtEmptyPosition: Boolean get() = leftIndex % 2 == 1
}