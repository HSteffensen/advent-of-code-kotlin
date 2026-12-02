package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import kotlin.time.measureTime

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day02) {
            val input = readInput(YEAR, DAY)

            measureTime {
                check(solve1(parseInput(EXAMPLE_1_1)) == ANSWER_1_1) { "Part 1 example 1 failed" }
            }.also { println("Part 1 example 1 finished in $it") }
            measureTime {
                check(solve1(parseInput(EXAMPLE_1_2)) == ANSWER_1_2) { "Part 1 example 2 failed" }
            }.also { println("Part 1 example 2 finished in $it") }
            measureTime {
                check(solve1(parseInput(EXAMPLE_1_3)) == ANSWER_1_3) { "Part 1 example 3 failed" }
            }.also { println("Part 1 example 3 finished in $it") }
            measureTime {
                check(solve1(parseInput(EXAMPLE_1_4)) == ANSWER_1_4) { "Part 1 example 4 failed" }
            }.also { println("Part 1 example 4 finished in $it") }
            measureTime {
                println(solve1(parseInput(input)))
            }.also { println("Part 1 finished in $it") }

            measureTime {
                check(solve2(parseInput(EXAMPLE_2)) == ANSWER_2) { "Example 2 failed" }
            }.also { println("Part 2 example 1 finished in $it") }
            measureTime {
                println(solve2(parseInput(input)))
            }.also { println("Part 2 finished in $it") }
        }
    }

object Day02 {
    const val YEAR: Int = 2026
    const val DAY: Int = 2

    fun parseInput(input: String): List<Char> = input.trim().toList()

    fun solve1(input: List<Char>): String {
        var total = 0
        var current = 0
        for (c in input) {
            val color = colorValue(c)
            val diff =
                if (color <= current) {
                    color + 6 - current
                } else {
                    color - current
                }
            total += diff
            current = (current + diff) % 6
        }
        return total.toString()
    }

    fun solve2(input: List<Char>): String {
        TODO()
    }

    private fun colorValue(color: Char): Int =
        when (color) {
            'r' -> 0
            'o' -> 1
            'y' -> 2
            'g' -> 3
            'b' -> 4
            'v' -> 5
            else -> throw IllegalArgumentException("Unexpected color: $color")
        }

    const val EXAMPLE_1_1 = """obbvb"""

    const val ANSWER_1_1 = "16"

    const val EXAMPLE_1_2 = """roygbv"""

    const val ANSWER_1_2 = "11"

    const val EXAMPLE_1_3 = """vbgyor"""

    const val ANSWER_1_3 = "30"

    const val EXAMPLE_1_4 = """vvvvvv"""

    const val ANSWER_1_4 = "35"

    const val EXAMPLE_2 = """"""

    const val ANSWER_2 = ""
}
