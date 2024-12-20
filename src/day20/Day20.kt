package day20

import utils.Position
import utils.findPositionsInMatrix
import java.io.File

private val map = File("src/day20/input.txt").readLines().map { it.toList() }
private val width = map.first().size
private val height = map.size

private val track = mutableListOf<TrackPosition>()
private const val FREE_SPACE = '.'
private const val WALL_SPACE = '#'
private const val END_SPACE = 'E'
private const val START_SPACE = 'S'
private val freeSpaces = listOf(FREE_SPACE, START_SPACE, END_SPACE).toCharArray()

private val shortcutSizes = mutableMapOf<Int,Int>()

fun main() {
    val startPosition = map.findPositionsInMatrix { START_SPACE == it }.first().toTrackPosition()
    val endPosition = map.findPositionsInMatrix { END_SPACE == it }.first().toTrackPosition()

    prepareTrack(startPosition, endPosition)

    track.forEachIndexed { index, trackPosition ->
        val shortcuts = trackPosition.getPositionsAround().filter { it.isOfType(WALL_SPACE) }
            .flatMap {
                it.getPositionsAround().filter { it.isInBounds() && it.isOfType(*freeSpaces) && it != trackPosition}
            }.filter { freeTrackPosition ->
                track.indexOf(freeTrackPosition) - index > 2
            }
        trackPosition.shortcuts.addAll(shortcuts)
    }

    track.forEach { trackPosition ->
        trackPosition.shortcuts.forEach { shortcutPosition ->
            val size = track.indexOf(shortcutPosition) - track.indexOf(trackPosition) - 2
            shortcutSizes[size] = shortcutSizes.getOrDefault(size, 0) + 1
        }
    }

    println(shortcutSizes.filterKeys { it >= 100 }.values.sum())
}

private fun prepareTrack(startPosition: TrackPosition, endPosition: TrackPosition) {
    var currentPosition = startPosition
    track.add(currentPosition)
    while (currentPosition != endPosition) {
        currentPosition = currentPosition.getPositionsAround()
            .first { it.isOfType(*freeSpaces) && it !in track }
        track.add(currentPosition)
    }
}

fun TrackPosition.getPositionsAround(): Set<TrackPosition> {
    return setOf(TrackPosition(x, y - 1), TrackPosition(x + 1, y), TrackPosition(x, y + 1), TrackPosition(x - 1, y))
}

private fun getSpace(position: TrackPosition): Char {
    return map[position.y][position.x]
}

private fun TrackPosition.isOfType(vararg chars: Char): Boolean {
    return getSpace(this) in chars
}


private fun TrackPosition.isInBounds(): Boolean {
    return x in 0..<width && y in 0..<height
}


data class TrackPosition(
    val x: Int,
    val y: Int
) {
    val shortcuts = mutableSetOf<TrackPosition>()
}

fun Position.toTrackPosition() = TrackPosition(x, y)