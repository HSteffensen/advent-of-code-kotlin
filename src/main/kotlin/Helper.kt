package com.hsteffensen

import java.io.File
import kotlin.system.exitProcess
import kotlin.time.measureTime

fun readInput(
    year: Int,
    day: Int,
): String =
    runAvoidingWeirdGradleProblems {
        File("./.local/y$year/day${day.toString().padStart(2, '0')}/input.txt").readText(Charsets.UTF_8)
    }

fun <T> runAvoidingWeirdGradleProblems(f: () -> T) =
    try {
        f()
    } catch (e: Exception) {
        e.printStackTrace()
        exitProcess(0)
    }

fun <T> runSolution(
    part: Int,
    parseInput: (String) -> T,
    solution: (T) -> String,
    examples: List<Pair<String, String>>,
    input: String,
) {
    for ((index, example) in examples.withIndex()) {
        val (input, expected) = example
        measureTime {
            val exampleAnswer = solution(parseInput(input))
            check(exampleAnswer == expected) { "Part $part example ${index + 1} failed. Expected '$expected', got '$exampleAnswer'" }
        }.also { println("Part $part example ${index + 1} finished in $it") }
    }
    measureTime {
        println(solution(parseInput(input)))
    }.also { println("Part $part finished in $it") }
}
