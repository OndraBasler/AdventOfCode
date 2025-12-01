package year2024.day9

import java.io.File

private val lines = File("src/year2024.day9/input.txt").readLines()

fun main() {
    val result = findCheckSumForPart2()

    println(result)
}

private fun findCheckSumForPart2() = Sequence { FillTheHole(lines.first().map { it.toString().toLong() }) }.sum()

@Suppress("unused")
private fun findCheckSumForPart1() = Sequence { RowIterator(lines.first().map { it.toString().toInt() }) }
    .mapIndexed { index, i -> (index * i).toLong() }
    .sum()


/**
 * Iterates files from the end and either moves them to the hole or leaves them where they are.
 * For each file returns sum of products of file id and index for all blocks in file.
 */
class FillTheHole(private val fileSystem: List<Long>) : Iterator<Long> {
    /**
     * files (containing more blocks) at their positions
     */
    private val files = fileSystem.filterIndexed { index, _ -> index % 2 == 0 }

    /**
     * files (containing more blocks) at their positions
     */
    private val holes = fileSystem.filterIndexed { index, _ -> index % 2 == 1 }

    private val complexHoles = (listOf(0L) + fileSystem).windowed(2, 2)
        .map { it.sum() }
        .scan(0L) { startIndex, size -> startIndex + size }.drop(1)
        .zip(holes)
        .map { (startIndex, size) -> Hole(size, startIndex) }
        .toMutableList()

    private var index = files.lastIndex

    override fun hasNext(): Boolean = index >= 0

    override fun next(): Long {
        val fileSize = files[index]
        val filterId = index
        val holeMaxIndex = filterId - filterId.mod(2)

        val holeIndex = (0..holeMaxIndex).indexOfFirst { fileSize <= complexHoles[it].size }

        return if (holeIndex == -1) {
            // there isn't space big enough for this file, it stays where it is
            val startingIndex = findIndexOfFileBlock(index)
            List(fileSize.toInt()) { blockIndex ->
                (startingIndex + blockIndex) * filterId
            }.sum()
        } else {
            // file is going to be moved to the hole, hole gets smaller and moves
            val hole = complexHoles[holeIndex]
            val startingIndex = hole.startingIndex
            complexHoles[holeIndex] = hole.copy(size = hole.size - fileSize, startingIndex = startingIndex + fileSize)
            List(fileSize.toInt()) { blockIndex ->
                (startingIndex + blockIndex) * filterId
            }.sum()
        }.also {
            index--
        }
    }

    private fun findIndexOfFileBlock(indexOfFile: Int): Long {
        val indexInFileSystem = indexOfFile * 2
        return fileSystem.subList(0, indexInFileSystem).sum()
    }
}

private data class Hole(
    val size: Long,
    val startingIndex: Long,
)

/**
 * Iterator for part 1
 */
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

    private val isAtEmptyPosition: Boolean get() = leftIndex % 2 == 1
}