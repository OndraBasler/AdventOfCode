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
private val moveInDepthMemo = HashMap<MoveInDepth, Long>()

private const val ROBOTS_WITH_KEYPADS = 25

// I tried 262043514238150
// I tried 214254343955156
// I tried 214254343955156
fun main() {
    setupPads()

    val sum = codes.sumOf { code ->
        val complexity = getInstructionsForNumpad(code)
            .applyKeyPadInstructions()

        println(complexity)

        val product = code.removeSuffix("A").toInt() * complexity.min()
        product
    }

    println(sum)
}

private fun Set<Path>.applyKeyPadInstructions(): Set<Long> {
    return map { path ->
        val code = path.path
        "A$code".windowed(2).sumOf { list ->
            val start = list.first()
            val end = list.last()
            getComplexityInDepthMemorized(MoveInDepth(start, end, 1))
        }
    }.toSet()
}

private data class MoveInDepth(
    val start: Char,
    val end: Char,
    val level: Int
) {
    fun toMove() = Move(start, end)
}

private fun getComplexityInDepthMemorized(moveInDepth: MoveInDepth): Long {
    val cachedComplexity = moveInDepthMemo[moveInDepth]
    if (cachedComplexity != null) return cachedComplexity

    return getComplexityInDepth(moveInDepth).also {
        moveInDepthMemo[moveInDepth] = it
    }
}

private fun getComplexityInDepth(moveInDepth: MoveInDepth): Long {
    val codes = navigateAndPressOnKeyPad(moveInDepth.toMove())
    if (moveInDepth.level == ROBOTS_WITH_KEYPADS) return codes.minOf { it.path.length.toLong() }

    return codes.minOf { code ->
        "A${code.path}".windowed(2).sumOf { list ->
            val start = list.first()
            val end = list.last()
            getComplexityInDepthMemorized(MoveInDepth(start, end, moveInDepth.level + 1))
        }
    }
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
        val newStart = Position(startPosition.x + 1, startPosition.y)
        val newStartChar = getButtonOnKeyPad(newStart)
        paths.addAll(
            navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove(">")
        )
    } else if (startPosition.x > endPosition.x) {
        // <
        val newStart = Position(startPosition.x - 1, startPosition.y)
        val newStartChar = getButtonOnKeyPad(newStart)
        if (newStartChar != '.') {
            paths.addAll(
                navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove("<")
            )
        }
    }

    if (startPosition.y < endPosition.y) {
        // v
        val newStart = Position(startPosition.x, startPosition.y + 1)
        val newStartChar = getButtonOnKeyPad(newStart)
        if (newStartChar != '.') {
            paths.addAll(
                navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove("v")
            )
        }
    } else if (startPosition.y > endPosition.y) {
        // ^
        val newStart = Position(startPosition.x, startPosition.y - 1)
        val newStartChar = getButtonOnKeyPad(newStart)
        paths.addAll(
            navigateAndPressOnKeyPad(Move(newStartChar, move.end)).appendMove("^")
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
        val newStart = Position(startPosition.x + 1, startPosition.y)
        val newStartChar = getButtonOnNumPad(newStart)
        paths.addAll(
            navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove(">")
        )
    } else if (startPosition.x > endPosition.x) {
        // <
        val newStart = Position(startPosition.x - 1, startPosition.y)
        val newStartChar = getButtonOnNumPad(newStart)
        if (newStartChar != '.') {
            paths.addAll(
                navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove("<")
            )
        }
    }

    if (startPosition.y < endPosition.y) {
        // v
        val newStart = Position(startPosition.x, startPosition.y + 1)
        val newStartChar = getButtonOnNumPad(newStart)
        if (newStartChar != '.') {
            paths.addAll(
                navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove("v")
            )
        }
    } else if (startPosition.y > endPosition.y) {
        // ^
        val newStart = Position(startPosition.x, startPosition.y - 1)
        val newStartChar = getButtonOnNumPad(newStart)
        paths.addAll(
            navigateAndPressOnNumpad(Move(newStartChar, move.end)).appendMove("^")
        )
    }

    moveOnNumPadMemo[move] = paths
    return paths
}
