package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.readWrongAnswers
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day04) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input, readWrongAnswers(YEAR, DAY, 1))
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input, readWrongAnswers(YEAR, DAY, 2))
            runSolution(1, ::parseInput, ::solve1Alt, EXAMPLES_1, input, readWrongAnswers(YEAR, DAY, 1))
            runSolution(2, ::parseInput, ::solve2Alt, EXAMPLES_2, input, readWrongAnswers(YEAR, DAY, 2))
        }
    }

object Day04 {
    const val DAY: Int = 4

    typealias INPUT = List<String>

    fun parseInput(input: String): INPUT = input.trim().lines()

    fun solve1(input: INPUT): String = input.sumOf { solve1Line(it, 1) }.toString()

    private fun solve1Line(
        line: String,
        instructionCount: Int,
    ): Int {
        if (instructionCount == line.length) return instructionCount
        val windows = line.chunked(instructionCount)
        val current = windows[0].toCharArray()
        for (window in windows.drop(1)) {
            for ((i, c) in window.withIndex()) {
                if (c == '?') continue
                if (current[i] == '?' || current[i] == c) {
                    current[i] = c
                } else {
                    return solve1Line(line, instructionCount + 1)
                }
            }
        }
        return instructionCount
    }

    fun solve2(input: INPUT): String = solve1(listOf(input.joinToString("")))

    fun solve1Alt(input: INPUT): String = input.sumOf { solve1LineAlt(it) }.toString()

    private fun solve1LineAlt(line: String): Int {
        tryInstructionCount@ for (instructionCount in 1..<line.length) {
            checkOutputChar@ for ((i, c) in line.withIndex()) {
                if (c == '?') continue@checkOutputChar
                compareCongruentInstructions@ for (j in (i..<line.length step instructionCount)) {
                    if (line[j] == '?' || line[j] == c) continue@compareCongruentInstructions
                    continue@tryInstructionCount
                }
            }
            return instructionCount
        }
        return line.length
    }

    fun solve2Alt(input: INPUT): String = solve1Alt(listOf(input.joinToString("")))

    val EXAMPLES_1 =
        listOf(
            "rgbrgbrgbr" to "3",
            "?rv" to "2",
            "o??v???y" to "5",
            "??bg?v??" to "4",
            "??b?????" to "1",
            "???" to "1",
            """rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???
""" to "16",
        )

    val EXAMPLES_2 =
        listOf(
            """rro??
?g
?g???
??r?????
??g?
??
yy?v?o
???v
b?g??
?y??v?or
????r?o
??
?????
?r??v?r
""" to "16",
        )
}
