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

    sealed interface AccUpdate {
        fun update(acc: Long): Long

        fun invert(): AccUpdate

        class Add(
            private val diff: Long,
        ) : AccUpdate {
            override fun update(acc: Long): Long = acc + diff

            override fun invert(): AccUpdate = Add(-diff)
        }

        class Subtract(
            private val diff: Long,
        ) : AccUpdate {
            override fun update(acc: Long): Long = diff - acc

            override fun invert(): AccUpdate = this
        }
    }

    sealed interface AccCondition {
        fun check(acc: Long): Boolean

        data object Always : AccCondition {
            override fun check(acc: Long): Boolean = true
        }

        class LessThan(
            private val threshold: Long,
        ) : AccCondition {
            override fun check(acc: Long): Boolean = acc < threshold
        }

        class GreaterThan(
            private val threshold: Long,
        ) : AccCondition {
            override fun check(acc: Long): Boolean = acc > threshold
        }
    }

    data class AccInstruction(
        val update: AccUpdate,
        val condition: AccCondition,
    ) {
        fun apply(acc: Long): Long = if (condition.check(acc)) update.update(acc) else acc

        fun applyInverse(acc: Long): Collection<Long> {
            val reverseUpdate = update.invert()
            val prevAcc = reverseUpdate.update(acc)
            val accPossible = !condition.check(acc)
            val prevAccPossible = condition.check(prevAcc)
            return listOfNotNull(
                acc.takeIf { accPossible },
                prevAcc.takeIf { prevAccPossible },
            )
        }
    }

    typealias INPUT = List<AccInstruction>

    fun parseInput(input: String): INPUT =
        input.trim().lines().map { line ->
            val instructionString = line.removePrefix("acc = ")
            val splitCondition = instructionString.split(" if ")
            val updateString = splitCondition.first()
            val update =
                if (updateString.startsWith("acc + ")) {
                    AccUpdate.Add(updateString.removePrefix("acc + ").toLong())
                } else {
                    AccUpdate.Subtract(updateString.removeSuffix(" - acc").toLong())
                }
            val conditionString = if (splitCondition.size == 2) splitCondition.last() else null
            val condition =
                conditionString?.let {
                    if (conditionString.startsWith("acc < ")) {
                        AccCondition.LessThan(conditionString.removePrefix("acc < ").toLong())
                    } else {
                        AccCondition.GreaterThan(conditionString.removePrefix("acc > ").toLong())
                    }
                } ?: AccCondition.Always
            AccInstruction(update, condition)
        }

    fun solve1(input: INPUT): String =
        input
            .fold(2026L) { acc, instruction ->
                instruction.apply(acc)
            }.toString()

    fun solve2(input: INPUT): String =
        input
            .foldRight(setOf(2026L)) { instruction, accList ->
                accList.flatMapTo(HashSet()) { instruction.applyInverse(it) }
            }.size
            .toString()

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

    val EXAMPLES_2 =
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
""" to "40",
        )
}
