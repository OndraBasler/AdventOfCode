package day17

import java.io.File

private val regex = Regex("Register A: (\\d+)\\nRegister B: (\\d+)\\nRegister C: (\\d+)\\n\\nProgram: (.+)")
private val text = File("src/day17/input.txt").readText()
var registerA: Long = 0
var registerB: Long = 0
var registerC: Long = 0
var pointer = 0
val output = mutableListOf<Long>()

fun main() {
    val result = regex.find(text)!!
    registerA = result.groupValues[1].toLong()
    registerB = result.groupValues[2].toLong()
    registerC = result.groupValues[3].toLong()
    val sequence = result.groupValues[4].split(",").map { it.toInt() }

    while(pointer < sequence.lastIndex) {
        val literalOperand = sequence[pointer + 1]
        val comboOperand = getComboOperand(literalOperand)
        getInstruction(sequence[pointer]).invoke(literalOperand, comboOperand)
    }

    println(output.joinToString(","))
}

fun getInstruction(value:Int): (Int, Long) -> Unit {
    return when(value) {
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

fun adv(literalOperand: Int, comboOperand: Long){
    registerA = registerA shr comboOperand.toInt()
    pointer += 2
}

fun bxl(literalOperand: Int, comboOperand: Long){
    registerB = registerB xor literalOperand.toLong()
    pointer += 2
}

fun bst(literalOperand: Int, comboOperand: Long) {
    registerB = comboOperand and 7
    pointer += 2
}

fun jnz(literalOperand: Int, comboOperand: Long){
    if (registerA == 0L) {
        pointer += 2
    }else {
        pointer = literalOperand
    }
}

fun bxc(literalOperand: Int, comboOperand: Long) {
    registerB = registerB xor registerC
    pointer += 2
}

fun out(literalOperand: Int, comboOperand: Long) {
    output.add(comboOperand and 7L)
    pointer += 2
}

fun bdv(literalOperand: Int, comboOperand: Long) {
    registerB = registerA shr comboOperand.toInt()
    pointer += 2
}

fun cdv(literalOperand: Int, comboOperand: Long) {
    registerC = registerA shr comboOperand.toInt()
    pointer += 2
}

fun getComboOperand(pointer: Int): Long {
    return when (pointer) {
        4 -> registerA
        5 -> registerB
        6 -> registerC
        else -> pointer.toLong()
    }
}