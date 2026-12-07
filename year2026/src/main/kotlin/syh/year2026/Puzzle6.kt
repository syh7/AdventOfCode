package syh.year2026

import syh.library.AbstractAocDay
import syh.library.Coord
import syh.library.Graph


class Puzzle6 : AbstractAocDay(6) {
    override fun doA(file: String): String {
        val neighbourInstr = readSingleLineFile(file).map { str ->
            val (idStr, neighbours) = str.split("-")
            idStr.toInt() to neighbours.split(",").map(String::toInt)
        }

        val graphA = Graph<Int>()
        val graphB = Graph<Int>()
        val graphC = Graph<Int>()

        for ((id, neighbours) in neighbourInstr) {
            for (neighbour in neighbours) {
                graphA.addEdge(id, neighbour, 1)
                graphA.addEdge(neighbour, id, 1)
                graphB.addEdge(id, neighbour, 1)
                graphB.addEdge(neighbour, id, 1)
                graphC.addEdge(id, neighbour, 1)
                graphC.addEdge(neighbour, id, 1)
            }
        }

        val corners = graphA.getNode { it.neighbours.size == 2 }.map { it.value }
        println("corners: $corners")

        // four corners
        // do dijkstra from corner to find distance to all nodes
        // distance from all corners to the centre should be the same
        // the other nodes should have different distances
        // one corner for baseline
        // second corner to create a diagonal
        // third corner to make diagonal into the centre

        val dijkstraA = graphA.dijkstra(corners[0])
        val dijkstraB = graphB.dijkstra(corners[1])
        val dijkstraC = graphC.dijkstra(corners[2])

        val centrePieces = dijkstraA.filter { nodeA ->
            val nodeB = dijkstraB.first { it.value == nodeA.value }
            if (nodeB.distance != nodeA.distance) {
                return@filter false
            }

            val nodeC = dijkstraC.first { it.value == nodeA.value }
            return@filter nodeC.distance == nodeA.distance
        }

        println("centre: $centrePieces")

        return centrePieces[0].value.toString()

        // possible future: we know it is a square so maybe we can do some corner math with that after doing dijkstra once to remove the 3rd dijkstra
    }

    override fun doB(file: String): String {
        val coord1 = if (file == "test") Coord(11, 20) else Coord(47, 30)
        val coord2 = if (file == "test") Coord(10, 22) else Coord(29, 59)
        val coord3 = if (file == "test") Coord(12, 20) else Coord(56, 35)
        val nodeToCheck = if (file == "test") 7 else 2026

        val neighbourInstr = readSingleLineFile(file).map { str ->
            val (idStr, neighbours) = str.split("-")
            idStr.toInt() to neighbours.split(",").map(String::toInt).toSet()
        }
        val neighbourMap = mutableMapOf<Int, Set<Int>>()
        for ((id, neighbours) in neighbourInstr) {
            neighbourMap[id] = neighbours + (neighbourMap[id] ?: setOf())
            for (neighbour in neighbours) {
                neighbourMap[neighbour] = setOf(id) + (neighbourMap[neighbour] ?: setOf())
            }
        }

        //The light with ID 1 goes at coordinates 47,30.
        //The light with ID 2 goes at coordinates 29,59.
        //The light with ID 3 goes at coordinates 56,35.
        val seen: MutableList<Int> = ArrayList()
        for (key in neighbourMap.keys) {
            if (neighbourMap[key]!!.size == 2) {
                seen.add(key)
            }
        }
        val onesDistFromCorners = helper(neighbourMap, 1, seen)
        val threesDistFromCorners = helper(neighbourMap, 3, seen)
        val targetDistFromCorners = helper(neighbourMap, nodeToCheck, seen)

        //only three corners needed since 3 corners necessarily contains at least one corner from each diagonal pair
        val diffFromCorner1 = onesDistFromCorners[0] - threesDistFromCorners[0]
        val diffFromCorner2 = onesDistFromCorners[1] - threesDistFromCorners[1]
        val diffFromCorner3 = onesDistFromCorners[2] - threesDistFromCorners[2]
        var sum = 0
        var diff = 0
        if (diffFromCorner1 == 9 + 5) { //pos, pos corner
            sum = coord1.row + coord1.column + onesDistFromCorners[0] - targetDistFromCorners[0]
        }
        if (diffFromCorner1 == 9 - 5) { //pos, neg corner
            diff = coord1.row - coord1.column + onesDistFromCorners[0] - targetDistFromCorners[0]
        }
        if (diffFromCorner1 == -9 + 5) { //neg, pos corner
            diff = coord1.row - coord1.column + targetDistFromCorners[0] - onesDistFromCorners[0]
        }
        if (diffFromCorner1 == -9 - 5) { //neg, neg corner
            sum = coord1.row + coord1.column - onesDistFromCorners[0] + targetDistFromCorners[0]
        }

        if (diffFromCorner2 == 9 + 5) { //pos, pos corner
            sum = coord1.row + coord1.column + onesDistFromCorners[1] - targetDistFromCorners[1]
        }
        if (diffFromCorner2 == 9 - 5) { //pos, neg corner
            diff = coord1.row - coord1.column + onesDistFromCorners[1] - targetDistFromCorners[1]
        }
        if (diffFromCorner2 == -9 + 5) { //neg, pos corner
            diff = coord1.row - coord1.column + targetDistFromCorners[1] - onesDistFromCorners[1]
        }
        if (diffFromCorner2 == -9 - 5) { //neg, neg corner
            sum = coord1.row + coord1.column - onesDistFromCorners[1] + targetDistFromCorners[1]
        }

        if (diffFromCorner3 == 9 + 5) { //pos, pos corner
            sum = coord1.row + coord1.column + onesDistFromCorners[2] - targetDistFromCorners[2]
        }
        if (diffFromCorner3 == 9 - 5) { //pos, neg corner
            diff = coord1.row - coord1.column + onesDistFromCorners[2] - targetDistFromCorners[2]
        }
        if (diffFromCorner3 == -9 + 5) { //neg, pos corner
            diff = coord1.row - coord1.column + targetDistFromCorners[2] - onesDistFromCorners[2]
        }
        if (diffFromCorner3 == -9 - 5) { //neg, neg corner
            sum = coord1.row + coord1.column - onesDistFromCorners[2] + targetDistFromCorners[2]
        }

        val x = (sum + diff) / 2
        val y = (sum - diff) / 2
        return "$x,$y"
    }

    fun helper(connections: MutableMap<Int, Set<Int>>, start: Int, corners: MutableList<Int>): MutableList<Int> {
        val result: MutableList<Int> = ArrayList()
        for (i in corners.indices) {
            var bfs: MutableSet<Int> = HashSet()
            bfs.add(corners[i])
            var dist = 0
            while (!bfs.contains(start)) {
                dist++
                val nextSeen: MutableSet<Int> = HashSet()
                for (s in bfs) {
                    nextSeen.addAll(connections[s]!!)
                }
                bfs = nextSeen
            }
            result.add(dist)
        }
        return result
    }

}