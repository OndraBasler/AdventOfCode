package utils

val Long.numberOfDigits: Int get() = this.toString().count()
val Long.isEven: Boolean get() = (this % 2) == 0L
val Int.isEven: Boolean get() = (this % 2) == 0