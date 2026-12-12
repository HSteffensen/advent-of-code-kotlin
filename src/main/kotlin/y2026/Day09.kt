package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day09) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(1, ::parseInput, ::solve1Alt, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
        }
    }

object Day09 {
    const val DAY: Int = 9

    enum class Direction(
        val dx: Int,
        val dy: Int,
    ) {
        UP(0, -1),
        DOWN(0, 1),
        LEFT(-1, 0),
        RIGHT(1, 0),
        ;

        val opposite
            get() =
                when (this) {
                    UP -> DOWN
                    DOWN -> UP
                    LEFT -> RIGHT
                    RIGHT -> LEFT
                }

        val orthogonals
            get() =
                when (this) {
                    UP, DOWN -> setOf(LEFT, RIGHT)
                    LEFT, RIGHT -> setOf(UP, DOWN)
                }
    }

    enum class Trace(
        val char: Char,
        val printTime: Int,
        val connectionUp: Boolean?,
        val connectionDown: Boolean?,
        val connectionLeft: Boolean?,
        val connectionRight: Boolean?,
        val connectedDirections: Set<Direction>,
    ) {
        OBSTRUCTION('#', 0, false, false, false, false, emptySet()),
        DAMAGED('.', 0, null, null, null, null, Direction.entries.toSet()),
        VERTICAL('|', 2, true, true, false, false, setOf(Direction.UP, Direction.DOWN)),
        HORIZONTAL('-', 3, false, false, true, true, setOf(Direction.LEFT, Direction.RIGHT)),
        DOWN_RIGHT('F', 5, false, true, false, true, setOf(Direction.DOWN, Direction.RIGHT)),
        DOWN_LEFT('7', 7, false, true, true, false, setOf(Direction.DOWN, Direction.LEFT)),
        UP_RIGHT('L', 11, true, false, false, true, setOf(Direction.UP, Direction.RIGHT)),
        UP_LEFT('J', 13, true, false, true, false, setOf(Direction.UP, Direction.LEFT)),
    }

    typealias TraceGrid = Map<Pair<Int, Int>, Trace>

    fun parseInput(input: String): TraceGrid =
        input
            .trim()
            .lines()
            .withIndex()
            .flatMap { (y, line) ->
                line.withIndex().map { (x, c) ->
                    (x to y) to Trace.entries.first { it.char == c }
                }
            }.toMap()

