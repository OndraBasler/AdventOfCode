package year2025.day11

import java.io.File


private val nodes = File("src/year2025/day11/input.txt").readLines().map { line ->
    val nodeRegex = Regex("(\\w+)")

    val result = nodeRegex.findAll(line).toList()
    Node(result[0].groups.first()!!.value, result.drop(1).map { it.groups.first()!!.value })
}

private val nodesMap = HashMap(nodes.associateBy { it.id })

// part1 782
// part2 401398751986160
fun main() {
    println("part1: ${PathInNodes("you", "out").walk()}")

    val svrToDac = PathInNodes("svr", "dac").walk()
    val svrToFft = PathInNodes("svr", "fft").walk()
    val dacToFft = PathInNodes("dac", "fft").walk()
    val fftToDac = PathInNodes("fft", "dac").walk()
    val fftToOut = PathInNodes("fft", "out").walk()
    val dacToOut = PathInNodes("dac", "out").walk()

    val svrDacFftOut = (svrToDac * dacToFft * fftToOut) + (svrToFft * fftToDac * dacToOut)

    println("part2: $svrDacFftOut")
}

private class PathInNodes(
    val startId: String,
    val endId: String,
) {

    fun walk(): Long {
        val visitsToEnd = mutableListOf<NodeVisit>()

        var currentLevel = listOf(NodeVisit(startId, 1))

        while (currentLevel.isNotEmpty()) {
            val nextLevel = currentLevel.map { nodeVisit ->
                nodeVisit.node.outputs.map { id ->
                    NodeVisit(id, nodeVisit.pathCount)
                }
            }.flatten().groupBy { it.nodeId }.map { (id, nodeVisitsForId) ->
                NodeVisit(id, nodeVisitsForId.sumOf { it.pathCount })
            }

            val exit = nextLevel.find { it.nodeId == endId }
            if (exit != null) {
                visitsToEnd.add(exit)
            }

            currentLevel = nextLevel
        }

        return visitsToEnd.sumOf { it.pathCount }
    }
}

private data class Node(
    val id: String,
    val outputs: List<String>
)

private data class NodeVisit(
    val nodeId: String,
    val pathCount: Long,
) {
    val node: Node
        get() = nodesMap.getOrElse(nodeId) {
            Node(nodeId, listOf())
        }
}