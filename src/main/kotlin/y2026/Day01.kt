package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import kotlin.time.measureTime

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day01) {
            val input = readInput(YEAR, DAY)

            measureTime {
                check(solve1(parseInput(EXAMPLE_1)) == ANSWER_1) { "Example 1 failed" }
            }.also { println("Part 1 example 1 finished in $it") }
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

object Day01 {
    const val YEAR: Int = 2026
    const val DAY: Int = 1

    fun parseInput(input: String): List<Int> =
        input
            .trim()
            .lines()
            .filter { it.isNotEmpty() }
            .map { it.toInt() }

    fun solve1(input: List<Int>): String =
        input
            .groupBy { it }
            .asSequence()
            .map { it.key to it.value.size }
            .sortedByDescending { it.second }
            .take(3)
            .map { it.first }
            .reduce { a, b -> a * b }
            .toString()

    fun solve2(input: List<Int>): String =
        input
            .groupBy { it }
            .asSequence()
            .map { it.key to it.value.size }
            .sortedBy { it.second }
            .take(3)
            .map { it.first }
            .reduce { a, b -> a * b }
            .toString()

    const val EXAMPLE_1 = """57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
"""

    const val ANSWER_1 = "186276"

    const val EXAMPLE_2 = EXAMPLE_1

    const val ANSWER_2 = "193050"
}
