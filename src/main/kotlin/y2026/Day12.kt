package com.hsteffensen.y2026

import com.hsteffensen.*
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day12) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
//            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day12 {
    const val DAY: Int = 12

    data class RoomInput(
        val name: Char,
        val recursiveLayout: Grid2d<Char>,
        val mundaneLayout: Grid2d<Boolean>,
    )

    typealias INPUT = List<RoomInput>

    fun parseInput(input: String): INPUT =
        input.trim().split("\n\n\n").map { roomString ->
            val (header, recursiveLayoutString, mundaneLayoutString) = roomString.split("\n\n")

            RoomInput(
                name = header.removePrefix("Room \"").first(),
                recursiveLayout =
                    Grid2d.build {
                        recursiveLayoutString.lines().withIndex().forEach { (y, line) ->
                            line.withIndex().forEach { (x, c) -> set(x, y, c) }
                        }
                    },
                mundaneLayout =
                    Grid2d.build {
                        mundaneLayoutString.lines().withIndex().forEach { (y, line) ->
                            line.withIndex().forEach { (x, c) ->
                                set(
                                    x,
                                    y,
                                    when (c) {
                                        '#' -> false
                                        '.' -> true
                                        else -> throw IllegalArgumentException("Unexpected mundane layout character: $c")
                                    },
                                )
                            }
                        }
                    },
            )
        }

    data class GridStep(
        val fromDirection: Direction4,
        val toDirection: Direction4,
        val steps: Long?,
    )

    fun solveMundane(
        grid: Grid2d<Boolean>,
        start: Pos2d,
        target: Pos2d,
    ): Long? {
        val queue = ArrayDeque(listOf(start to 0L))
        val visited = mutableSetOf(start)
        while (queue.isNotEmpty()) {
            val (pos, steps) = queue.removeFirst()
            for (neighbor in pos.neighbors4().filter { grid.getOrDefault(it, false) }) {
                if (neighbor == target) {
                    return steps + 1
                }
                if (neighbor in visited) {
                    continue
                }
                visited.add(neighbor)
                queue.add(neighbor to steps + 1)
            }
        }
        return null
    }

    fun solveMundane(grid: Grid2d<Boolean>): Collection<GridStep> {
        val edgePositions =
            grid.entries
                .filter {
                    it.value &&
                        (it.key.x == grid.minX || it.key.x == grid.maxX || it.key.y == grid.minY || it.key.y == grid.maxY)
                }.map { it.key }
        check(edgePositions.size == 4) { "Expected to find 4 edge positions, but found $edgePositions" }
        return edgePositions.flatMap { start ->
            val fromDirection =
                when {
                    start.x == grid.minX -> Direction4.LEFT
                    start.x == grid.maxX -> Direction4.RIGHT
                    start.y == grid.minY -> Direction4.UP
                    start.y == grid.maxY -> Direction4.DOWN
                    else -> throw IllegalStateException("Filtered edgePositions in solveMundane somehow isn't on the edge: $start")
                }
            edgePositions.filter { it != start }.map { target ->
                val toDirection =
                    when {
                        target.x == grid.minX -> Direction4.LEFT
                        target.x == grid.maxX -> Direction4.RIGHT
                        target.y == grid.minY -> Direction4.UP
                        target.y == grid.maxY -> Direction4.DOWN
                        else -> throw IllegalStateException("Filtered edgePositions in solveMundane somehow isn't on the edge: $target")
                    }
                GridStep(
                    fromDirection = fromDirection,
                    toDirection = toDirection,
                    steps = solveMundane(grid, start, target),
                )
            }
        }
    }

    fun solveRecursive(
        grid: Grid2d<Char>,
        allSteps: Map<Char, Collection<GridStep>>,
        fromDirection: Direction4,
        targetDirection: Direction4,
        start: Pos2d,
    ): Long? {
        fun isTarget(
            pos: Pos2d,
            direction: Direction4,
        ) = direction == targetDirection &&
            when (targetDirection) {
                Direction4.UP -> pos.y == grid.minY
                Direction4.DOWN -> pos.y == grid.maxY
                Direction4.LEFT -> pos.x == grid.minX
                Direction4.RIGHT -> pos.x == grid.maxX
            }

        val queue = PriorityQueue<Triple<Pos2d, Direction4, Long>>(Comparator { a, b -> a.third.compareTo(b.third) })
        queue.add(Triple(start, fromDirection, 0L))
        val visited = mutableSetOf(start to fromDirection)
        while (queue.isNotEmpty()) {
            val (pos, from, steps) = queue.remove()
            for (towards in Direction4.entries.filter { it != from }) {
                val neighbor = pos.step(towards)
                val stepsToNeighbor =
                    allSteps
                        .getValue(grid.getValue(pos))
                        .first { it.fromDirection == from && it.toDirection == towards }
                        .steps
                        ?: continue
                if (isTarget(pos, towards)) {
                    return steps + stepsToNeighbor
                }
                if (neighbor !in grid) continue
                if ((neighbor to towards.opposite) in visited) {
                    continue
                }
                visited.add(neighbor to towards.opposite)
                queue.add(Triple(neighbor, towards.opposite, steps + stepsToNeighbor + 1))
            }
        }
        return null
    }

    fun solveRecursive(
        grid: Grid2d<Char>,
        allSteps: Map<Char, Collection<GridStep>>,
        fromDirection: Direction4,
        toDirection: Direction4,
    ): Long? {
        val starts =
            when (fromDirection) {
                Direction4.UP -> grid.keys.filter { it.y == grid.minY }
                Direction4.DOWN -> grid.keys.filter { it.y == grid.maxY }
                Direction4.LEFT -> grid.keys.filter { it.x == grid.minX }
                Direction4.RIGHT -> grid.keys.filter { it.x == grid.maxX }
            }
        return starts.asSequence().mapNotNull { solveRecursive(grid, allSteps, fromDirection, toDirection, it) }.minOrNull()
    }

    fun solveRecursive(
        grid: Grid2d<Char>,
        allSteps: Map<Char, Collection<GridStep>>,
    ): Collection<GridStep> =
        Direction4.entries.flatMap { fromDirection ->
            Direction4.entries.filter { it != fromDirection }.map { toDirection ->
                GridStep(
                    fromDirection = fromDirection,
                    toDirection = toDirection,
                    steps = solveRecursive(grid, allSteps, fromDirection, toDirection),
                )
            }
        }

    fun solve1(input: INPUT): String {
        val mundaneSolutions = input.associate { it.name to solveMundane(it.mundaneLayout) }
        val recursed =
            (1..8).fold(mundaneSolutions) { previousIteration, _ ->
                input.associate { it.name to solveRecursive(it.recursiveLayout, previousIteration) }
            }

        return solveRecursive(
            input.first { it.name == 'T' }.recursiveLayout,
            recursed,
            Direction4.LEFT,
            Direction4.RIGHT,
        )!!.toString()
    }

    fun solve2(input: INPUT): String {
        TODO()
    }

    val EXAMPLES_1 =
        listOf(
            """Room "T":

92tt9
2929t
TTt2T
ttt29
99t9t

##.##
##..#
..#..
#...#
##.##


Room "t":

t9tt9
9t2tt
t9t9t
tt22t
9tt29

##.##
##..#
..#..
#..##
##.##


Room "9":

92229
ttt9t
t2ttt
t9t29
9tt9t

##.##
###.#
..#..
#.###
##.##


Room "2":

92299
222t2
222t2
9t222
29229

##.##
#..##
..#..
##..#
##.##
""" to "19472200",
        )

    val EXAMPLES_2 = listOf("""input""" to "answer")
}
