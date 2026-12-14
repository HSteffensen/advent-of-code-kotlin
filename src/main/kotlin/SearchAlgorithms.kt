package com.hsteffensen

import java.util.*

fun <POSITION> aStarSearch(
    startPositions: Collection<POSITION>,
    getNeighborsWithEdgeCosts: (POSITION) -> Collection<Pair<POSITION, Long>>,
    costHeuristic: (POSITION) -> Long,
    hasReachedTargetState: (POSITION) -> Boolean,
): Pair<POSITION, Long>? {
    val visited = startPositions.associateWith { 0L }.toMutableMap()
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
    queue.addAll(startPositions.map { Triple(it, 0, costHeuristic(it)) })
    while (queue.isNotEmpty()) {
        val (pos, costToPos) = queue.remove()
        for ((neighbor, costPosToNeighbor) in getNeighborsWithEdgeCosts(pos)) {
            val costToNeighbor = costToPos + costPosToNeighbor
            if (hasReachedTargetState(neighbor)) return neighbor to costToNeighbor
            val previouslySeenCostToNeighbor = visited[neighbor]
            if (previouslySeenCostToNeighbor == null || previouslySeenCostToNeighbor > costToNeighbor) {
                visited[neighbor] = costToNeighbor
                queue.add(Triple(neighbor, costToNeighbor, costHeuristic(neighbor)))
            }
        }
    }
    return null
}
