package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day05) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day05 {
    const val DAY: Int = 5

    fun append(a: String): (Int) -> Int =
        { b ->
            val nextString = b.toString() + a
            if (nextString.length > 4) b else nextString.toInt()
        }

    fun multiply(a: Int): (Int) -> Int =
        { b ->
            val next = a * b
            if (next >= 10000) b else next
        }

    fun divide(a: Int): (Int) -> Int = { b -> b / a }

    fun replace(
        a: String,
        b: String,
    ): (Int) -> Int =
        { c ->
            val nextString = c.toString().replace(a, b)
            if (nextString.length > 4) c else nextString.toInt()
        }

    fun octal(): (Int) -> Int =
        { b ->
            val nextString = b.toString(8)
            if (nextString.length > 4) b else nextString.toInt()
        }

    fun backspace(): (Int) -> Int = divide(10)

    typealias INPUT = List<(Int) -> Int>

    fun parseInput(input: String): INPUT =
        input.trim().split(" ").map {
            val buttonText = it.removePrefix("[").removeSuffix("]")
            when {
                buttonText == "oct" -> {
                    octal()
                }

                buttonText == "bksp" -> {
                    backspace()
                }

                buttonText.contains("->") -> {
                    val (a, b) = buttonText.split("->")
                    replace(a, b)
                }

                buttonText.startsWith("*") -> {
                    multiply(buttonText.removePrefix("*").toInt())
                }

                buttonText.startsWith("/") -> {
                    divide(buttonText.removePrefix("/").toInt())
                }

                buttonText.toIntOrNull() != null -> {
                    append(buttonText)
                }

                else -> {
                    throw IllegalArgumentException("Unexpected button '$it'")
                }
            }
        }

    fun solve1(input: INPUT): String =
        input
            .asSequence()
            .flatMap { button1 ->
                input.asSequence().flatMap { button2 ->
                    input.asSequence().map { button3 -> pressButtons(0, listOf(button1, button2, button3)) }
                }
            }.toSet()
            .sum()
            .toString()

    fun pressButtons(
        value: Int,
        buttons: List<(Int) -> Int>,
    ): Int = buttons.fold(value) { acc, function -> function(acc) }

    fun solve2(input: INPUT): String {
        val reachable = mutableSetOf(0)
        findAllReachable(0, input, reachable)
        return reachable.sum().toString()
    }

    fun findAllReachable(
        current: Int,
        buttons: List<(Int) -> Int>,
        visited: MutableSet<Int>,
    ) {
        for (button in buttons) {
            val next = button(current)
            if (next in visited) continue
            visited.add(next)
            findAllReachable(next, buttons, visited)
        }
    }

    val EXAMPLES_1 =
        listOf(
            """[9] [*9] [/2] [1->9] [oct] [bksp]
""" to "4268",
        )

    val EXAMPLES_2 =
        listOf(
            """[9] [*9] [/2] [1->9] [oct] [bksp]
""" to "35332647",
        )
}
