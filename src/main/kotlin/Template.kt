package com.hsteffensen

import com.hsteffensen.y2026.Day02.EXAMPLES_1
import com.hsteffensen.y2026.Day02.EXAMPLES_2

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(DayX) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object DayX {
    val YEAR: Int = TODO()
    val DAY: Int = TODO()

    fun parseInput(input: String): List<String> = TODO()

    fun solve1(input: List<String>): String {
        TODO()
    }

    fun solve2(input: List<String>): String {
        TODO()
    }

    val EXAMPLE_1 = listOf("""input""" to "answer")

    val EXAMPLE_2 = listOf("""input""" to "answer")
}
