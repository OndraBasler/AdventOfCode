package year2026.day4

import java.io.File


fun main() {
    println(InstructionsGuesser("test.txt").sum() == 16)
    println(InstructionsGuesser("test2.txt", oneGiantBarcode = true).sum() == 16)
    println(InstructionsGuesser("input.txt").sum())
    println(InstructionsGuesser("input.txt", oneGiantBarcode = true).sum())
}

private class InstructionsGuesser(fileName: String, oneGiantBarcode: Boolean = false) {
    val lines = File("src/year2026/day4/$fileName").readLines()
    val barcodes = if (oneGiantBarcode) {
        listOf(lines.joinToString(""))
    } else {
        lines
    }

    fun sum(): Int {
        return barcodes.sumOf {
            calculateInstructionLength(it)
        }
    }

    private fun calculateInstructionLength(barcode: String): Int {
        for (length in 1..barcode.length) {
            if (verifyInstructionLength(barcode, length)) return length
        }

        return barcode.length
    }

    private fun verifyInstructionLength(barcode: String, length: Int): Boolean {
        val stamps = barcode.windowed(length, length, true)
        for (index in 0..<length) {
            val charsOnIndex = stamps.map { it.getOrElse(index) { '?' } }.filterNot { it == '?' }.toSet()
            if (charsOnIndex.count() > 1) {
                return false
            }
        }

        return true
    }
}