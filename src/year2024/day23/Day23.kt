package year2024.day23

import utils.getAllPairs
import java.io.File

private val connections = File("src/year2024.day23/input.txt").readLines()
    .map { ConnectedComputers(computers = it.split("-").toSet()) }
    .toHashSet()

private val connectedComputers = HashMap<String, PartiallyConnectedComputers>()

fun main() {
    findAllConnectionsOfOneComputer()

    var tuples = composeInitialTriples()

    while (tuples.count() != 1) {
        tuples = tuples.flatMap { partiallyConnectedComputers ->
            partiallyConnectedComputers.possibleConnections.filter { computer ->
                partiallyConnectedComputers.connectedComputers.all { connectedComputer ->
                    ConnectedComputers(connectedComputer, computer) in connections
                }
            }.map { comp ->
                PartiallyConnectedComputers(
                    connectedComputers = partiallyConnectedComputers.connectedComputers + comp,
                    possibleConnections = partiallyConnectedComputers.possibleConnections.minus(comp).toMutableSet()
                )
            }
        }.distinctBy { it.connectedComputers }.toSet()
    }

    println(tuples.first().connectedComputers.sorted().joinToString(","))
}

private fun composeInitialTriples() = connectedComputers.toList().flatMap { (_, partialConnections) ->
    partialConnections.possibleConnections.toList().getAllPairs()
        .map { (first, second) -> setOf(first, second) }
        .filter {
            val connectedComputers = ConnectedComputers(it)
            connectedComputers in connections
        }
        .map {
            partialConnections.copy(
                connectedComputers = partialConnections.connectedComputers + it,
                possibleConnections = partialConnections.possibleConnections.minus(it).toMutableSet()
            )
        }
}.toSet()

private fun findAllConnectionsOfOneComputer() {
    connections.forEach { connection ->
        val firstComputer = connection.computers.first()
        val secondComputer = connection.computers.last()

        addComputerToComputer(firstComputer = firstComputer, computer = secondComputer)
        addComputerToComputer(firstComputer = secondComputer, computer = firstComputer)
    }
}

private fun addComputerToComputer(firstComputer: String, computer: String) {
    connectedComputers
        .getOrPut(firstComputer) { PartiallyConnectedComputers(firstComputer) }
        .addComputer(computer)
}

private data class PartiallyConnectedComputers(
    val connectedComputers: Set<String>,
    val possibleConnections: MutableSet<String> = mutableSetOf()
) {

    constructor(computer: String) : this(setOf(computer))

    fun addComputer(computer: String) = possibleConnections.add(computer)
}

private data class ConnectedComputers(
    val computers: Set<String>
) {
    constructor(firstComputer: String, secondComputer: String) : this(setOf(firstComputer, secondComputer))
}