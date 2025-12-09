package utils

import kotlin.math.min

infix fun ClosedRange<Int>.intRangeIntersect(other: ClosedRange<Int>): ClosedRange<Int>? {
    return when {
        other.start in this -> other.start..min(other.endInclusive, endInclusive)
        other.start < start && start <= other.endInclusive -> start..min(endInclusive, other.endInclusive)
        else -> null
    }
}

infix fun ClosedRange<Long>.rangeIntersect(other: ClosedRange<Long>): ClosedRange<Long>? {
    return when {
        other.start in this -> other.start..min(other.endInclusive, endInclusive)
        other.start < start && start <= other.endInclusive -> start..min(endInclusive, other.endInclusive)
        else -> null
    }
}

operator fun ClosedRange<Long>.minus(other: ClosedRange<Long>): ClosedRange<Long> {
    return when {
        other.start in this && other.start != start -> start..<other.start
        other.endInclusive in this && other.endInclusive != endInclusive -> (other.endInclusive + 1)..endInclusive
        else -> error("operation not supported!")
    }
}