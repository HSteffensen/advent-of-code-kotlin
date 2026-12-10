package com.hsteffensen.y2026

import com.hsteffensen.readInput
import com.hsteffensen.runAvoidingWeirdGradleProblems
import com.hsteffensen.runSolution

fun main(): Unit =
    runAvoidingWeirdGradleProblems {
        with(Day07) {
            val input = readInput(YEAR, DAY)
            runSolution(1, ::parseInput, ::solve1, EXAMPLES_1, input)
            runSolution(1, ::parseInput, ::solve1Alt, EXAMPLES_1, input)
            runSolution(2, ::parseInput, ::solve2, EXAMPLES_2, input)
            runSolution(1, ::parseInputSystemOfEquations, ::solve1SystemOfEquations, EXAMPLES_1, input)
            runSolution(2, ::parseInputSystemOfEquations, ::solve2SystemOfEquations, EXAMPLES_2, input)
        }
    }

object Day07 {
    const val DAY: Int = 7

    sealed interface PointInstruction {
        fun getCoordinates(
            grid: MutableMap<String, Collection<PointInstruction>>,
            visited: List<String>,
        ): Pair<Int, Int>?

        val connected: Collection<String>
    }

    data class KnownPoint(
        val x: Int,
        val y: Int,
    ) : PointInstruction {
        override fun getCoordinates(
            grid: MutableMap<String, Collection<PointInstruction>>,
            visited: List<String>,
        ): Pair<Int, Int> = x to y

        override val connected: Collection<String> = emptyList()
    }

    data class RelativePoint(
        val referencePointName: String,
        val dx: Int,
        val dy: Int,
    ) : PointInstruction {
        override fun getCoordinates(
            grid: MutableMap<String, Collection<PointInstruction>>,
            visited: List<String>,
        ): Pair<Int, Int>? {
            if (referencePointName in visited) return null
            val (refX, refY) = grid[referencePointName]?.getCoordinates(grid, visited + referencePointName) ?: return null
            grid.merge(referencePointName, listOf(KnownPoint(refX, refY))) { a, b -> a + b }
            return (refX + dx) to (refY + dy)
        }

        override val connected: Collection<String> = listOf(referencePointName)
    }

    data class BetweenPoint(
        val firstPointName: String,
        val secondPointName: String,
    ) : PointInstruction {
        override fun getCoordinates(
            grid: MutableMap<String, Collection<PointInstruction>>,
            visited: List<String>,
        ): Pair<Int, Int>? {
            if (firstPointName in visited || secondPointName in visited) return null
            val (refXA, refYA) = grid[firstPointName]?.getCoordinates(grid, visited + firstPointName) ?: return null
            grid.merge(firstPointName, listOf(KnownPoint(refXA, refYA))) { a, b -> a + b }
            val (refXB, refYB) =
                grid[secondPointName]?.getCoordinates(grid, visited + secondPointName)
                    ?: return null
            grid.merge(secondPointName, listOf(KnownPoint(refXB, refYB))) { a, b -> a + b }
            return ((refXA + refXB) / 2) to ((refYA + refYB) / 2)
        }

        override val connected: Collection<String> = listOf(firstPointName, secondPointName)
    }

    data class InverseBetweenPoint(
        val betweenPointName: String,
        val acrossPointName: String,
    ) : PointInstruction {
        override fun getCoordinates(
            grid: MutableMap<String, Collection<PointInstruction>>,
            visited: List<String>,
        ): Pair<Int, Int>? {
            if (betweenPointName in visited || acrossPointName in visited) return null
            val (refXBetween, refYBetween) = grid[betweenPointName]?.getCoordinates(grid, visited + betweenPointName) ?: return null
            grid.merge(betweenPointName, listOf(KnownPoint(refXBetween, refYBetween))) { a, b -> a + b }
            val (refXAcross, refYAcross) =
                grid[acrossPointName]?.getCoordinates(grid, visited + acrossPointName)
                    ?: return null
            grid.merge(acrossPointName, listOf(KnownPoint(refXAcross, refYAcross))) { a, b -> a + b }
            val dx = refXBetween - refXAcross
            val dy = refYBetween - refYAcross
            return (refXBetween + dx) to (refYBetween + dy)
        }

        override val connected: Collection<String> = listOf(betweenPointName, acrossPointName)
    }

    fun Collection<PointInstruction>.getCoordinates(
        grid: MutableMap<String, Collection<PointInstruction>>,
        visited: List<String>,
    ): Pair<Int, Int>? =
        this.find { it is KnownPoint }?.getCoordinates(grid, visited) ?: this.firstNotNullOfOrNull { it.getCoordinates(grid, visited) }

