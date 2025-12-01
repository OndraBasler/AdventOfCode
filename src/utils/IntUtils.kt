package utils

val Long.numberOfDigits: Int get() = this.toString().count()
val Long.isEven: Boolean get() = (this % 2) == 0L
val Int.isEven: Boolean get() = (this % 2) == 0

/**
 * @return unsigned result of modulo operation. The result is in range from 0 inclusive to [divisor] exclusive
 */
fun Int.unsignedModule(divisor: Int) = ((this % divisor) + divisor) % divisor