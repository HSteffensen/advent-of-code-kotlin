package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day03) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day03 {
    const val DAY: Int = 3

    typealias INPUT = String

    private const val TREE = '#'

    fun parseInput(input: String): INPUT = input.trim()

    fun solve1(input: INPUT): String {
        val lines = input.lines()
        val height = lines.size
        val width = lines[0].length
        return lines
            .dropLast(1)
            .withIndex()
            .sumOf { (y, line) ->
                line.dropLast(1).withIndex().sumOf { (x, c) ->
                    when (c) {
                        TREE -> {
                            val candidates = ((x + 1)..<width).filter { line[it] == TREE }
                            candidates.count { candidateX ->
                                val distance = candidateX - x
                                val candidateY = y + distance
                                candidateY < height && lines[candidateY][x] == TREE && lines[candidateY][candidateX] == TREE
                            }
                        }

                        else -> {
                            0
                        }
                    }
                }
            }.toString()
    }

    fun solve2(input: INPUT): String {
        val lines = input.lines()
        val height = lines.size
        val width = lines[0].length
        return lines
            .dropLast(1)
            .withIndex()
            .sumOf { (y, line) ->
                line.dropLast(1).withIndex().sumOf { (x, c) ->
                    when (c) {
                        TREE -> {
                            val candidatePositions =
                                ((x + 1)..<width).flatMap { candidateX ->
                                    val xDistance = candidateX - x
                                    (y..<height).mapNotNull { candidateY ->
                                        val yDistance = candidateY - y
                                        (xDistance to yDistance).takeIf { lines[candidateY][candidateX] == TREE }
                                    }
                                }
                            candidatePositions.count { (dx, dy) ->
                                val (x3, y3) = (x - dy) to (y + dx)
                                val (x4, y4) = (x3 + dx) to (y3 + dy)
                                x3 >= 0 && y3 < height && y4 < height && lines[y3][x3] == TREE && lines[y4][x4] == TREE
                            }
                        }

                        else -> {
                            0
                        }
                    }
                }
            }.toString()
    }

    val EXAMPLES_1 =
        listOf(
            """#...#
.....
.....
.....
#...#
""" to "1",
            """.#..#
.....
.....
.#..#
.....
""" to "1",
            """.....
.....
.##..
.##..
.....
""" to "1",
            """#.###
.##.#
##.##
.#.#.
.##.#
""" to "1",
            """#..#
.##.
.##.
#..#
""" to "2",
            """#...#
.....
..#.#
.....
#.#.#
""" to "2",
            """#...#..
.......
..#...#
.......
#...#..
.......
..#...#
""" to "2",
            """.##..
.##.#
.....
#.##.
..##.
""" to "2",
            """#.#.#
.....
#.#.#
.....
#.#.#
""" to "5",
            """#####
#####
#####
#####
#####
""" to "30",
        )

    val EXAMPLES_2 =
        listOf(
            """#...#
.....
.....
.....
#...#
""" to "1",
            """.#...
....#
.....
#....
...#.
""" to "1",
            """..#..
.....
#...#
.....
..#..
""" to "1",
            """....#..
.......
#......
.......
......#
.......
..#....
""" to "1",
            """#..#..#
.......
.......
#..#..#
.......
.......
#..#..#
""" to "6",
            """..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
""" to "6",
            """#.###
.##.#
##.##
.#.#.
.##.#
""" to "5",
            """#######
#######
#######
#######
#######
#######
#######
""" to "196",
        )
}