    fun MutableMap<String, Collection<PointInstruction>>.extrapolateFromKnownPoints() {
        for ((_, pointInstructions) in this.entries.toList()) {
            val (x, y) = pointInstructions.firstNotNullOfOrNull { it as? KnownPoint } ?: continue
            for (instruction in pointInstructions) {
                when (instruction) {
                    is KnownPoint -> {
                        // don't need to extrapolate into a known point
                    }

                    is BetweenPoint -> {
                        val firstPoint = this[instruction.firstPointName]!!.firstNotNullOfOrNull { it as? KnownPoint }
                        val secondPoint = this[instruction.secondPointName]!!.firstNotNullOfOrNull { it as? KnownPoint }
                        if (firstPoint != null && secondPoint == null) {
                            val (x2, y2) = firstPoint
                            val dx = x - x2
                            val dy = y - y2
                            val knownSecondPoint = KnownPoint(x + dx, y + dy)
//                            println(
//                                "Extrapolated by $instruction from ${instruction.firstPointName}${x2 to y2}->$name${x to y} to ${instruction.secondPointName}=$knownSecondPoint",
//                            )
                            this[instruction.secondPointName] = this[instruction.secondPointName]!! + knownSecondPoint
                        } else if (firstPoint == null && secondPoint != null) {
                            val (x2, y2) = secondPoint
                            val dx = x - x2
                            val dy = y - y2
                            val knownFirstPoint = KnownPoint(x + dx, y + dy)
//                            println(
//                                "Extrapolated by $instruction from ${instruction.secondPointName}${x2 to y2}->$name${x to y} to ${instruction.firstPointName}=$knownFirstPoint",
//                            )
                            this[instruction.firstPointName] = this[instruction.firstPointName]!! + knownFirstPoint
                        }
                    }

                    is InverseBetweenPoint -> {
                        val betweenPoint = this[instruction.betweenPointName]!!.firstNotNullOfOrNull { it as? KnownPoint }
                        val acrossPoint = this[instruction.acrossPointName]!!.firstNotNullOfOrNull { it as? KnownPoint }
                        if (betweenPoint != null && acrossPoint == null) {
                            val (x2, y2) = betweenPoint
                            val dx = x2 - x
                            val dy = y2 - y
                            val knownAcrossPoint = KnownPoint(x2 + dx, y2 + dy)
//                            println(
//                                "Extrapolated by $instruction from $name${x to y}->${instruction.betweenPointName}${x2 to y2} to ${instruction.acrossPointName}=$knownAcrossPoint",
//                            )
                            this[instruction.acrossPointName] = this[instruction.acrossPointName]!! + knownAcrossPoint
                        } else if (betweenPoint == null && acrossPoint != null) {
                            val (x2, y2) = acrossPoint
                            val knownBetweenPoint = KnownPoint((x + x2) / 2, (y + y2) / 2)
//                            println(
//                                "Extrapolated by $instruction from $name${x to y}-between-${instruction.acrossPointName}${x2 to y2} to ${instruction.betweenPointName}=$knownBetweenPoint",
//                            )
                            this[instruction.betweenPointName] = this[instruction.betweenPointName]!! + knownBetweenPoint
                        }
                    }

                    is RelativePoint -> {
                        val otherPoint = this[instruction.referencePointName]!!.firstNotNullOfOrNull { it as? KnownPoint }
                        if (otherPoint == null) {
                            val knownOtherPoint = KnownPoint(x - instruction.dx, y - instruction.dy)
//                            println(
//                                "Extrapolated by $instruction from $name${x to y} to ${instruction.referencePointName}=$knownOtherPoint",
//                            )
                            this[instruction.referencePointName] =
                                this[instruction.referencePointName]!! + knownOtherPoint
                        }
                    }
                }
            }
        }
    }

    fun findPointsUntil(
        grid: MutableMap<String, Collection<PointInstruction>>,
        target: String,
    ): Pair<Int, Int>? {
        repeat(grid.size) {
            val frozen = grid.toMap()
            grid.extrapolateFromKnownPoints()
            val targetPoint = grid[target]!!.firstNotNullOfOrNull { it as? KnownPoint }
            if (targetPoint != null) return targetPoint.x to targetPoint.y
            check(grid != frozen) {
                val known = grid.filterValues { value -> value.any { it is KnownPoint } }
                val unknown = grid.filterValues { value -> value.none { it is KnownPoint } }
                val bridges =
                    known
                        .mapValues { (_, value) ->
                            value.filter {
                                unknown.keys.any { name -> name in it.connected }
                            }
                        }.filterValues { it.isNotEmpty() }
                """Failed to extrapolate any points:
 Known Points: ${known.size} points - $known
 Unknown Points: ${unknown.size} points - $unknown
 Bridges: ${bridges.size} points - $bridges
 """
            }
        }
        return null
    }

