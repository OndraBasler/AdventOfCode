package year2024.day24

import java.io.File
import java.lang.Long

private val regex = Regex("\\w+")
private val lines = File("src/year2024.day24/input.txt").readLines()


fun main() {
    val initialValues = parseText()
    val gates = Gates(initialValues)
    val expectedSum = getExpectedSum(gates)

    println("z")
    val currentZ = gates.extractVariableBits('z')
    println(currentZ)


    println("expected sum")
    println(expectedSum)

    val expectedZbits = expectedSum.reversed().toList()
    val currentZbits = currentZ.reversed().toList()

    val differences = expectedZbits.zip(currentZbits).withIndex().filter { (index, pair) ->
        pair.first != pair.second
    }.map { it.index }

    println(differences)

    val allOperands = gates.collectAllOperandKeys(
        differences.map { "z" + it.toString().padStart(2, '0') }
    ).toSet()

    println(allOperands)
    println(gates.collectAllOperandKeys(listOf("x01")))

}

private fun getExpectedSum(gates: Gates): String {
    println("x")
    val x = gates.extractVariableBits('x')
    println(x)

    println("y")
    val y = gates.extractVariableBits('y')
    println(y)
    val expectedSum = (x.toLong(2) + y.toLong(2))

    return Long.toBinaryString(expectedSum)!!
}

private fun parseText(): HashMap<String, Operation> {
    val initialValues = HashMap<String, Operation>()
    lines.takeWhile { it.isNotBlank() }.map { it.split(": ") }.forEach {
        val key = it.first()
        val value = it.last().toInt()
        initialValues[key] = Operation(value)
    }
    lines.reversed().takeWhile { it.isNotBlank() }.map { regex.findAll(it).toList() }
        .forEach { matches ->
            initialValues[matches.last().value] = Operation(
                value = null,
                operationType = OperationType.entries.first { it.name == matches[1].value },
                operants = setOf(
                    matches[0].value,
                    matches[2].value,
                )
            )
        }

    return initialValues
}

private class Gates(
    private val values: HashMap<String, Operation> = HashMap()
) {
    fun collectAllOperandKeys(resultKeys: List<String>): List<String> {
        return resultKeys.flatMap { key ->
            getOperandKeys(key)
        }
    }

    private fun getOperandKeys(key: String): List<String> {
        val operation = values[key]!!
        return if (operation.operants.isNotEmpty()) {
            operation.operants.flatMap {
                getOperandKeys(it)
            } + key
        } else {
            listOf()
        }
    }


    fun getValueForOperation(key: String): Int {
        val operation = values[key]!!

        if (operation.value != null) return operation.value!!

        val operand1Key = operation.operants.first()
        val operand2Key = operation.operants.last()

        operation.value = operation.operationType!!.apply(
            first = getValueForOperation(operand1Key),
            second = getValueForOperation(operand2Key)
        )

        return operation.value!!
    }

    fun extractVariableBits(variable: Char): String {
        return generateSequence { variable }.withIndex()
            .map { (index, value) ->
                value + index.toString().padStart(2, '0')
            }.takeWhile { values.contains(it) }
            .map {
                getValueForOperation(key = it)
            }.joinToString("")
            .reversed()
    }
}

private data class Operation(
    var value: Int? = null,
    val operationType: OperationType? = null,
    val operants: Set<String> = setOf()
)

private enum class OperationType {
    AND,
    OR,
    XOR;

    fun apply(first: Int, second: Int): Int {
        return when (this) {
            AND -> first and second
            OR -> first or second
            XOR -> first xor second
        }
    }
}