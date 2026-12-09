package com.hsteffensen

import java.io.File
import kotlin.system.exitProcess
import kotlin.time.measureTimedValue

fun readInput(
    year: Int,
    day: Int,
): String =
    runAvoidingWeirdGradleProblems {
        File("./.local/y$year/day${day.toString().padStart(2, '0')}/input.txt").readText(Charsets.UTF_8)
    }

fun readWrongAnswers(
    year: Int,
    day: Int,
    part: Int,
): Collection<String> =
    runAvoidingWeirdGradleProblems {
        File("./.local/y$year/day${day.toString().padStart(2, '0')}/wrong$part.txt")
            .takeIf { it.exists() }
            ?.readText(Charsets.UTF_8)
            ?.trim()
            ?.lines()
            .orEmpty()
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
    wrongAnswers: Collection<String> = emptyList(),
) {
    println("Beginning part $part")
    for ((index, example) in examples.withIndex()) {
        val (input, expected) = example
        val (exampleAnswer, duration) = measureTimedValue { solution(parseInput(input)) }
        println("Part $part example ${index + 1} finished in $duration")
        check(exampleAnswer == expected) { "Part $part example ${index + 1} failed. Expected '$expected', got '$exampleAnswer'" }
    }
    val (answer, duration) = measureTimedValue { solution(parseInput(input)) }
    check(answer !in wrongAnswers) { "WRONG answer: $answer" }
    println("Part $part finished in $duration")
    println("Part $part answer:\n$answer\n")
}
