package com.hsteffensen.y2025

import com.hsteffensen.Grid2d
import com.hsteffensen.Pos2d
import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day7) {
            val input = readInput(YEAR, DAY)
            check(solve1(parseInput(EXAMPLE_1)) == ANSWER_1) { "Example 1 failed" }
            println(solve1(parseInput(input)))
            check(solve2(parseInput(EXAMPLE_1)) == ANSWER_2) { "Example 2 failed" }
            println(solve2(parseInput(input)))
        }
    }

object Day7 {
    const val DAY: Int = 7

    enum class TachyonExperimentItem {
        Start,
        Empty,
        Splitter,
        Beam,
    }

    fun parseInput(input: String): Grid2d<TachyonExperimentItem> =
        Grid2d.build {
            input.trim().lines().withIndex().forEach { (y, line) ->
                line.withIndex().forEach { (x, c) ->
                    set(
                        x,
                        y,
                        when (c) {
                            '.' -> TachyonExperimentItem.Empty
                            '^' -> TachyonExperimentItem.Splitter
                            'S' -> TachyonExperimentItem.Start
                            else -> throw IllegalArgumentException("Input must only be one of .^S")
                        },
                    )
                }
            }
        }

    fun solve1(input: Grid2d<TachyonExperimentItem>): String {
        val start =
            input.entries
                .singleOrNull { it.value == TachyonExperimentItem.Start }
                ?.key
                ?: throw IllegalStateException("Input is supposed to have only one S")
        val beamGrid = input.toMutableMap()
        propegateBeam(beamGrid, start)
        return beamGrid
            .count { (pos, item) ->
                item == TachyonExperimentItem.Splitter &&
                    beamGrid[pos.step(0, -1)] == TachyonExperimentItem.Beam
            }.toString()
    }

    fun solve2(input: Grid2d<TachyonExperimentItem>): String {
        val start =
            input.entries
                .singleOrNull { it.value == TachyonExperimentItem.Start }
                ?.key
                ?: throw IllegalStateException("Input is supposed to have only one S")
        val beamGrid = input.mapValues { (_, item) -> item to 0L }.toMutableMap()
        return propegateBeam2(beamGrid, start).toString()
    }

    // propegate from pos
    fun propegateBeam(
        grid: MutableMap<Pos2d, TachyonExperimentItem>,
        pos: Pos2d,
    ) {
        when (grid[pos]) {
            null, TachyonExperimentItem.Beam -> {
                // outside of the grid or in an already propegated beam area
                return
            }

            TachyonExperimentItem.Start,
            TachyonExperimentItem.Empty,
            -> {
                grid[pos] = TachyonExperimentItem.Beam
                propegateBeam(grid, pos.step(0, 1))
            }

            TachyonExperimentItem.Splitter -> {
                propegateBeam(grid, pos.step(-1, 0))
                propegateBeam(grid, pos.step(1, 0))
            }
        }
    }

    // propegate from pos
    fun propegateBeam2(
        grid: MutableMap<Pos2d, Pair<TachyonExperimentItem, Long>>,
        pos: Pos2d,
    ): Long =
        when (grid[pos]?.first) {
            null -> {
                // outside of the grid
                1
            }

            TachyonExperimentItem.Beam -> {
                grid[pos]!!.second
            }

            TachyonExperimentItem.Start,
            TachyonExperimentItem.Empty,
            -> {
                val count = propegateBeam2(grid, pos.step(0, 1))
                grid[pos] = TachyonExperimentItem.Beam to count
                count
            }

            TachyonExperimentItem.Splitter -> {
                // input never has two splitters right next to each other so we don't need to worry about tracking the count on splitters
                propegateBeam2(grid, pos.step(-1, 0)) +
                    propegateBeam2(grid, pos.step(1, 0))
            }
        }

    const val EXAMPLE_1 = """.......S.......
...............
.......^.......
...............
......^.^......
...............
.....^.^.^.....
...............
....^.^...^....
...............
...^.^...^.^...
...............
..^...^.....^..
...............
.^.^.^.^.^...^.
...............
"""

    const val ANSWER_1 = "21"

    const val ANSWER_2 = "40"
}
