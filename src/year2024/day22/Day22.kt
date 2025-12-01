package year2024.day22

import java.io.File

private val secrets = File("src/year2024/day22/input.txt").readLines().map { it.toLong() }

private val secretHashMap = HashMap<Long, Long>()
private val secretSequenceHashMap = HashMap<Long, SequenceHashMap>()

fun main() {
    secrets.forEach { secret ->
        val sequenceHashMap = secretSequenceHashMap.getOrPut(secret) { SequenceHashMap() }
        generateSequence(secret) { hashMethod(it) }.take(2000).map { it % 10 }.windowed(5).forEach { sequence ->
            val changeSequence = sequence.windowed(2).map { pair ->
                pair.last().toInt() - pair.first().toInt()
            }.let {
                ChangeSequence(it)
            }
            if (sequenceHashMap.hashMap[changeSequence] == null) {
                sequenceHashMap.hashMap[changeSequence] = sequence.last().toInt()
            }
        }
    }

    val maxSequence = secretSequenceHashMap.flatMap { (key, value) ->
        value.hashMap.keys
    }.toSet().maxBy { sequence ->
        getSequenceValue(sequence)
    }

    println(getSequenceValue(maxSequence))
    println(maxSequence)
}

private fun getSequenceValue(sequence: ChangeSequence) = secretSequenceHashMap.toList().sumOf { (key, sequenceHashMap) ->
    sequenceHashMap.hashMap.getOrDefault(sequence, 0)
}

private data class SequenceHashMap(
    val hashMap: HashMap<ChangeSequence, Int> = HashMap()
)

private data class ChangeSequence(
    val list: List<Int>
)

private fun hashMethod(value: Long): Long {
    val hash = secretHashMap[value]
    if (hash != null) return hash
    val result1 = ((value shl 6) xor value) % 16777216
    val result2 = ((result1 shr 5) xor result1) % 16777216
    return (((result2 * 2048) xor result2) % 16777216).also {
        secretHashMap[value] = it
    }
}