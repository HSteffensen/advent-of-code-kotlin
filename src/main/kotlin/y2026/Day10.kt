package com.hsteffensen.y2026

import com.hsteffensen.*

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day10) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day10 {
    const val DAY: Int = 10

    data class RobotGrid(
        val grid: Grid<Boolean>,
        val robotStartPositions: Collection<Pos2d>,
        val shelterPositions: Collection<Pos2d>,
    )

    typealias INPUT = List<RobotGrid>

    fun parseInput(input: String): INPUT =
        input.trim().split("\n\n").map { robotGridString ->
            val robotPositions = mutableListOf<Pos2d>()
            val shelterPositions = mutableListOf<Pos2d>()
            val grid =
                Grid.build {
                    robotGridString.lines().withIndex().forEach { (y, line) ->
                        line.withIndex().forEach { (x, c) ->
                            when (c) {
                                '#' -> {
                                    set(x, y, false)
                                }

                                '.' -> {
                                    set(x, y, true)
                                }

                                '@' -> {
                                    robotPositions.add(Pos2d(x, y))
                                    set(x, y, true)
                                }

                                'S' -> {
                                    shelterPositions.add(Pos2d(x, y))
                                    set(x, y, true)
                                }
                            }
                        }
                    }
                }
            RobotGrid(grid, robotPositions, shelterPositions)
        }

    fun countStepsToShelter(
        robotStartPosition: Pos2d,
        grid: Grid<Boolean>,
        shelterPositions: Collection<Pos2d>,
    ): Int {
        val queue = ArrayDeque(listOf(robotStartPosition to listOf(robotStartPosition)))
        while (queue.isNotEmpty()) {
            val (pos, steps) = queue.removeFirst()
            for (nextPos in pos.neighbors4()) {
                if (nextPos in shelterPositions) {
                    return steps.size
                }
                if (grid.grid.getOrDefault(nextPos, false) && nextPos !in steps) {
                    queue.addLast(nextPos to steps + nextPos)
                }
            }
        }
        throw IllegalStateException("Failed to find a shelter for the robot")
    }

    fun countStepsPart1(robotGrid: RobotGrid): Int =
        robotGrid.robotStartPositions.sumOf {
            countStepsToShelter(it, robotGrid.grid, robotGrid.shelterPositions)
        }

    fun solve1(input: INPUT): String = input.map { countStepsPart1(it).toLong() }.reduce { a, b -> a * b }.toString()

    fun countStepsPart2(robotGrid: RobotGrid): Long {
        val shelterPositions = robotGrid.shelterPositions.sortedBy { it.x }
        val shelterDistances =
            robotGrid.grid.grid
                .filterValues { it }
                .mapValues { countStepsToShelter(it.key, robotGrid.grid, robotGrid.shelterPositions).toLong() }
        return aStarSearchWithoutEdgeCosts(
            startPositions = listOf(robotGrid.robotStartPositions.sortedBy { it.x }),
            getNeighbors = { positions ->
                Direction2d4.entries.map { direction ->
                    positions.map { pos ->
                        val nextPos = pos.step(direction)
                        if (robotGrid.grid.grid.getOrDefault(nextPos, false)) {
                            nextPos
                        } else {
                            pos
                        }
                    }
                }
            },
            estimateDistanceToGoal = { positions ->
                positions.maxOf { pos ->
                    shelterDistances.getValue(pos)
                }
            },
            goalState = { positions -> positions == shelterPositions },
        )?.second ?: throw IllegalStateException("Failed to find a shelter for the robot")
    }

    fun solve2(input: INPUT): String = input.map { countStepsPart2(it) }.reduce { a, b -> a * b }.toString()

    val EXAMPLES_1 =
        listOf(
            """###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################
""" to "28",
            """#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################
""" to "36",
            """#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
""" to "48",
            """###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################

#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################

#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
""" to "48384",
        )

    val EXAMPLES_2 =
        listOf(
            """###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################
""" to "21",
            """#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################
""" to "16",
            """#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
""" to "34",
            """###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################

#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################

#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
""" to "11424",
        )
}
