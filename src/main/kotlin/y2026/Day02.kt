package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day02) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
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

    fun solve2(input: List<Char>): String = solve1(reorder(input))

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

    private fun reorder(input: List<Char>): List<Char> {
        val counts = input.groupBy { it }
        return List(counts['r'].orEmpty().size) { 'r' } +
            List(counts['v'].orEmpty().size) { 'v' } +
            List(counts['b'].orEmpty().size) { 'b' } +
            List(counts['g'].orEmpty().size) { 'g' } +
            List(counts['y'].orEmpty().size) { 'y' } +
            List(counts['o'].orEmpty().size) { 'o' }
    }

    val EXAMPLES_1 =
        listOf(
            """obbvb""" to "16",
            """roygbv""" to "11",
            """vbgyor""" to "30",
            """vvvvvv""" to "35",
        )

    val EXAMPLES_2 =
        listOf(
            """rybryb""" to "32",
            """vrvbvg""" to "33",
            """groovyyoyo""" to "55",
            """roygbvroygbvroygbv""" to "103",
        )
}
