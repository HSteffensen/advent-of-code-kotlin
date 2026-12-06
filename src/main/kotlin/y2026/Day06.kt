package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.readWrongAnswers
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution
import kotlin.math.absoluteValue
import kotlin.math.sign
import kotlin.time.measureTime

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day06) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)

            fun runPart2(solution: (Day06.GRID, Pair<Int, Int>, Pair<Int, Int>, Pair<Int, Int>, Int) -> String) {
                for ((index, example) in EXAMPLES_2.withIndex()) {
                    val (input, expected) = example
                    measureTime {
                        val exampleAnswer = solution(parseInput(input), 11 to 20, 10 to 22, 12 to 20, 7)
                        check(
                            exampleAnswer == expected,
                        ) { "Part 2 example ${index + 1} failed. Expected '$expected', got '$exampleAnswer'" }
                    }.also { println("Part 2 example ${index + 1} finished in $it") }
                }
                measureTime {
                    val answer = solution(parseInput(input), 47 to 30, 29 to 59, 56 to 35, 2026)
                    check(answer !in readWrongAnswers(YEAR, DAY, 2)) { "WRONG answer: $answer" }
                    println(answer)
                }.also { println("Part 2 finished in $it") }
            }

            runPart2(::solve2At)
            runPart2(::solve2AtAlt)
        }
    }

object Day06 {
    const val DAY: Int = 6

    typealias GRID = Map<Int, Set<Int>>

    fun parseInput(input: String): GRID {
        val grid =
            input
                .trim()
                .lines()
                .associate { line ->
                    val (id, others) = line.split("-")
                    id.toInt() to others.split(",").map { it.toInt() }.toSet()
                }.toMutableMap()
        for ((id, connected) in grid.toList()) {
            for (id2 in connected) {
                grid.merge(id2, setOf(id)) { a, b -> a + b }
            }
        }
        return grid
    }

    fun solve1(input: GRID): String {
        val corners = input.filter { it.value.size == 2 }
        val cornerDistances = corners.map { it.key to input.distancesFrom(it.key) }
        val (_, firstCornerDistances) = cornerDistances.first()
        return firstCornerDistances.entries
            .first { (id, distance) ->
                cornerDistances.all { (_, distances) -> distances[id] == distance }
            }.key
            .toString()
    }

    fun GRID.distancesFrom(id: Int): Map<Int, Int> {
        val queue = ArrayDeque(listOf(id to 0))
        val distances = mutableMapOf(id to 0)
        while (queue.isNotEmpty()) {
            val (pos, distance) = queue.removeFirst()
            val neighbors = this[pos]!!
            for (n in neighbors) {
                if (n !in distances) {
                    distances[n] = distance + 1
                    queue.addLast(n to distance + 1)
                }
            }
        }
        return distances
    }

