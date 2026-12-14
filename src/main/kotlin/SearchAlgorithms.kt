package com.hsteffensen

import java.util.*

fun <POSITION> aStarSearchWithEdgeCosts(
    startPositions: Collection<POSITION>,
    getNeighborsWithEdgeCosts: (POSITION) -> Collection<Pair<POSITION, Long>>,
    estimateDistanceToGoal: (POSITION) -> Long,
    goalState: (POSITION) -> Boolean,
): Pair<List<POSITION>, Long>? {
    val visited = startPositions.associateWith { 0L }.toMutableMap()
    val pathToStart = mutableMapOf<POSITION, POSITION>()
    val queue =
        PriorityQueue<Triple<POSITION, Long, Long>>(
            Comparator { (_, aCost, aHeuristic), (_, bCost, bHeuristic) ->
                val firstComparison = (aCost + aHeuristic).compareTo(bCost + bHeuristic)
                if (firstComparison != 0) {
                    firstComparison
                } else {
                    aCost.compareTo(bCost)
                }
            },
        )
    queue.addAll(startPositions.map { Triple(it, 0, estimateDistanceToGoal(it)) })
    while (queue.isNotEmpty()) {
        val (pos, costToPos) = queue.remove()
        if (goalState(pos)) {
            return buildList {
                var p: POSITION? = pos
                while (p != null) {
                    add(p)
                    p = pathToStart[p]
                }
            }.reversed() to costToPos
        }
        for ((neighbor, costPosToNeighbor) in getNeighborsWithEdgeCosts(pos)) {
            val costToNeighbor = costToPos + costPosToNeighbor
            val previouslySeenCostToNeighbor = visited[neighbor]
            if (previouslySeenCostToNeighbor == null || previouslySeenCostToNeighbor > costToNeighbor) {
                visited[neighbor] = costToNeighbor
                pathToStart[neighbor] = pos
                queue.add(Triple(neighbor, costToNeighbor, estimateDistanceToGoal(neighbor)))
            }
        }
    }
    return null
}

fun <POSITION> aStarSearchWithoutEdgeCosts(
    startPositions: Collection<POSITION>,
    getNeighbors: (POSITION) -> Collection<POSITION>,
    estimateDistanceToGoal: (POSITION) -> Long,
    goalState: (POSITION) -> Boolean,
): Pair<List<POSITION>, Long>? {
    val visited = startPositions.associateWith { 0L }.toMutableMap()
    val pathToStart = mutableMapOf<POSITION, POSITION>()
    val queue =
        PriorityQueue<Triple<POSITION, Long, Long>>(
            Comparator { (_, aCost, aHeuristic), (_, bCost, bHeuristic) ->
                val firstComparison = (aCost + aHeuristic).compareTo(bCost + bHeuristic)
                if (firstComparison != 0) {
                    firstComparison
                } else {
                    aCost.compareTo(bCost)
                }
            },
        )
    queue.addAll(startPositions.map { Triple(it, 0, estimateDistanceToGoal(it)) })
    while (queue.isNotEmpty()) {
        val (pos, costToPos) = queue.remove()
        for (neighbor in getNeighbors(pos)) {
            val costToNeighbor = costToPos + 1
            if (goalState(neighbor)) {
                // end search early because there can't be a faster option in the queue when all the edge costs are 1 and the heuristic is admissible
                return buildList {
                    add(neighbor)
                    var p: POSITION? = pos
                    while (p != null) {
                        add(p)
                        p = pathToStart[p]
                    }
                }.reversed() to costToNeighbor
            }
            val previouslySeenCostToNeighbor = visited[neighbor]
            if (previouslySeenCostToNeighbor == null || previouslySeenCostToNeighbor > costToNeighbor) {
                visited[neighbor] = costToNeighbor
                pathToStart[neighbor] = pos
                queue.add(Triple(neighbor, costToNeighbor, estimateDistanceToGoal(neighbor)))
            }
        }
    }
    return null
}
