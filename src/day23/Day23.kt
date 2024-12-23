package day23

import utils.getAllPairs
import java.io.File

private val connections = File("src/day23/input.txt").readLines()
    .map { ConnectedComputers(computers = it.split("-").toSet()) }
    .toHashSet()

private val connectedComputers = HashMap<String, ConnectionsOfComputer>()

fun main() {
    connections.filter { it.hasOneTComputer() }.forEach { connection ->
        val firstComputer = connection.computers.first()
        val secondComputer = connection.computers.last()

        if (firstComputer.startsWith("t")) {
            addComputerToTComputer(tComputer = firstComputer, computer = secondComputer)
        }
        if (secondComputer.startsWith("t")) {
            addComputerToTComputer(tComputer = secondComputer, computer = firstComputer)
        }
    }

    val triples = connectedComputers.toList().flatMap { (key, value) ->
        value.connectedComputers.toList().getAllPairs()
            .map { (first, second) -> setOf(first, second) }
            .filter {
                val connectedComputers = ConnectedComputers(it)
                connectedComputers in connections
            }
            .map {
                ConnectedComputers(it + key)
            }
    }.map { it.computers }.toSet()

    triples.forEach {
        println(it)
    }

    println(triples.count())
}

private fun addComputerToTComputer(tComputer: String, computer: String) {
    connectedComputers.getOrPut(tComputer) { ConnectionsOfComputer(tComputer) }
        .addComputer(computer)
}

private data class ConnectionsOfComputer(
    val computer: String,
    val connectedComputers: MutableSet<String> = mutableSetOf()
) {
    fun addComputer(computer: String) = connectedComputers.add(computer)
}

private data class ConnectedComputers(
    val computers: Set<String>
) {
    fun hasOneTComputer(): Boolean {
        return computers.any { it.startsWith("t") }
    }
}