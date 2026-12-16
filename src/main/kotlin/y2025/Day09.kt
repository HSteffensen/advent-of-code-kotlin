package com.hsteffensen.y2025

import com.hsteffensen.Grid2d
import com.hsteffensen.Pos2d
import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.min
import kotlin.time.measureTime

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day9) {
            val input = readInput(YEAR, DAY)

            measureTime {
                check(solve1(parseInput(EXAMPLE_1)) == ANSWER_1) { "Example 1 failed" }
            }.also { println("Part 1 example 1 finished in $it") }
            measureTime {
                println(solve1(parseInput(input)))
            }.also { println("Part 1 finished in $it") }

            measureTime {
                check(solve2(parseInput(EXAMPLE_1)) == ANSWER_2) { "Example 2 failed" }
            }.also { println("Part 2 example 1 finished in $it") }
            measureTime {
                println(solve2(parseInput(input)))
            }.also { println("Part 2 finished in $it") }
        }
    }

object Day9 {
    const val DAY: Int = 9

    fun parseInput(input: String): List<Pos2d> =
        input.trim().lines().map { line ->
            val (x, y) = line.split(",")
            Pos2d(x.toLong(), y.toLong())
        }

    fun solve1(input: List<Pos2d>): String {
        var largestFound = 0L
        for ((i, a) in input.withIndex()) {
            for (b in input.asSequence().drop(i + 1)) {
                val dx = (a.x - b.x).absoluteValue + 1
                val dy = (a.y - b.y).absoluteValue + 1
                val area = dx * dy
                largestFound = max(largestFound, area)
            }
        }
        return largestFound.toString()
    }

    enum class TileColor {
        RedCorner,
        GreenBorder,
    }

    fun solve2(input: List<Pos2d>): String {
        val tiles =
            Grid2d
                .build {
                    var currentCorner = input.last()
                    for (nextCorner in input) {
                        set(nextCorner, TileColor.RedCorner)
                        if (currentCorner.x == nextCorner.x) {
                            for (y in (min(currentCorner.y, nextCorner.y) + 1)..<max(currentCorner.y, nextCorner.y)) {
                                set(currentCorner.x, y, TileColor.GreenBorder)
                            }
                        } else if (currentCorner.y == nextCorner.y) {
                            for (x in (min(currentCorner.x, nextCorner.x) + 1)..<max(currentCorner.x, nextCorner.x)) {
                                set(x, currentCorner.y, TileColor.GreenBorder)
                            }
                        } else {
                            throw IllegalArgumentException("Connected lines are expected to share an axis")
                        }
                        currentCorner = nextCorner
                    }
                }

        var largestFound = 0L
        for ((i, a) in input.withIndex()) {
            for (b in input.asSequence().drop(i + 1)) {
                val dx = (a.x - b.x).absoluteValue + 1
                val dy = (a.y - b.y).absoluteValue + 1
                val area = dx * dy
                if (area > largestFound && tiles.allInside(a, b)) {
                    largestFound = area
                }
            }
        }
        return largestFound.toString()
    }

    fun Grid2d<TileColor>.allInside(
        a: Pos2d,
        b: Pos2d,
    ): Boolean {
        val x1 = min(a.x, b.x)
        val x2 = max(a.x, b.x)
        val y1 = min(a.y, b.y)
        val y2 = max(a.y, b.y)
        for ((borderX, borderY) in keys) {
            if (borderX in (x1 + 1)..<x2 && borderY in (y1 + 1)..<y2) return false
        }
        return true
    }

    const val EXAMPLE_1 = """7,1
11,1
11,7
9,7
9,5
2,5
2,3
7,3
"""

    const val ANSWER_1 = "50"

    const val ANSWER_2 = "24"
}