    fun solve2At(
        input: GRID,
        pos1: Pair<Int, Int>,
        pos2: Pair<Int, Int>,
        pos3: Pair<Int, Int>,
        target: Int,
    ): String {
        val corners = input.filter { it.value.size == 2 }
        val cornerDistances = corners.map { it.key to input.distancesFrom(it.key) }
        val (_, corner1Distances) = cornerDistances.random() // fix top left corner
        val (corner2, corner3) = cornerDistances.shuffled().sortedBy { corner1Distances[it.first]!! }.drop(1)
        val (_, corner2Distances) = corner2 // fix top right corner
        val (_, corner3Distances) = corner3 // fix bottom left corner

        val coordinates =
            input.keys.associateWith {
                val x = (corner3Distances[it]!! - corner1Distances[it]!!) / 2
                val y = (corner2Distances[it]!! - corner1Distances[it]!!) / 2
                x to y
            }

        // fix 1 to required destination by translation
        val dx1 = pos1.first - coordinates[1]!!.first
        val dy1 = pos1.second - coordinates[1]!!.second
        val coordinates1 = coordinates.mapValues { (_, it) -> it.first + dx1 to it.second + dy1 }
        check(coordinates1[1] == pos1) { "Error during fixing 1 in place: expected '$pos1', got ${coordinates1[1]}" }

        // fix 2 to required destination by flip around 1
        val coordinates2 =
            if (coordinates1[2] == pos2) {
                coordinates1
            } else {
                val coord2 = coordinates1[2]!!
                val diff1to2 = coord2.first - pos1.first to coord2.second - pos1.second
                val diff1to2Target = pos2.first - pos1.first to pos2.second - pos1.second

                val swapXY = diff1to2.first.absoluteValue == diff1to2Target.second.absoluteValue
                val diff1to2Swapped = if (swapXY) diff1to2.second to diff1to2.first else diff1to2
                val flipX = diff1to2Swapped.first.sign != diff1to2Target.first.sign
                val flipY = diff1to2Swapped.second.sign != diff1to2Target.second.sign

                coordinates1.mapValues { (_, it) ->
                    val diff1toX = it.first - pos1.first
                    val diffToY = it.second - pos1.second
                    val dx = (if (swapXY) diffToY else diff1toX) * (if (flipX) -1 else 1)
                    val dy = (if (swapXY) diff1toX else diffToY) * (if (flipY) -1 else 1)
                    (pos1.first + dx) to (pos1.second + dy)
                }
            }
        check(coordinates2[2] == pos2) { "Error during fixing 2 in place: expected '$pos2', got ${coordinates2[2]}" }

        // fix 3 to required destination by reflection across 1-2
        val coordinates3 =
            if (coordinates2[3] == pos3) {
                coordinates2
            } else {
                val coord1 = coordinates2[1]!!
                val vector1to2 = coordinates2[2]!!.first - coord1.first to coordinates2[2]!!.second - coord1.second
                coordinates2.mapValues { (_, it) ->
                    val vector1toIt = it.first - coord1.first to it.second - coord1.second
                    val reflectionCoefficient =
                        2 *
                            (vector1toIt.first * vector1to2.first + vector1toIt.second * vector1to2.second) /
                            (vector1to2.first * vector1to2.first + vector1to2.second * vector1to2.second)
                    (reflectionCoefficient * vector1to2.first - vector1toIt.first) to
                        (reflectionCoefficient * vector1to2.second - vector1toIt.second)
                }
            }
        check(coordinates3[3] == pos3) { "Error during fixing 3 in place: expected '$pos3', got ${coordinates3[3]}" }
        val targetPos = coordinates3[target]!!
        return "${targetPos.first},${targetPos.second}"
    }

    fun solve2AtAlt(
        input: GRID,
        pos1: Pair<Int, Int>,
        pos2: Pair<Int, Int>,
        pos3: Pair<Int, Int>,
        target: Int,
    ): String {
        val corners = input.filter { it.value.size == 2 }
        val cornerDistances = corners.map { it.key to input.distancesFrom(it.key) }
        val (_, corner1Distances) = cornerDistances.random() // fix top left corner
        val (corner2, corner3) = cornerDistances.shuffled().sortedBy { corner1Distances[it.first]!! }.drop(1)
        val (_, corner2Distances) = corner2 // fix top right corner
        val (_, corner3Distances) = corner3 // fix bottom left corner

        val coordinates =
            input.keys.associateWith {
                val x = (corner3Distances[it]!! - corner1Distances[it]!!) / 2
                val y = (corner2Distances[it]!! - corner1Distances[it]!!) / 2
                x to y
            }

        // fix 1 to required destination by translation
        val dx1 = pos1.first - coordinates[1]!!.first
        val dy1 = pos1.second - coordinates[1]!!.second
        val coordinates1 = coordinates.mapValues { (_, it) -> it.first + dx1 to it.second + dy1 }
        check(coordinates1[1] == pos1) { "Error during fixing 1 in place: expected '$pos1', got ${coordinates1[1]}" }

        return if (coordinates1[2] != pos2 || coordinates1[3] != pos3) {
            // try again with a different random set of corners and hope 2 and 3 are in the right spots
            solve2AtAlt(input, pos1, pos2, pos3, target)
        } else {
            val targetPos = coordinates1[target]!!
            "${targetPos.first},${targetPos.second}"
        }
    }

    val EXAMPLES_1 =
        listOf(
            """7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
""" to "6",
        )

    val EXAMPLES_2 =
        listOf(
            """7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3""" to "12,22",
        )
}
