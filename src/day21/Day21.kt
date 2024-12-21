package day21

import utils.Position
import java.io.File

private val numpad = "789\n456\n123\n.0A".split("\n").map { it.toList() }
private val keypad = ".^A\n<v>".split("\n").map { it.toList() }
private val codes = File("src/day21/input.txt").readLines()

private val numPadPositions = HashMap<Char, Position>()
private val keyPadPositions = HashMap<Char, Position>()

private val moveOnNumPadMemo = HashMap<Move, Set<Path>>()
private val moveOnKeyPadMemo = HashMap<Move, Set<Path>>()

fun main() {
    setupPads()

    val sum = codes.map { code ->
        val path = getInstructionsForNumpad(code)
            .getInstructionForKeypadAndFilter()
            .getInstructionForKeypadAndFilter()

        val product = code.removeSuffix("A").toInt() * path.first().path.length
        product
    }.sum()

    println(sum)
}

private fun Set<Path>.getInstructionForKeypadAndFilter(): Set<Path> {
    val paths = flatMap { path -> getInstructionsForKeypad(path.path) }.toSet()
    val min = paths.minOf { it.path.length }
    return paths.filter { it.path.length == min }.toSet()
}

private fun setupPads() {
    numpad.forEachIndexed { y, line ->
        line.forEachIndexed { x, char ->
            numPadPositions[char] = Position(x, y)
        }
    }
    keypad.forEachIndexed { y, line ->
        line.forEachIndexed { x, char ->
            keyPadPositions[char] = Position(x, y)
        }
    }
}

private fun getInstructionsForKeypad(code: String): Set<Path> {
    return "A$code".windowed(2).map { list ->
        val start = list.first()
        val end = list.last()
        navigateAndPressOnKeyPad(Move(start, end))
    }.fold(setOf(Path(""))) { paths, move ->
        paths.flatMap { path ->
            move.map {
                path.appendEnd(it.path)
            }
        }.toSet()
    }
}

private fun getInstructionsForNumpad(code: String): Set<Path> {
    return "A$code".windowed(2).map { list ->
        val start = list.first()
        val end = list.last()
        navigateAndPressOnNumpad(Move(start, end))
    }.fold(setOf(Path(""))) { paths, move ->
        paths.flatMap { path ->
            move.map {
                path.appendEnd(it.path)
            }
        }.toSet()
    }
}

private data class Move(
    val start: Char,
    val end: Char
)

private data class Path(
    val path: String
) {
    fun appendStart(moves: String): Path {
        return Path(moves + path)
    }

    fun appendEnd(moves: String): Path {
        return Path(path + moves)
    }
}

private fun Set<Path>.appendMove(move: String): Set<Path> {
    return map { path: Path ->
        path.appendStart(move)
    }.toSet()
}

private fun getButtonOnNumPad(position: Position): Char {
    return numpad[position.y][position.x]
}

private fun getButtonOnKeyPad(position: Position): Char {
    return keypad[position.y][position.x]
}

private fun navigateAndPressOnKeyPad(move: Move): Set<Path> {
    val cachedPaths = moveOnKeyPadMemo[move]
    if (cachedPaths != null) return cachedPaths

    val startPosition = keyPadPositions[move.start]!!
    val endPosition = keyPadPositions[move.end]!!

    if (move.start == move.end) {
        return setOf(Path("A"))
    }

    val paths = mutableSetOf<Path>()

    if (startPosition.x < endPosition.x) {
        // >
        val newStart = Position(endPosition.x, startPosition.y)
        val newStartChar = getButtonOnKeyPad(newStart)
        val moves = List(endPosition.x - startPosition.x) { '>' }.joinToString("")
        paths.addAll(
            navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove(moves)
        )
    } else if (startPosition.x > endPosition.x) {
        // <
        val newStart = Position(endPosition.x, startPosition.y)
        val newStartChar = getButtonOnKeyPad(newStart)
        if (newStartChar != '.') {
            val moves = List(startPosition.x - endPosition.x) { '<' }.joinToString("")
            paths.addAll(
                navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove(moves)
            )
        }
    }

    if (startPosition.y < endPosition.y) {
        // v
        val newStart = Position(startPosition.x, endPosition.y)
        val newStartChar = getButtonOnKeyPad(newStart)
        if (newStartChar != '.') {
            val moves = List(endPosition.y - startPosition.y) { 'v' }.joinToString("")
            paths.addAll(
                navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove(moves)
            )
        }
    } else if (startPosition.y > endPosition.y) {
        // ^
        val newStart = Position(startPosition.x, endPosition.y)
        val newStartChar = getButtonOnKeyPad(newStart)
        val moves = List(startPosition.y - endPosition.y) { '^' }.joinToString("")
        paths.addAll(
            navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove(moves)
        )
    }

    moveOnKeyPadMemo[move] = paths
    return paths
}


private fun navigateAndPressOnNumpad(move: Move): Set<Path> {
    val cachedPaths = moveOnNumPadMemo[move]
    if (cachedPaths != null) return cachedPaths

    val startPosition = numPadPositions[move.start]!!
    val endPosition = numPadPositions[move.end]!!

    if (move.start == move.end) {
        return setOf(Path("A"))
    }

    val paths = mutableSetOf<Path>()

    if (startPosition.x < endPosition.x) {
        // >
        val newStart = Position(endPosition.x, startPosition.y)
        val newStartChar = getButtonOnNumPad(newStart)
        val moves = List(endPosition.x - startPosition.x) { '>' }.joinToString("")
        paths.addAll(
            navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove(moves)
        )
    } else if (startPosition.x > endPosition.x) {
        // <
        val newStart = Position(endPosition.x, startPosition.y)
        val newStartChar = getButtonOnNumPad(newStart)
        val moves = List(startPosition.x - endPosition.x) { '<' }.joinToString("")
        if (newStartChar != '.') {
            paths.addAll(
                navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove(moves)
            )
        }
    }

    if (startPosition.y < endPosition.y) {
        // v
        val newStart = Position(startPosition.x, endPosition.y)
        val newStartChar = getButtonOnNumPad(newStart)
        val moves = List(endPosition.y - startPosition.y) { 'v' }.joinToString("")
        if (newStartChar != '.') {
            paths.addAll(
                navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove(moves)
            )
        }
    } else if (startPosition.y > endPosition.y) {
        // ^
        val newStart = Position(startPosition.x, endPosition.y)
        val newStartChar = getButtonOnNumPad(newStart)
        val moves = List(startPosition.y - endPosition.y) { '^' }.joinToString("")
        paths.addAll(
            navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove(moves)
        )
    }

    moveOnNumPadMemo[move] = paths
    return paths
}
