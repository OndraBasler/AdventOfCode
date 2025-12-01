package year2024.day5

import java.io.File

private val lines = File("src/year2024/day5/input.txt").readLines()

fun main() {
    val rulesPart = lines.takeWhile { it.isNotBlank() }
    val updatesPart = lines.reversed().takeWhile { it.isNotBlank() }
    val rulesReversed = rulesPart.map { rule ->
        val sides = rule.split('|')
        Rule(sides.last().toInt(), sides.first().toInt())
    }

    val updates = updatesPart.map { update ->
        update.split(",").map { it.toInt() }
    }

    val (inOrderUpdates, outOfOrderUpdates) = checkUpdates(updates, rulesReversed)
    println(outOfOrderUpdates)

    val orderedUpdates = outOfOrderUpdates.map {
        val update = it.toMutableList()

        for (index in 0..update.lastIndex) {
            while(!verifyPositionOfNumber(index, update, rulesReversed)) {}
        }
        update
    }

    val (newInOrderUpdates, newOutOfOrderUpdates) = checkUpdates(orderedUpdates, rulesReversed)
    println(newInOrderUpdates)
    println(newOutOfOrderUpdates)

    val sum = sumMiddleNumbers(inOrderUpdates)
    val sum2 = sumMiddleNumbers(orderedUpdates)

    println("Initially ordered updates sum $sum")
    println("Correcly ordered updates sum $sum2")
}

private fun sumMiddleNumbers(inOrderUpdates: List<List<Int>>) =
    inOrderUpdates.sumOf { update ->
        val indexOfMiddleNumber = (update.count() - 1) / 2
        update[indexOfMiddleNumber]
    }

private fun checkUpdates(
    updates: List<List<Int>>,
    rulesReversed: List<Rule>
) = updates.partition { update ->
    update.forEachIndexed { index, number ->
        update.subList(index, update.size).forEach { previousNumber ->
            val checkedRules = Rule(number, previousNumber)
            if (checkedRules in rulesReversed) {
                return@partition false
            }
        }
    }
    return@partition true
}

private fun verifyPositionOfNumber(
    index: Int,
    update: MutableList<Int>,
    rulesReversed: List<Rule>
): Boolean {
    for (checkedUpdateIndex in (index + 1)..update.lastIndex) {
        val checkedNumber = update[checkedUpdateIndex]
        if (Rule(update[index], checkedNumber) in rulesReversed) {
            update.remove(checkedNumber)
            update.add(index, checkedNumber)
            return false
        }
    }
    return true
}

data class Rule(val first: Int, val last: Int)