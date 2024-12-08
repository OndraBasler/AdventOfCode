package utils

fun gcd(x: Int, y: Int): Int {
    var a = x
    var b = y
    while (b != 0) {
        val temp = b
        b = a.rem(b)
        a = temp
    }
    return a
}
