package com.hsteffensen.y2025

import com.hsteffensen.Grid2d
import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day4) {
            val input = readInput(YEAR, DAY)
            check(solve1(parseInput(EXAMPLE_1)) == ANSWER_1) { "Example 1 failed" }
            println(solve1(parseInput(input)))
            check(solve2(parseInput(EXAMPLE_1)) == ANSWER_2) { "Example 2 failed" }
            println(solve2(parseInput(input)))
        }
    }

object Day4 {
    const val DAY: Int = 4

    fun parseInput(input: String): Grid2d<ForkliftItem> =
        Grid2d.build {
            input.trim().lines().withIndex().forEach { (y, line) ->
                line.withIndex().forEach { (x, c) ->
                    when (c) {
                        '.' -> set(x, y, ForkliftItem.EMPTY)
                        '@' -> set(x, y, ForkliftItem.PAPER)
                        else -> throw IllegalArgumentException("Unexpected grid item: $c at ($x,$y) in:\n$input")
                    }
                }
            }
        }

    fun solve1(input: Grid2d<ForkliftItem>): String =
        input.keys
            .count { pos ->
                input[pos] == ForkliftItem.PAPER &&
                    pos.neighbors8().count { neighbor -> input[neighbor] == ForkliftItem.PAPER } < 4
            }.toString()

    fun solve2(input: Grid2d<ForkliftItem>): String = countRemovablePaper(input).toString()

    fun countRemovablePaper(input: Grid2d<ForkliftItem>): Int {
        val withPaperRemoved = removePaper(input)
        val removedCount =
            input.keys.count { pos ->
                input[pos] == ForkliftItem.PAPER &&
                    withPaperRemoved[pos] != ForkliftItem.PAPER
            }
        return if (removedCount == 0) 0 else removedCount + countRemovablePaper(withPaperRemoved)
    }

    fun removePaper(input: Grid2d<ForkliftItem>) =
        Grid2d.build {
            input.keys.forEach { pos ->
                if (input[pos] == ForkliftItem.PAPER &&
                    pos.neighbors8().count { neighbor -> input[neighbor] == ForkliftItem.PAPER } >= 4
                ) {
                    set(pos, ForkliftItem.PAPER)
                }
            }
        }

    enum class ForkliftItem {
        EMPTY,
        PAPER,
    }

    const val EXAMPLE_1 = """..@@.@@@@.
@@@.@.@.@@
@@@@@.@.@@
@.@@@@..@.
@@.@@@@.@@
.@@@@@@@.@
.@.@.@.@@@
@.@@@.@@@@
.@@@@@@@@.
@.@.@@@.@.
"""

    const val ANSWER_1 = "13"

    const val ANSWER_2 = "43"
}