    typealias INPUT = Map<String, Collection<PointInstruction>>

    fun parseInput(input: String): INPUT {
        val firstPassGrid =
            input
                .trim()
                .lines()
                .asSequence()
                .flatMap { line ->
                    val name = line.split(" ").first()
                    when {
                        line.contains(" is at ") -> {
                            val coords = line.split(" is at ").last()
                            val (x, y) = coords.split(",")
                            listOf(name to KnownPoint(x.toInt(), y.toInt()))
                        }

                        line.contains(" from ") -> {
                            val (coords, relativePointName) = line.split(" is ").last().split(" from ")
                            val (dx, dy) = coords.split(",")
                            listOf(
                                name to RelativePoint(relativePointName, dx.toInt(), dy.toInt()),
                                relativePointName to RelativePoint(name, -dx.toInt(), -dy.toInt()),
                            )
                        }

                        line.contains(" is between ") -> {
                            val (firstPointName, secondPointName) = line.split(" is between ").last().split(" and ")
                            listOf(
                                name to BetweenPoint(firstPointName, secondPointName),
                                name to BetweenPoint(secondPointName, firstPointName),
                                firstPointName to InverseBetweenPoint(name, secondPointName),
                                secondPointName to InverseBetweenPoint(name, firstPointName),
                            )
                        }

                        else -> {
                            throw IllegalArgumentException("Unknown input line: '$line'")
                        }
                    }
                }.groupBy { it.first }

        val secondPassGrid: List<Pair<String, PointInstruction>> =
            firstPassGrid.flatMap { (name1, instructions1) ->
                val identicalPoints =
                    instructions1.flatMap { (_, instruction) ->
                        firstPassGrid.entries
                            .filter { (k, v) -> k != name1 && v.any { instruction == it.second } }
                            .map { name1 to RelativePoint(it.key, 0, 0) }
                    }
                val relativeInstructions1 = instructions1.mapNotNull { it.second as? RelativePoint }
                val betweenInstructions1 = instructions1.mapNotNull { it.second as? BetweenPoint }
                val inverseBetweenInstructions1 = instructions1.mapNotNull { it.second as? InverseBetweenPoint }
                val parallelInstructionsSimple =
                    relativeInstructions1
                        .flatMap { relativeInstruction2To1 ->
                            val name2 = relativeInstruction2To1.referencePointName
                            betweenInstructions1.flatMap {
                                if (it.firstPointName == name2) {
                                    // 1 is between 2 and 3, so the vector to 2 is flipped
                                    listOf(
                                        name1 to
                                            RelativePoint(
                                                it.secondPointName,
                                                -relativeInstruction2To1.dx,
                                                -relativeInstruction2To1.dy,
                                            ),
                                        it.secondPointName to
                                            RelativePoint(name1, relativeInstruction2To1.dx, relativeInstruction2To1.dy),
                                    )
                                } else {
                                    emptyList()
                                }
                            } +
                                inverseBetweenInstructions1.flatMap {
                                    if (it.betweenPointName == name2) {
                                        // 2 is between 1 and 3, so vector 1to3 is double the 1to2 vector
                                        listOf(
                                            name1 to
                                                RelativePoint(
                                                    it.acrossPointName,
                                                    2 * relativeInstruction2To1.dx,
                                                    2 * relativeInstruction2To1.dy,
                                                ),
                                            it.acrossPointName to
                                                RelativePoint(
                                                    name1,
                                                    -2 * relativeInstruction2To1.dx,
                                                    -2 * relativeInstruction2To1.dy,
                                                ),
                                        )
                                    } else if (it.acrossPointName == name2) {
                                        // 3 is between 1 and 2, so vector 1to3 is half the 1to2 vector
                                        listOf(
                                            name1 to
                                                RelativePoint(
                                                    it.betweenPointName,
                                                    relativeInstruction2To1.dx / 2,
                                                    relativeInstruction2To1.dy / 2,
                                                ),
                                            it.betweenPointName to
                                                RelativePoint(
                                                    name1,
                                                    -relativeInstruction2To1.dx / 2,
                                                    -relativeInstruction2To1.dy / 2,
                                                ),
                                        )
                                    } else {
                                        emptyList()
                                    }
                                }
                        }
                val parallelInstructionsComplicated =
                    relativeInstructions1
                        .flatMap { relativeInstruction2To1 ->
                            val name2 = relativeInstruction2To1.referencePointName
                            val instructions2 = firstPassGrid[name2]!!
                            val betweenInstructions2 = instructions2.mapNotNull { it.second as? BetweenPoint }
                            val inverseBetweenInstructions2 = instructions2.mapNotNull { it.second as? InverseBetweenPoint }

                            betweenInstructions1.flatMap { between1 ->
                                val name3 = between1.firstPointName
                                val relativeInstruction3 =
                                    firstPassGrid[name3]!!.mapNotNull { it.second as? RelativePoint }.find {
                                        it.dx == relativeInstruction2To1.dx && it.dy == relativeInstruction2To1.dy
                                    }
                                if (relativeInstruction3 != null) {
                                    val parallelBetween2 =
                                        betweenInstructions2.find {
                                            it.firstPointName == relativeInstruction3.referencePointName
                                        }
                                    if (parallelBetween2 != null) {
                                        val name5 = between1.secondPointName
                                        val name6 = parallelBetween2.secondPointName
                                        listOf(
                                            name5 to RelativePoint(name6, relativeInstruction2To1.dx, relativeInstruction2To1.dy),
                                            name6 to RelativePoint(name5, -relativeInstruction2To1.dx, -relativeInstruction2To1.dy),
                                        )
                                    } else {
                                        emptyList()
                                    }
                                } else {
                                    emptyList()
                                }
                            } +
                                inverseBetweenInstructions1.flatMap { inverseBetween1 ->
                                    val name3 = inverseBetween1.acrossPointName
                                    val relativeInstruction3 =
                                        firstPassGrid[name3]!!.mapNotNull { it.second as? RelativePoint }.find {
                                            it.dx == relativeInstruction2To1.dx && it.dy == relativeInstruction2To1.dy
                                        }
                                    if (relativeInstruction3 != null) {
                                        val parallelBetween2 =
                                            inverseBetweenInstructions2.find {
                                                it.acrossPointName == relativeInstruction3.referencePointName
                                            }
                                        if (parallelBetween2 != null) {
                                            val name5 = inverseBetween1.betweenPointName
                                            val name6 = parallelBetween2.betweenPointName
                                            listOf(
                                                name5 to RelativePoint(name6, relativeInstruction2To1.dx, relativeInstruction2To1.dy),
                                                name6 to RelativePoint(name5, -relativeInstruction2To1.dx, -relativeInstruction2To1.dy),
                                            )
                                        } else {
                                            emptyList()
                                        }
                                    } else {
                                        emptyList()
                                    }
                                }
                        }
                instructions1 + identicalPoints + parallelInstructionsSimple + parallelInstructionsComplicated
            }

        return secondPassGrid.groupBy { it.first }.mapValues { (_, value) -> value.map { it.second } }
    }

