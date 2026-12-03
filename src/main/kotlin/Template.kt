package com.hsteffensen

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(DayX) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object DayX {
    val DAY: Int = TODO()

    typealias INPUT = List<String>

    fun parseInput(input: String): INPUT = TODO()

    fun solve1(input: INPUT): String {
        TODO()
    }

    fun solve2(input: INPUT): String {
        TODO()
    }

    val EXAMPLES_1 = listOf("""input""" to "answer")

    val EXAMPLES_2 = listOf("""input""" to "answer")
}
