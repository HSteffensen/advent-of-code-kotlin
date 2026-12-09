package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day09) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day09 {
    const val DAY: Int = 9

    enum class Trace(
        val char: Char,
        val printTime: Int,
        val connectionUp: Boolean?,
        val connectionDown: Boolean?,
        val connectionLeft: Boolean?,
        val connectionRight: Boolean?,
    ) {
        OBSTRUCTION('#', 0, false, false, false, false),
        DAMAGED('.', 0, null, null, null, null),
        VERTICAL('|', 2, true, true, false, false),
        HORIZONTAL('-', 3, false, false, true, true),
        DOWN_RIGHT('F', 5, false, true, false, true),
        DOWN_LEFT('7', 7, false, true, true, false),
        UP_RIGHT('L', 11, true, false, false, true),
        UP_LEFT('J', 13, true, false, true, false),
    }

    typealias TraceGrid = Map<Pair<Int, Int>, Trace>

    fun parseInput(input: String): TraceGrid =
        input
            .trim()
            .lines()
            .withIndex()
            .flatMap { (y, line) ->
                line.withIndex().map { (x, c) ->
                    (x to y) to Trace.entries.first { it.char == c }
                }
            }.toMap()

    fun MutableMap<Pair<Int, Int>, Trace>.possibleTraces(pos: Pair<Int, Int>): Collection<Trace> {
        val currentTrace = getOrDefault(pos, Trace.OBSTRUCTION)
        if (currentTrace != Trace.DAMAGED) return setOf(currentTrace)

        val (x, y) = pos
        val upConnected = getOrDefault(x to y - 1, Trace.OBSTRUCTION).connectionDown
        val downConnected = getOrDefault(x to y + 1, Trace.OBSTRUCTION).connectionUp
        val leftConnected = getOrDefault(x - 1 to y, Trace.OBSTRUCTION).connectionRight
        val rightConnected = getOrDefault(x + 1 to y, Trace.OBSTRUCTION).connectionLeft
        val candidates = mutableSetOf(Trace.VERTICAL, Trace.HORIZONTAL, Trace.DOWN_RIGHT, Trace.DOWN_LEFT, Trace.UP_RIGHT, Trace.UP_LEFT)
        if (upConnected == true) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.DOWN_LEFT, Trace.DOWN_RIGHT))
        }
        if (upConnected == false) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.UP_LEFT, Trace.UP_RIGHT))
        }
        if (downConnected == true) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.UP_LEFT, Trace.UP_RIGHT))
        }
        if (downConnected == false) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.DOWN_LEFT, Trace.DOWN_RIGHT))
        }
        if (leftConnected == true) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.UP_RIGHT, Trace.DOWN_RIGHT))
        }
        if (leftConnected == false) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.UP_LEFT, Trace.DOWN_LEFT))
        }
        if (rightConnected == true) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.UP_LEFT, Trace.DOWN_LEFT))
        }
        if (rightConnected == false) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.UP_RIGHT, Trace.DOWN_RIGHT))
        }
        return candidates
    }

    fun TraceGrid.deduceDamagedTraces(): TraceGrid {
        val grid = this.toMutableMap()
        var updated = true
        while (updated) {
            updated = false
            for (pos in grid.filterValues { it == Trace.DAMAGED }.keys) {
                val newTrace = grid.possibleTraces(pos).singleOrNull()
                if (newTrace != null) {
                    grid[pos] = newTrace
                    updated = true
                }
            }
        }
        return grid
    }

    fun Map<Pair<Int, Int>, Trace>.printTime(): Long =
        entries.sumOf { (pos, trace) -> trace.printTime.toLong() * (1L + 1000L * pos.first.toLong() + pos.second.toLong()) }

    fun Map<Pair<Int, Int>, Trace>.prettyString(): String {
        if (isEmpty()) return ""
        val minX = keys.minOf { it.first }
        val maxX = keys.maxOf { it.first }
        val minY = keys.minOf { it.second }
        val maxY = keys.maxOf { it.second }
        return (minY..maxY).joinToString("\n") { y ->
            (minX..maxX).joinToString("") { x ->
                getOrDefault(x to y, Trace.DAMAGED).char.toString()
            }
        } +
            "\n"
    }

    fun solve1(input: TraceGrid): String = input.deduceDamagedTraces().printTime().toString()

    enum class Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT,
    }

    private fun traceFromDirections(
        fromDirection: Direction,
        toDirection: Direction,
    ): Trace =
        when (val directions = setOf(fromDirection, toDirection)) {
            setOf(Direction.UP, Direction.DOWN) -> Trace.VERTICAL

            setOf(Direction.LEFT, Direction.RIGHT) -> Trace.HORIZONTAL

            setOf(Direction.DOWN, Direction.RIGHT) -> Trace.DOWN_RIGHT

            setOf(Direction.DOWN, Direction.LEFT) -> Trace.DOWN_LEFT

            setOf(Direction.UP, Direction.RIGHT) -> Trace.UP_RIGHT

            setOf(Direction.UP, Direction.LEFT) -> Trace.UP_LEFT

            else -> throw IllegalStateException(
                "Impossible set of directions during loop search $directions",
            )
        }

    fun TraceGrid.searchForLoop(
        pos: Pair<Int, Int>,
        fromDirection: Direction,
        visited: Map<Pair<Int, Int>, Trace>,
        allLoopPositions: Set<Pair<Int, Int>>,
    ): Map<Pair<Int, Int>, Trace>? {
//        println(visited.prettyString())
        val (x, y) = pos
        val currentTrace = getOrDefault(pos, Trace.OBSTRUCTION)

        val neighborDirections =
            when (currentTrace) {
                Trace.OBSTRUCTION -> return null
                Trace.DAMAGED -> Direction.entries
                Trace.VERTICAL -> listOf(Direction.UP, Direction.DOWN)
                Trace.HORIZONTAL -> listOf(Direction.LEFT, Direction.RIGHT)
                Trace.DOWN_RIGHT -> listOf(Direction.DOWN, Direction.RIGHT)
                Trace.DOWN_LEFT -> listOf(Direction.DOWN, Direction.LEFT)
                Trace.UP_RIGHT -> listOf(Direction.UP, Direction.RIGHT)
                Trace.UP_LEFT -> listOf(Direction.UP, Direction.LEFT)
            }
        if (fromDirection !in neighborDirections) return null
        if (pos in visited) {
            return if (visited.keys == allLoopPositions) {
                visited
            } else {
                null
            }
        }
        val newDirections = (neighborDirections - fromDirection)
        for (toDirection in newDirections) {
            val neighborPos =
                when (toDirection) {
                    Direction.UP -> x to y - 1
                    Direction.DOWN -> x to y + 1
                    Direction.LEFT -> x - 1 to y
                    Direction.RIGHT -> x + 1 to y
                }
            val newFromDirection =
                when (toDirection) {
                    Direction.UP -> Direction.DOWN
                    Direction.DOWN -> Direction.UP
                    Direction.LEFT -> Direction.RIGHT
                    Direction.RIGHT -> Direction.LEFT
                }
            val searchResult =
                searchForLoop(
                    neighborPos,
                    newFromDirection,
                    visited + (pos to traceFromDirections(fromDirection, toDirection)),
                    allLoopPositions,
                )
            if (searchResult != null) {
                // full loop has been found
                return searchResult
            }
        }
        return null
    }

    fun TraceGrid.deduceSingleLoop(): TraceGrid {
        val startPos = entries.first { it.value == Trace.DOWN_RIGHT }.key
        val result =
            searchForLoop(startPos, Direction.DOWN, emptyMap(), filterValues { it != Trace.OBSTRUCTION }.keys)
        checkNotNull(result) { "Failed to find a loop from $startPos beginning rightward" }
        return result
    }

    fun solve2(input: TraceGrid): String =
        input
            .deduceDamagedTraces()
            .deduceSingleLoop()
            .printTime()
            .toString()

    val EXAMPLES_1 =
        listOf(
            """...#..
......
F...F.
L..7..
......
...#..
""" to "290521",
            """F-7
|#|
L-J
""" to "50104",
            """..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
""" to "1853455",
        )

    val EXAMPLES_2 =
        listOf(
//            """F-7
// |#|
// L-J
// """ to "50104",
            """...#..
......
F...F.
L..7..
......
...#..
""" to "662985",
            """..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
""" to "2663193",
        )
}
