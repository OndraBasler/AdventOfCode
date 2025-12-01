package year2024.day25

import java.io.File

const val SCHEME_HEIGHT = 7
const val SCHEME_WIDTH = 5

private val keysAndLocks = File("src/year2024/day25/input.txt").readLines().map { it.toList() }
    .windowed(SCHEME_HEIGHT, SCHEME_HEIGHT + 1)
    .map { scheme ->
        if (scheme.first().all { it == '.' }) {
            Key(scheme)
        } else {
            Lock(scheme)
        }
    }

private val keys = keysAndLocks.filterIsInstance<Key>()
private val locks = keysAndLocks.filterIsInstance<Lock>()

fun main() {
    val compatiblePairsCount = keys.sumOf { key ->
        locks.count { lock ->
            isCompatible(lock, key)
        }
    }

    println(compatiblePairsCount)
}

private fun isCompatible(lock: Lock, key: Key): Boolean {
    return List(SCHEME_WIDTH) { index ->
        lock.getPinHeight(index) + key.getPinHeight(index) <= SCHEME_HEIGHT
    }.all { it }
}

private sealed interface KeyOrLock {
    val scheme: List<List<Char>>

    fun getPin(n: Int): List<Char> {
        return List(SCHEME_HEIGHT) {
            scheme[it][n]
        }
    }

    fun getPinHeight(n: Int): Int {
        return getPin(n).count { it == '#' }
    }
}

private class Key(
    override val scheme: List<List<Char>>
) : KeyOrLock

private class Lock(
    override val scheme: List<List<Char>>
) : KeyOrLock