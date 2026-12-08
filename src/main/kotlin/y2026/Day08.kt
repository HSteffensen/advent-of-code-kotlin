package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day08) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day08 {
    const val DAY: Int = 8

    data class Input(
        val seed: String,
        val passwordStart: Int,
        val passwordLength: Int,
    )

    fun parseInput(input: String): Input {
        val lines = input.trim().lines()
        return Input(
            seed = lines[0].removePrefix("Seed: "),
            passwordStart = lines[1].removePrefix("Password start: ").toInt(),
            passwordLength = lines[2].removePrefix("Password length: ").toInt(),
        )
    }

    fun solve1(input: Input): String {
        val targetLength = input.passwordStart + input.passwordLength
        val extendedSeed = input.seed.toMutableList()
        var step = 0
        while (extendedSeed.size < targetLength) {
            step += 1
            val stepStart = step - 1
            val stepEnd = stepStart + step
            val copy = extendedSeed.subList(stepStart, stepEnd)
            extendedSeed.addAll(copy.reversed())
        }
        return extendedSeed.subList(input.passwordStart - 1, input.passwordStart - 1 + input.passwordLength).joinToString("")
    }

    fun solve2(input: Input): String {
        TODO()
    }

    val EXAMPLES_1 =
        listOf(
            """Seed: abcde
Password start: 60
Password length: 8
""" to "dceacbed",
        )

    val EXAMPLES_2 = listOf("""input""" to "answer")
}