    fun solve1(input: INPUT): String {
        val grid = input.toMutableMap()
        val shovelPoint = grid["SHOVEL"]!!.getCoordinates(grid, listOf("SHOVEL"))!!
        return "${shovelPoint.first},${shovelPoint.second}"
    }

    fun solve1Alt(input: INPUT): String {
        val grid = input.toMutableMap()
        val shovelPoint = findPointsUntil(grid, "SHOVEL")!!
        return "${shovelPoint.first},${shovelPoint.second}"
    }

    fun solve2(input: INPUT): String {
        val grid = input.toMutableMap()
        val shovelPoint = findPointsUntil(grid, "X")!!
        return "${shovelPoint.first},${shovelPoint.second}"
    }

    data class InputSystemOfEquations(
        val xEquations: List<List<Int>>,
        val yEquations: List<List<Int>>,
        val variablesInOrder: List<String>,
    )

    fun parseInputSystemOfEquations(input: String): InputSystemOfEquations {
        val grid =
            input
                .trim()
                .lines()
                .associate { line ->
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
        val variables: List<String> =
            (
                grid.keys.toList() +
                    grid.values.flatMap {
                        when (it) {
                            is BetweenPoint -> listOf(it.firstPointName, it.secondPointName)
                            is InverseBetweenPoint -> listOf(it.betweenPointName, it.acrossPointName)
                            is KnownPoint -> emptyList()
                            is RelativePoint -> listOf(it.referencePointName)
                        }
                    }
            ).groupBy { it }.filter { (k, v) -> v.size > 1 || k == "SHOVEL" || k == "X" }.keys.sorted()
        val xEquations =
            grid.map { (name, instruction) ->
                variables.map { v ->
                    when (instruction) {
                        // A is between B and C
                        // A = (B+C)/2
                        // 2A = B + C
                        // 2A -B -C = 0
                        is BetweenPoint -> {
                            when (v) {
                                name -> 2
                                instruction.firstPointName, instruction.secondPointName -> -1
                                else -> 0
                            }
                        }

                        //
                        is InverseBetweenPoint -> {
                            throw IllegalStateException("Shouldn't be reached")
                        }

                        // A is at I,_
                        // A.x = I
                        is KnownPoint -> {
                            if (v == name) 1 else 0
                        }

                        // A is +I,_ from B
                        // A = B + I
                        // A - B = I
                        is RelativePoint -> {
                            when (v) {
                                name -> 1
                                instruction.referencePointName -> -1
                                else -> 0
                            }
                        }
                    }
                } +
                    when (instruction) {
                        is BetweenPoint -> 0
                        is InverseBetweenPoint -> 0
                        is KnownPoint -> instruction.x
                        is RelativePoint -> instruction.dx
                    }
            }

        val yEquations =
            grid.map { (name, instruction) ->
                variables.map { v ->
                    when (instruction) {
                        // A is between B and C
                        // A = (B+C)/2
                        // 2A = B + C
                        // 2A -B -C = 0
                        is BetweenPoint -> {
                            when (v) {
                                name -> 2
                                instruction.firstPointName, instruction.secondPointName -> -1
                                else -> 0
                            }
                        }

                        //
                        is InverseBetweenPoint -> {
                            throw IllegalStateException("Shouldn't be reached")
                        }

                        // A is at I,_
                        // A.x = I
                        is KnownPoint -> {
                            if (v == name) 1 else 0
                        }

                        // A is +I,_ from B
                        // A = B + I
                        // A - B = I
                        is RelativePoint -> {
                            when (v) {
                                name -> 1
                                instruction.referencePointName -> -1
                                else -> 0
                            }
                        }
                    }
                } +
                    when (instruction) {
                        is BetweenPoint -> 0
                        is InverseBetweenPoint -> 0
                        is KnownPoint -> instruction.y
                        is RelativePoint -> instruction.dy
                    }
            }
        return InputSystemOfEquations(
            xEquations = xEquations.filter { equation -> equation.any { it != 0 } },
            yEquations = yEquations.filter { equation -> equation.any { it != 0 } },
            variablesInOrder = variables,
        )
    }

    fun solveSystemOfEquations(
        equations: List<List<Int>>,
        targetIndex: Int,
    ): Int {
        val equations = equations.map { eq -> eq.map { it.toDouble() } }.shuffled().toMutableList()
        for (currentIndex in equations.indices) {
            val variableIndex = TODO()
        }
        return equations.first { it[targetIndex].toInt() == 1 }.last().toInt()
    }

    fun InputSystemOfEquations.solveXY(target: String): Pair<Int, Int> {
        val targetIndex = variablesInOrder.indexOf(target)
        val solvedX = solveSystemOfEquations(xEquations, targetIndex)
        val solvedY = solveSystemOfEquations(yEquations, targetIndex)
        return solvedX to solvedY
    }

    fun solve1SystemOfEquations(input: InputSystemOfEquations): String {
        val shovelPoint = input.solveXY("SHOVEL")
        check(shovelPoint.first != 0 || shovelPoint.second != 0) { "Failed to find the shovel location" }
        return "${shovelPoint.first},${shovelPoint.second}"
    }

    fun solve2SystemOfEquations(input: InputSystemOfEquations): String {
        val xPoint = input.solveXY("X")
        check(xPoint.first != 0 || xPoint.second != 0) { "Failed to find X location" }
        return "${xPoint.first},${xPoint.second}"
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

    val EXAMPLES_2 =
        listOf(
            """A is at 0,0
A is between B and X
B is 10,10 from X
        """ to "-5,-5",
            """A is at 0,0
B is between A and X
B is 10,10 from X
        """ to "-20,-20",
            """A is at 0,0
X is between A and B
B is 10,10 from X
        """ to "10,10",
            """A is at 0,0
B is between A and F
C is +1,+1 from B
C is between X and E
E is +1,+1 from F
        """ to "1,1",
            """A is at 0,0
A is between B and F
C is +1,+1 from B
X is between C and E
E is +1,+1 from F
        """ to "1,1",
        )
}
