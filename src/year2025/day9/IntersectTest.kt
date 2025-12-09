package year2025.day9

import utils.intRangeIntersect

fun main() {
    println((1..10).intRangeIntersect(10..12))
    println((1..10).intRangeIntersect(11..12))
    println((1..10).intRangeIntersect(5..8))
    println((1..10).intRangeIntersect(0..2))
    println((1..10).intRangeIntersect(0..12))
}