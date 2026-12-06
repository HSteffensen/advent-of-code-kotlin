package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day06) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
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

    fun solve2(input: GRID): String {
        TODO()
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

    val EXAMPLES_2 = listOf("""input""" to "answer")
}
