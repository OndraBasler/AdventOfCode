package year2024.day16

import utils.Position
import utils.findPositionsInMatrix
import java.io.File

private val map = File("src/year2024.day16/input.txt").readLines().map { it.toList() }
val startPosition = map.findPositionsInMatrix { 'S' == it }.first()
val endPosition = map.findPositionsInMatrix { 'E' == it }.first()
val allPositions = map.findPositionsInMatrix { it in setOf('S', 'E', '.') }

private val nodes = HashMap<NodeKey, Node>()

fun main() {
    createGraph()
    walkGraph()
    collectResults()
}

private fun collectResults() {
    val endNodeMinScore = getEndNodeMinScore()
    println(endNodeMinScore)

    val optimalNodes = mutableSetOf<NodeKey>()

    var nodeKeys = Orientation.entries.mapNotNull { nodes[NodeKey(endPosition, it)] }
        .filter { it.score == endNodeMinScore }.map { it.key }

    while (nodeKeys.isNotEmpty()) {
        optimalNodes.addAll(nodeKeys)
        nodeKeys = nodeKeys.flatMap { nodes[it]?.previousNodes.orEmpty() }
    }

    println(optimalNodes.distinctBy { it.position }.count())
}

private fun createGraph() {
    val nodeKeys = allPositions.flatMap { position ->
        Orientation.entries.map { orientation ->
            val key = NodeKey(position, orientation)
            nodes[key] = key.toInitialNode()
            key
        }
    }

    nodeKeys.forEach { nodeKey ->
        val movedPosition = nodeKey.position.move(nodeKey.orientation)
        val orientationsNextToMe = listOf(1, 3)
            .map { it + nodeKey.orientation.ordinal }
            .map { Orientation.entries[it % 4] }
        nodes[nodeKey]?.apply {
            nodeInFront = nodes[NodeKey(movedPosition, nodeKey.orientation)]?.key
            nodesAround = orientationsNextToMe.map { NodeKey(nodeKey.position, it) }
        }
    }
}

private fun walkGraph() {
    val startNodeKey = NodeKey(startPosition, Orientation.RIGHT)

    var steps = listOf(Step(startNodeKey, null, 0))

    while (steps.isNotEmpty()) {
        steps = steps.flatMap { (nodeKey, previousNodeKey, newScore) ->
            val node = nodes[nodeKey]!!
            val goOn = when {
                getEndNodeMinScore() < newScore -> false
                newScore < node.score -> {
                    node.score = newScore
                    node.previousNodes = setOfNotNull(previousNodeKey)
                    true
                }

                newScore == node.score -> {
                    node.previousNodes += listOfNotNull(previousNodeKey)
                    true
                }

                else -> false
            }
            if (goOn) {
                buildList {
                    node.nodeInFront?.let { add(Step(it, nodeKey, newScore + 1)) }
                    node.nodesAround.forEach { add(Step(it, nodeKey, newScore + 1000)) }
                }
            } else {
                listOf()
            }
        }
    }
}

private fun getEndNodeMinScore(): Int {
    return Orientation.entries.map {
        NodeKey(endPosition, it)
    }.minOf {
        nodes[it]!!.score
    }
}

private data class Step(
    val nodeKey: NodeKey,
    val previousNodeKey: NodeKey?,
    val newScore: Int
)

private data class NodeKey(
    val position: Position,
    val orientation: Orientation,
) {
    fun toInitialNode() = Node(position, orientation)
}

private data class Node(
    val position: Position,
    val orientation: Orientation,
) {
    val key = NodeKey(position, orientation)
    var score = Int.MAX_VALUE
    var previousNodes = setOf<NodeKey>()
    var nodeInFront: NodeKey? = null
    var nodesAround: List<NodeKey> = listOf()
}

private fun Position.move(orientation: Orientation): Position {
    return when (orientation) {
        Orientation.UP -> Position(x, y - 1)
        Orientation.RIGHT -> Position(x + 1, y)
        Orientation.DOWN -> Position(x, y + 1)
        Orientation.LEFT -> Position(x - 1, y)
    }
}

private enum class Orientation {
    UP,
    RIGHT,
    DOWN,
    LEFT;
}