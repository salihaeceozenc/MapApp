package com.example.mapapp.navigation

import com.example.mapapp.model.MapEdge
import com.example.mapapp.model.MapNode
import java.util.PriorityQueue

object DijkstraRouter {

    fun findShortestPath(
        startId: String,
        targetId: String,
        nodes: List<MapNode>,
        edges: List<MapEdge>
    ): List<MapNode> {
        if (startId == targetId) {
            return nodes.filter { node -> node.id == startId }
        }

        val nodeMap = nodes.associateBy { node -> node.id }
        val adjacency = mutableMapOf<String, MutableList<MapEdge>>()
        for (edge in edges) {
            adjacency.getOrPut(edge.fromNodeId) { mutableListOf() }.add(edge)
            adjacency.getOrPut(edge.toNodeId) { mutableListOf() }.add(
                MapEdge(edge.toNodeId, edge.fromNodeId, edge.weight)
            )
        }

        val distances = mutableMapOf<String, Float>().withDefault { Float.POSITIVE_INFINITY }
        val previous = mutableMapOf<String, String>()
        val visited = mutableSetOf<String>()

        val queue = PriorityQueue<Pair<String, Float>>(compareBy { pair -> pair.second })

        distances[startId] = 0f
        queue.add(startId to 0f)

        while (queue.isNotEmpty()) {
            val (currentId, currentDist) = queue.poll() ?: break
            if (!visited.add(currentId)) continue
            if (currentId == targetId) break

            val neighbors = adjacency[currentId].orEmpty()
            for (edge in neighbors) {
                val neighborId = edge.toNodeId
                if (neighborId in visited) continue

                val newDist = currentDist + edge.weight
                if (newDist < distances.getValue(neighborId)) {
                    distances[neighborId] = newDist
                    previous[neighborId] = currentId
                    queue.add(neighborId to newDist)
                }
            }
        }

        if (targetId !in previous) {
            return emptyList()
        }

        val path = mutableListOf<MapNode>()
        var step: String? = targetId
        while (step != null) {
            nodeMap[step]?.let { foundNode -> path.add(foundNode) }
            step = previous[step]
        }

        return path.reversed()
    }
}
