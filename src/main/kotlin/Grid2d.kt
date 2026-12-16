package com.hsteffensen

data class Pos2d(
    val x: Long,
    val y: Long,
) {
    constructor(x: Int, y: Int) : this(x.toLong(), y.toLong())

    fun step(direction: Direction4) = move(direction.dx, direction.dy)

    fun step(direction: Direction8) = move(direction.dx, direction.dy)

    fun move(
        dx: Long,
        dy: Long,
    ) = Pos2d(x + dx, y + dy)

    fun vectorTo(otherPos: Pos2d) = Pos2d(x - otherPos.x, y - otherPos.y)

    fun neighbors4(): Collection<Pos2d> = Direction4.entries.map { step(it) }

    fun neighbors8(): Collection<Pos2d> = Direction8.entries.map { step(it) }
}

enum class Direction4(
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
}

enum class Direction8(
    val dx: Long,
    val dy: Long,
) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0),
    UP_LEFT(-1, -1),
    UP_RIGHT(1, -1),
    DOWN_LEFT(-1, 1),
    DOWN_RIGHT(1, 1),
}

class Grid2d<T>(
    private val map: Map<Pos2d, T>,
) : Map<Pos2d, T> {
    val minX by lazy { map.keys.minOf { it.x } }
    val maxX by lazy { map.keys.maxOf { it.x } }
    val minY by lazy { map.keys.minOf { it.y } }
    val maxY by lazy { map.keys.maxOf { it.y } }

    fun prettyString(f: (T?) -> String): String =
        (minY..maxY).joinToString("\n") { y ->
            (minX..maxX).joinToString("") { x -> f(map[Pos2d(x, y)]) }
        }

    fun prettyString(f: (Pos2d, T?) -> String): String =
        (minY..maxY).joinToString("\n") { y ->
            (minX..maxX).joinToString("") { x ->
                val pos = Pos2d(x, y)
                f(pos, map[pos])
            }
        }

    override val size: Int
        get() = map.size
    override val keys: Set<Pos2d>
        get() = map.keys
    override val values: Collection<T>
        get() = map.values
    override val entries: Set<Map.Entry<Pos2d, T>>
        get() = map.entries

    override fun isEmpty(): Boolean = map.isEmpty()

    override fun containsKey(key: Pos2d): Boolean = map.containsKey(key)

    override fun containsValue(value: T): Boolean = map.containsValue(value)

    override fun get(key: Pos2d): T? = map[key]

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

        fun build() = Grid2d(grid)
    }
}
