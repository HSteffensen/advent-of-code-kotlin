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

    typealias INPUT = Map<Pair<Int, Int>, Trace>

    fun parseInput(input: String): INPUT =
        input
            .trim()
            .lines()
            .withIndex()
            .flatMap { (y, line) ->
                line.withIndex().map { (x, c) ->
                    (x to y) to Trace.entries.first { it.char == c }
                }
            }.toMap()

    fun MutableMap<Pair<Int, Int>, Trace>.deduceDamagedTraces(): Boolean {
        var updated = false
        for ((x, y) in this.filterValues { it == Trace.DAMAGED }.keys) {
            val upConnected = getOrDefault(x to y - 1, Trace.OBSTRUCTION).connectionDown
            val downConnected = getOrDefault(x to y + 1, Trace.OBSTRUCTION).connectionUp
            val leftConnected = getOrDefault(x - 1 to y, Trace.OBSTRUCTION).connectionRight
            val rightConnected = getOrDefault(x + 1 to y, Trace.OBSTRUCTION).connectionLeft
            val forceConnection = listOf(upConnected, downConnected, leftConnected, rightConnected).count { it ?: false } == 2
            val allowConnection = listOf(upConnected, downConnected, leftConnected, rightConnected).count { it ?: true } == 2
            if (forceConnection) {
                put(
                    x to y,
                    if (upConnected ?: false) {
                        if (downConnected ?: false) {
                            Trace.VERTICAL
                        } else if (leftConnected ?: false) {
                            Trace.UP_LEFT
                        } else {
                            Trace.UP_RIGHT
                        }
                    } else if (downConnected ?: false) {
                        if (leftConnected ?: false) {
                            Trace.DOWN_LEFT
                        } else {
                            Trace.DOWN_RIGHT
                        }
                    } else {
                        Trace.HORIZONTAL
                    },
                )
                updated = true
            } else if (allowConnection) {
                put(
                    x to y,
                    if (upConnected ?: true) {
                        if (downConnected ?: true) {
                            Trace.VERTICAL
                        } else if (leftConnected ?: true) {
                            Trace.UP_LEFT
                        } else {
                            Trace.UP_RIGHT
                        }
                    } else if (downConnected ?: true) {
                        if (leftConnected ?: true) {
                            Trace.DOWN_LEFT
                        } else {
                            Trace.DOWN_RIGHT
                        }
                    } else {
                        Trace.HORIZONTAL
                    },
                )
                updated = true
            }
        }
        return updated
    }

    fun Map<Pair<Int, Int>, Trace>.printTime(): Long =
        entries.sumOf { (pos, trace) -> trace.printTime.toLong() * (1L + 1000L * pos.first.toLong() + pos.second.toLong()) }

    fun Map<Pair<Int, Int>, Trace>.prettyString(): String {
        val minX = keys.minOf { it.first }
        val maxX = keys.maxOf { it.first }
        val minY = keys.minOf { it.second }
        val maxY = keys.maxOf { it.second }
        return (minY..maxY).joinToString("\n") { y -> (minX..maxX).joinToString("") { x -> getValue(x to y).char.toString() } } + "\n"
    }

    fun solve1(input: INPUT): String {
        val grid = input.toMutableMap()
        while (grid.deduceDamagedTraces()) {
            // keep deducing damaged traces until none update
        }
        return grid.printTime().toString()
    }

    fun solve2(input: INPUT): String {
        TODO()
    }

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
        listOf("""input""" to "answer")
}
