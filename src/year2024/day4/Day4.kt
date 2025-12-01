package year2024.day4

import java.io.File

private val xmasPhrases = listOf("XMAS", "SAMX")
private val masPhrases = listOf("MAS", "SAM")
private val lists = File("src/year2024/day4/input.txt").readLines().map { it.toList() }

fun main() {
    val crossword = Crossword(lists)
    val xMas = Xmas(lists)
    println(xMas.findXes())
}

private fun getOccurencesIn(crossword: Crossword) = listOf(
    crossword.getRowStrings().sumOf { findAll(it) },
    crossword.getColumnStrings().sumOf { findAll(it) },
    crossword.mainDiagonal.diagonalStrings().sumOf { findAll(it) },
    crossword.otherDiagonal.diagonalStrings().sumOf { findAll(it) }
)

private fun findAll(it: String) = it.windowed(4).count { it in xmasPhrases }

class Xmas(
    private val arrays: List<List<Char>>,
) {
    private val width = arrays.first().size
    private val height = arrays.size

    fun findXes(): Int {
        return collectSquareDiagonals().count { it.containsX() }
    }

    fun collectSquareDiagonals(): List<SquareDiagonals> {
        return List(height - 2) { rowIndex ->
            List(width - 2) { columnIndex ->
                SquareDiagonals(
                    mainDiagonal = List(3) { index -> arrays[rowIndex + index][columnIndex + index] }.joinToString(""),
                    otherDiagonal = List(3) { index -> arrays[rowIndex + 2 - index][columnIndex + index] }.joinToString("")
                )
            }
        }.flatten()
    }
}

data class SquareDiagonals(
    private val mainDiagonal: String,
    private val otherDiagonal: String
) {
    fun containsX(): Boolean {
        return mainDiagonal in masPhrases && otherDiagonal in masPhrases
    }

}

class Crossword(
    private val arrays: List<List<Char>>,
) {
    private val width = arrays.first().size
    private val height = arrays.size

    val mainDiagonal = MainDiagonal()
    val otherDiagonal = OtherDiagonal()

    fun getRowStrings(): List<String> = arrays.map { it.joinToString("") }

    fun getColumnStrings(): List<String> = List(arrays.first().size) { columnIndex ->
        List(arrays.size) { rowIndex ->
            arrays[rowIndex][columnIndex]
        }.joinToString("")
    }

    inner class OtherDiagonal {
        fun diagonalStrings(): List<String> {
            val list = List(height) { rowIndex ->
                diagonalString(0, rowIndex)
            }

            val list2 = List(width) { columnIndex ->
                diagonalString(columnIndex, arrays.lastIndex)
            }.drop(1)

            return list + list2
        }

        private fun diagonalString(x: Int, y: Int): String {
            return Sequence { iterateDiagonalAtIndex(x, y) }.joinToString("")
        }

        private fun iterateDiagonalAtIndex(x: Int, y: Int) = object : Iterator<Char> {
            var index = 0
            override fun hasNext(): Boolean {
                return x + index < width && y - index > -1
            }

            override fun next(): Char {
                if (!hasNext()) throw NoSuchElementException()
                return arrays[y - index][x + index].also {
                    index++
                }
            }
        }
    }

    inner class MainDiagonal {
        fun diagonalStrings(): List<String> {
            val list = List(height) { rowIndex ->
                diagonalString(0, rowIndex)
            }

            val list2 = List(width) { columnIndex ->
                diagonalString(columnIndex, 0)
            }.drop(1)

            return list + list2
        }

        private fun diagonalString(x: Int, y: Int): String {
            return Sequence { iterateDiagonalAtIndex(x, y) }.joinToString("")
        }

        private fun iterateDiagonalAtIndex(x: Int, y: Int) = object : Iterator<Char> {
            var index = 0
            override fun hasNext(): Boolean {
                return x + index < width && y + index < height
            }

            override fun next(): Char {
                if (!hasNext()) throw NoSuchElementException()
                return arrays[y + index][x + index].also {
                    index++
                }
            }
        }
    }
}