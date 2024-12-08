package utils

data class Vector2d(
    val x: Int,
    val y: Int
) {
    operator fun minus(other: Vector2d): Vector2d {
        return Vector2d(x = x - other.x, y = y - other.y)
    }

    operator fun plus(other: Vector2d): Vector2d {
        return Vector2d(x = x + other.x, y = y + other.y)
    }

    operator fun div(multiplier: Int): Vector2d {
        return Vector2d(x = x / multiplier, y = y / multiplier)
    }
}