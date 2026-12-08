package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution
import kotlin.math.sqrt

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day08) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(1, ::parseInput, ::solve1Alt, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day08 {
    const val DAY: Int = 8

    data class Input(
        val seed: String,
        val passwordStart: Long,
        val passwordLength: Long,
    )

    fun parseInput(input: String): Input {
        val lines = input.trim().lines()
        return Input(
            seed = lines[0].removePrefix("Seed: "),
            passwordStart = lines[1].removePrefix("Password start: ").toLong(),
            passwordLength = lines[2].removePrefix("Password length: ").toLong(),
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
        return extendedSeed
            .subList(
                input.passwordStart.toInt() - 1,
                input.passwordStart.toInt() - 1 + input.passwordLength.toInt(),
            ).joinToString("")
    }

    fun solve1Alt(input: Input): String =
        ((input.passwordStart - 1)..<(input.passwordStart - 1 + input.passwordLength)).joinToString("") {
            findNthChar(input.seed, it).toString()
        }

    fun findNthChar(
        seed: String,
        n: Long,
    ): Char {
        if (n < seed.length) return seed[n.toInt()]
        // how far n extends past the end of seed
        val extension = n - seed.length
        // extension = some_triangle_number + k
        // some_triangle_number = (step^2 + step) / 2
        // step = ((sqrt(8*some_triangle_number)+1)-1)/2, inverse triangle number formula via google
        val step = ((sqrt(8 * extension.toDouble() + 1.0) - 1.0) / 2.0).toLong()
        val triangleNumber = (step * (step + 1)) / 2
        val k = extension - triangleNumber // k < step, by definition of triangle number
        return findNthChar(seed, step + step - k) // k backwards from the end of the step-th seed expansion step
    }

    fun solve2(input: Input): String = solve1Alt(input.copy(passwordStart = input.passwordStart + 100000000000000))

    val EXAMPLES_1 =
        listOf(
            """Seed: abcde
Password start: 1
Password length: 71
""" to "abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc",
            """Seed: abcde
Password start: 60
Password length: 8
""" to "dceacbed",
        )

    val EXAMPLES_2 =
        listOf(
            """Seed: abcde
Password start: 60
Password length: 8
""" to "edebcaac",
        )
}
