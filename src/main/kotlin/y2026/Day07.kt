package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day07) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day07 {
    const val DAY: Int = 7

    sealed interface PointInstruction {
        fun getCoordinates(grid: MutableMap<String, PointInstruction>): Pair<Int, Int>
    }

    data class KnownPoint(
        val x: Int,
        val y: Int,
    ) : PointInstruction {
        override fun getCoordinates(grid: MutableMap<String, PointInstruction>): Pair<Int, Int> = x to y
    }

    data class RelativePoint(
        val referencePointName: String,
        val dx: Int,
        val dy: Int,
    ) : PointInstruction {
        override fun getCoordinates(grid: MutableMap<String, PointInstruction>): Pair<Int, Int> {
            val (refX, refY) = grid[referencePointName]!!.getCoordinates(grid)
            grid[referencePointName] = KnownPoint(refX, refY)
            return (refX + dx) to (refY + dy)
        }
    }

    data class BetweenPoint(
        val firstPointName: String,
        val secondPointName: String,
    ) : PointInstruction {
        override fun getCoordinates(grid: MutableMap<String, PointInstruction>): Pair<Int, Int> {
            val (refXA, refYA) = grid[firstPointName]!!.getCoordinates(grid)
            val (refXB, refYB) = grid[secondPointName]!!.getCoordinates(grid)
            grid[firstPointName] = KnownPoint(refXA, refYA)
            grid[secondPointName] = KnownPoint(refXB, refYB)
            return ((refXA + refXB) / 2) to ((refYA + refYB) / 2)
        }
    }

    typealias INPUT = Map<String, PointInstruction>

    fun parseInput(input: String): INPUT =
        input.trim().lines().associate { line ->
            val name = line.split(" ").first()
            name to
                when {
                    line.contains(" is at ") -> {
                        val coords = line.split(" is at ").last()
                        val (x, y) = coords.split(",")
                        KnownPoint(x.toInt(), y.toInt())
                    }

                    line.contains(" from ") -> {
                        val (coords, relativePointName) = line.split(" is ").last().split(" from ")
                        val (dx, dy) = coords.split(",")
                        RelativePoint(relativePointName, dx.toInt(), dy.toInt())
                    }

                    line.contains(" is between ") -> {
                        val (firstPointName, secondPointName) = line.split(" is between ").last().split(" and ")
                        BetweenPoint(firstPointName, secondPointName)
                    }

                    else -> {
                        throw IllegalArgumentException("Unknown input line: '$line'")
                    }
                }
        }

    fun solve1(input: INPUT): String {
        val grid = input.toMutableMap()
        val shovelPoint = grid["SHOVEL"]!!.getCoordinates(grid)
        return "${shovelPoint.first},${shovelPoint.second}"
    }

    fun solve2(input: INPUT): String {
        TODO()
    }

    val EXAMPLES_1 =
        listOf(
            """A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B
""" to "10185,13797",
        )

    val EXAMPLES_2 = listOf("""input""" to "answer")
}
