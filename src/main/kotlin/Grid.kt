package com.hsteffensen

data class Pos2d(
    val x: Long,
    val y: Long,
) {
    constructor(x: Int, y: Int) : this(x.toLong(), y.toLong())

    fun step(direction: Direction2d4) = step(direction.dx, direction.dy)

    fun step(
        dx: Long,
        dy: Long,
    ) = Pos2d(x + dx, y + dy)

    fun neighbors4(): Collection<Pos2d> =
        listOf(step(Direction2d4.UP), step(Direction2d4.DOWN), step(Direction2d4.LEFT), step(Direction2d4.RIGHT))
}

enum class Direction2d4(
    val dx: Long,
    val dy: Long,
) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0),
    ;

    val singleChar = name.first().toString()

    val opposite
        get() =
            when (this) {
                UP -> DOWN
                DOWN -> UP
                LEFT -> RIGHT
                RIGHT -> LEFT
            }

    val orthogonals
        get() =
            when (this) {
                UP, DOWN -> setOf(LEFT, RIGHT)
                LEFT, RIGHT -> setOf(UP, DOWN)
            }
}

class Grid<T>(
    val grid: Map<Pos2d, T>,
) {
    val minX by lazy { grid.keys.minOf { it.x } }
    val maxX by lazy { grid.keys.maxOf { it.x } }
    val minY by lazy { grid.keys.minOf { it.y } }
    val maxY by lazy { grid.keys.maxOf { it.y } }

    fun neighbors8(pos: Pos2d): Set<Pos2d> =
        (-1..1)
            .flatMap { dx ->
                (-1..1).mapNotNull { dy ->
                    Pos2d((pos.x + dx), (pos.y + dy))
                        .takeIf { dx != 0 || dy != 0 }
                }
            }.toSet()

    fun prettyString(f: (T?) -> String): String =
        (minY..maxY).joinToString("\n") { y ->
            (minX..maxX).joinToString("") { x -> f(grid[Pos2d(x, y)]) }
        }

    fun prettyString(f: (Pos2d, T?) -> String): String =
        (minY..maxY).joinToString("\n") { y ->
            (minX..maxX).joinToString("") { x ->
                val pos = Pos2d(x, y)
                f(pos, grid[pos])
            }
        }

    companion object {
        fun <T> build(f: Builder<T>.() -> Unit) = Builder<T>().apply(f).build()
    }

    class Builder<T> {
        private val grid: MutableMap<Pos2d, T> = mutableMapOf()

        fun set(
            x: Long,
            y: Long,
            value: T,
        ) {
            grid[Pos2d(x, y)] = value
        }

        fun set(
            x: Int,
            y: Int,
            value: T,
        ) {
            grid[Pos2d(x.toLong(), y.toLong())] = value
        }

        fun set(
            pos: Pos2d,
            value: T,
        ) {
            grid[pos] = value
        }

        fun build() = Grid(grid)
    }
}
