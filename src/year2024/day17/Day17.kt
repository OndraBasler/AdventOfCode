package year2024.day17

import java.io.File

private val regex = Regex("Register A: (\\d+)\\nRegister B: (\\d+)\\nRegister C: (\\d+)\\n\\nProgram: (.+)")
private val text = File("src/year2024/day17/input.txt").readText()
val result = regex.find(text)!!
val sequence = result.groupValues[4].split(",").map { it.toInt() }
val output = mutableListOf<Long>()
var registerA: Long = 0
var registerB: Long = 0
var registerC: Long = 0
var pointer = 0

var outputPointer = sequence.lastIndex

private var registerAList = listOf(0L)

fun main() {
    while (outputPointer >= 0) {
        registerAList = registerAList.flatMap { oldRegA ->
            val regA = oldRegA * 8
            (0..7L).map { regB ->
                (regA + regB) to runTest(regA + regB)
            }.filter {
                it.second == sequence[outputPointer].toLong()
            }.map { it.first }
        }
        outputPointer--
    }

    println(registerAList.min())
}

private fun runTest(regA: Long): Long {
    registerA = regA
    registerB = 0L
    registerC = 0L
    pointer = 0
    output.clear()

    var resume = true
    while (resume) {
        val literalOperand = sequence[pointer + 1]
        val comboOperand = getComboOperand(literalOperand)
        resume = getInstruction(sequence[pointer]).invoke(literalOperand, comboOperand)
    }

    return output.first()
}

fun getInstruction(value: Int): (Int, Long) -> Boolean {
    return when (value) {
        0 -> ::adv
        1 -> ::bxl
        2 -> ::bst
        3 -> ::jnz
        4 -> ::bxc
        5 -> ::out
        6 -> ::bdv
        7 -> ::cdv
        else -> error("unsupported instruction $value")
    }
}

fun adv(literalOperand: Int, comboOperand: Long): Boolean {
    registerA = registerA shr comboOperand.toInt()
    pointer += 2
    return true
}

fun bxl(literalOperand: Int, comboOperand: Long): Boolean {
    registerB = registerB xor literalOperand.toLong()
    pointer += 2
    return true
}

fun bst(literalOperand: Int, comboOperand: Long): Boolean {
    registerB = comboOperand and 7
    pointer += 2
    return true
}

fun jnz(literalOperand: Int, comboOperand: Long): Boolean {
    if (registerA == 0L) {
        pointer += 2
    } else {
        pointer = literalOperand
    }
    return false
}

fun bxc(literalOperand: Int, comboOperand: Long): Boolean {
    registerB = registerB xor registerC
    pointer += 2
    return true
}

fun out(literalOperand: Int, comboOperand: Long): Boolean {
    output.add(comboOperand and 7L)
    pointer += 2
    return true
}

fun bdv(literalOperand: Int, comboOperand: Long): Boolean {
    registerB = registerA shr comboOperand.toInt()
    pointer += 2
    return true
}

fun cdv(literalOperand: Int, comboOperand: Long): Boolean {
    registerC = registerA shr comboOperand.toInt()
    pointer += 2
    return true
}

fun getComboOperand(pointer: Int): Long {
    return when (pointer) {
        4 -> registerA
        5 -> registerB
        6 -> registerC
        else -> pointer.toLong()
    }
}