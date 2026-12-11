package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day11) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day11 {
    const val DAY: Int = 11

    data class AccInstruction(
        val update: (Long) -> Long,
        val condition: ((Long) -> Boolean)?,
    )

    typealias INPUT = List<AccInstruction>

    fun parseInput(input: String): INPUT =
        input.trim().lines().map { line ->
            val instructionString = line.removePrefix("acc = ")
            val splitCondition = instructionString.split(" if ")
            val updateString = splitCondition.first()
            val update =
                if (updateString.startsWith("acc + ")) {
                    { acc: Long -> acc + updateString.removePrefix("acc + ").toLong() }
                } else {
                    { acc: Long -> updateString.removeSuffix(" - acc").toLong() - acc }
                }
            val conditionString = if (splitCondition.size == 2) splitCondition.last() else null
            val condition =
                conditionString?.let {
                    if (conditionString.startsWith("acc < ")) {
                        { acc: Long -> acc < conditionString.removePrefix("acc < ").toLong() }
                    } else {
                        { acc: Long -> acc > conditionString.removePrefix("acc > ").toLong() }
                    }
                }
            AccInstruction(update, condition)
        }

    fun solve1(input: INPUT): String =
        input
            .fold(2026L) { acc, instruction ->
                if (instruction.condition == null ||
                    instruction.condition(acc)
                ) {
                    instruction.update(acc)
                } else {
                    acc
                }
            }.toString()

    fun solve2(input: INPUT): String {
        TODO()
    }

    val EXAMPLES_1 =
        listOf(
            """acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
""" to "3545",
        )

    val EXAMPLES_2 = listOf("""input""" to "answer")
}