    fun MutableMap<Pair<Int, Int>, Trace>.possibleTraces(pos: Pair<Int, Int>): Collection<Trace> {
        val currentTrace = getOrDefault(pos, Trace.OBSTRUCTION)
        if (currentTrace != Trace.DAMAGED) return setOf(currentTrace)

        val (x, y) = pos
        val upConnected = getOrDefault(x to y - 1, Trace.OBSTRUCTION).connectionDown
        val downConnected = getOrDefault(x to y + 1, Trace.OBSTRUCTION).connectionUp
        val leftConnected = getOrDefault(x - 1 to y, Trace.OBSTRUCTION).connectionRight
        val rightConnected = getOrDefault(x + 1 to y, Trace.OBSTRUCTION).connectionLeft
        val candidates = mutableSetOf(Trace.VERTICAL, Trace.HORIZONTAL, Trace.DOWN_RIGHT, Trace.DOWN_LEFT, Trace.UP_RIGHT, Trace.UP_LEFT)
        if (upConnected == true) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.DOWN_LEFT, Trace.DOWN_RIGHT))
        }
        if (upConnected == false) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.UP_LEFT, Trace.UP_RIGHT))
        }
        if (downConnected == true) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.UP_LEFT, Trace.UP_RIGHT))
        }
        if (downConnected == false) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.DOWN_LEFT, Trace.DOWN_RIGHT))
        }
        if (leftConnected == true) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.UP_RIGHT, Trace.DOWN_RIGHT))
        }
        if (leftConnected == false) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.UP_LEFT, Trace.DOWN_LEFT))
        }
        if (rightConnected == true) {
            candidates.removeAll(setOf(Trace.VERTICAL, Trace.UP_LEFT, Trace.DOWN_LEFT))
        }
        if (rightConnected == false) {
            candidates.removeAll(setOf(Trace.HORIZONTAL, Trace.UP_RIGHT, Trace.DOWN_RIGHT))
        }
        return candidates
    }

    fun TraceGrid.deduceDamagedTraces(): TraceGrid {
        val grid = this.toMutableMap()
        var updated = true
        while (updated) {
            updated = false
            for (pos in grid.filterValues { it == Trace.DAMAGED }.keys) {
                val newTrace = grid.possibleTraces(pos).singleOrNull()
                if (newTrace != null) {
                    grid[pos] = newTrace
                    updated = true
                }
            }
        }
        return grid
    }

    fun Map<Pair<Int, Int>, Trace>.printTime(): Long =
        entries.sumOf { (pos, trace) -> trace.printTime.toLong() * (1L + 1000L * pos.first.toLong() + pos.second.toLong()) }

    fun Map<Pair<Int, Int>, Trace>.prettyString(): String {
        if (isEmpty()) return ""
        val minX = keys.minOf { it.first }
        val maxX = keys.maxOf { it.first }
        val minY = keys.minOf { it.second }
        val maxY = keys.maxOf { it.second }
        return (minY..maxY).joinToString("\n") { y ->
            (minX..maxX).joinToString("") { x ->
                getOrDefault(x to y, Trace.DAMAGED).char.toString()
            }
        } +
            "\n"
    }

    fun solve1(input: TraceGrid): String = input.deduceDamagedTraces().printTime().toString()

    typealias DirectionGrid = Map<Pair<Int, Int>, Set<Direction>>

    fun TraceGrid.toDirections(): DirectionGrid = mapValues { (_, it) -> it.connectedDirections }

    fun DirectionGrid.toTraces(): TraceGrid =
        mapValues { (_, directions) ->
            Trace.entries.firstOrNull { it.connectedDirections == directions }
                ?: Trace.DAMAGED
        }

    fun DirectionGrid.deduceAvailableDirections(): DirectionGrid {
        val grid = this.toMutableMap()
        var updated = true
        while (updated) {
            updated = false
            grid.forEach { (pos, directions) ->
                if (directions.size <= 2) return@forEach
                val (x, y) = pos
                val connectableDirections =
                    directions.filterTo(HashSet()) { direction ->
                        val neighborPos = x + direction.dx to y + direction.dy
                        val neighborConnections = grid.getOrDefault(neighborPos, emptySet())
                        val connectable = direction.opposite in neighborConnections
                        if (!connectable) {
                            updated = true
                        }
                        connectable
                    }
                val forceConnectDirections =
                    connectableDirections.filterTo(HashSet()) { direction ->
                        val neighborPos = x + direction.dx to y + direction.dy
                        val neighborConnections = grid.getOrDefault(neighborPos, emptySet())
                        neighborConnections.size == 2
                    }
                grid[pos] =
                    if (forceConnectDirections.size == 2) {
                        updated = true
                        forceConnectDirections
                    } else {
                        connectableDirections
                    }
            }
        }
        return grid
    }

    fun solve1Alt(input: TraceGrid): String =
        input
            .toDirections()
            .deduceAvailableDirections()
            .toTraces()
            .printTime()
            .toString()

    fun DirectionGrid.checkSingleLoop(): Boolean {
        if (values.any { it.size > 2 }) return false
        val (startPos, startDirections) = entries.first { it.value.size == 2 }
        val startDirection = startDirections.first()
        val visited = mutableSetOf<Pair<Int, Int>>()
        var currentPos = startPos
        var currentDirection = startDirection
        while (currentPos !in visited) {
            visited.add(currentPos)
            currentPos = currentPos.first + currentDirection.dx to currentPos.second + currentDirection.dy
            currentDirection = (getValue(currentPos) - currentDirection.opposite).single()
        }
        val nonObstructedPositions = filterValues { it.isNotEmpty() }.keys
        return nonObstructedPositions == visited
    }

    fun DirectionGrid.splitNeighboringDamaged(
        pos: Pair<Int, Int>,
        direction: Direction,
    ): DirectionGrid {
        val neighbor = pos.first + direction.dx to pos.second + direction.dy
        check(pos in this) { "Expected pos $pos to be in grid for splitNeighboringDamaged" }
        check(neighbor in this) { "Expected neighbor $neighbor to be in grid for splitNeighboringDamaged" }
        check(getValue(pos).size > 2) { "Expected pos $pos to be a damaged trace in splitNeighboringDamaged" }
        check(getValue(neighbor).size > 2) { "Expected neighbor $pos to be a damaged trace in splitNeighboringDamaged" }
        val newGrid =
            mapValues { (p, directions) ->
                when (p) {
                    pos -> directions.filterTo(HashSet()) { it != direction }
                    neighbor -> directions.filterTo(HashSet()) { it != direction.opposite }
                    else -> directions
                }
            }
        return newGrid.deduceAvailableDirections()
    }

    fun DirectionGrid.connectIntoLoops(): DirectionGrid? {
        // TODO: group the DAMAGED into clusters, and solve each cluster separately
        if (this.none { it.value.size > 2 }) {
            return this
        }
        val (damagedPos, damagedPosDirections) =
            entries.firstOrNull { (_, directions) -> directions.size == 3 }
                ?: entries.first { (_, directions) -> directions.size > 2 }
        // a damaged trace is guaranteed to have some damaged neighbor, if we are approaching a correct solution
        val damagedNeighborDirections =
            damagedPosDirections.filter { direction ->
                getOrDefault(damagedPos.first + direction.dx to damagedPos.second + direction.dy, emptySet()).size > 2
            }
        if (damagedNeighborDirections.isEmpty()) return null // reached contradiction
        for (direction in damagedNeighborDirections) {
            val searchResult = splitNeighboringDamaged(damagedPos, direction).connectIntoLoops()
            if (searchResult != null) {
                return searchResult
            }
        }
        return null
    }

    fun DirectionGrid.searchSingleLoop(): DirectionGrid {
        val damagedSquarePositions =
            filter { (pos, directions) ->
                if (Direction.DOWN !in directions || Direction.RIGHT !in directions) return@filter false
                val (x, y) = pos
                getValue(x + 1 to y).size > 2 && getValue(x to y + 1).size > 2 && getValue(x + 1 to y + 1).size > 2
            }.keys
        val loopGrid = connectIntoLoops()
        checkNotNull(loopGrid) { "Failed to connect grid into loops" }
        val grid = loopGrid.toMutableMap()
        while (!grid.checkSingleLoop()) {
            val randomDamagedPos = damagedSquarePositions.random()
            val directions = grid.getValue(randomDamagedPos)
            if (Direction.RIGHT !in directions && Direction.DOWN !in directions && directions != Trace.DOWN_RIGHT.connectedDirections) {
                // need exactly 1 of right or down present or else we can't swap
                continue
            }
            val rightPos = randomDamagedPos.first + 1 to randomDamagedPos.second
            val downPos = randomDamagedPos.first to randomDamagedPos.second + 1
            val downRightPos = randomDamagedPos.first + 1 to randomDamagedPos.second + 1
            if (directions.contains(Direction.RIGHT)) {
                grid.compute(randomDamagedPos) { _, directions -> directions!! - Direction.RIGHT + Direction.DOWN }
                grid.compute(rightPos) { _, directions -> directions!! - Direction.LEFT + Direction.DOWN }
                grid.compute(downPos) { _, directions -> directions!! - Direction.RIGHT + Direction.UP }
                grid.compute(downRightPos) { _, directions -> directions!! - Direction.LEFT + Direction.UP }
            } else { // directions known to contain DOWN, because of earlier if check
                grid.compute(randomDamagedPos) { _, directions -> directions!! - Direction.DOWN + Direction.RIGHT }
                grid.compute(rightPos) { _, directions -> directions!! - Direction.DOWN + Direction.LEFT }
                grid.compute(downPos) { _, directions -> directions!! - Direction.UP + Direction.RIGHT }
                grid.compute(downRightPos) { _, directions -> directions!! - Direction.UP + Direction.LEFT }
            }
        }
        return grid
    }

    fun solve2(input: TraceGrid): String =
        input
            .toDirections()
            .deduceAvailableDirections()
            .searchSingleLoop()
            .toTraces()
            .printTime()
            .toString()

    val EXAMPLES_1 =
        listOf(
            """...#..
......
F...F.
L..7..
......
...#..
""" to "290521",
            """F-7
|#|
L-J
""" to "50104",
            """..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
""" to "1853455",
        )

    val EXAMPLES_2 =
        listOf(
            """F-7
|#|
L-J
""" to "50104",
            """...#..
......
F...F.
L..7..
......
...#..
""" to "662985",
            """..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
""" to "2663193",
        )
}
