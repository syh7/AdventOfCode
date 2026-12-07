package syh.year2026

import syh.library.AbstractAocDay
import syh.library.Coord
import syh.library.Direction
import syh.library.GaussianSolver

class Puzzle7 : AbstractAocDay(7) {
    override fun doA(file: String): String {
        val instructions = readSingleLineFile(file).associate {
            val (id, rest) = it.split(" ", limit = 2)
            id to rest.trim()
        }
        instructions.forEach { println(it) }

        val coord = dfsLocationA(instructions, mutableMapOf(), "SHOVEL")

        return "${coord.row},${coord.column}"
    }

    private fun dfsLocationA(instructionMap: Map<String, String>, knownLocations: MutableMap<String, Coord>, current: String): Coord {
        // return location if already known
        if (knownLocations.containsKey(current)) {
            return knownLocations[current]!!
        }

        // check we know how to find it
        if (instructionMap[current] == null) {
            throw IllegalArgumentException("Location '$current' does not exist")
        }

        // calculate the location to add it to the map and return it
        val instruction = instructionMap[current]!!
        println("calculating $current: $instruction")

        if (instruction.contains("between")) {
            val (locA, locB) = instruction.removePrefix("is between").split("and").map { it.trim() }
            val coordA = dfsLocationA(instructionMap, knownLocations, locA)
            val coordB = dfsLocationA(instructionMap, knownLocations, locB)
            val currentLocation = (coordA + coordB).divide(2)
            knownLocations[current] = currentLocation
            return currentLocation
        }

        if (instruction.contains("from")) {
            val (offset, otherId) = instruction.removePrefix("is ").split("from").map { it.trim() }
            val otherLocation = dfsLocationA(instructionMap, knownLocations, otherId)
            val (xOffset, yOffset) = offset.split(",").map(String::toInt)
            val currentLocation = otherLocation.relative(Direction(xOffset, yOffset))
            knownLocations[current] = currentLocation
            return currentLocation
        }

        val (x, y) = instruction.removePrefix("is at ").split(",").map { it.trim() }.map(String::toInt)
        val currentLocation = Coord(x, y)
        knownLocations[current] = currentLocation
        return currentLocation
    }

    override fun doB(file: String): String {
        val ids = mutableSetOf<String>()
        val instructions = mutableListOf<List<String>>()

        readSingleLineFile(file).forEach { str ->
            val split = str.split(" ")
            val id = split[0]
            if (split.contains("at")) {
                ids.add(id)
                instructions.add(listOf(id, "at", split[3]))
            } else if (split.contains("from")) {
                ids.add(id)
                val otherId = split[4]
                ids.add(otherId)
                instructions.add(listOf(id, "from", split[2], otherId))
            } else if (split.contains("between")) {
                ids.add(id)
                val otherA = split[3]
                val otherB = split[5]
                ids.add(otherA)
                ids.add(otherB)
                instructions.add(listOf(id, "between", otherA, otherB))
            } else {
                throw IllegalArgumentException("Invalid input $str")
            }
        }

        instructions.forEach { println(it) }

        val sortedIds = ids.sorted()
        val idIndexMap = sortedIds.mapIndexed { index, id -> id to index }.toMap()

        // two matrices, one for X coord, one for Y coord
        val matrixX = Array(instructions.size) { DoubleArray(ids.size) { 0.0 } }
        val matrixY = Array(instructions.size) { DoubleArray(ids.size) { 0.0 } }

        val rightX = DoubleArray(ids.size) { 0.0 }
        val rightY = DoubleArray(ids.size) { 0.0 }

        instructions.forEachIndexed { instrIndex, instruction ->
            val id = instruction[0]
            val idIndex = idIndexMap[id]!!
            if (instruction.contains("at")) {
                val (x, y) = instruction[2].split(",").map(String::toDouble)
                matrixX[instrIndex][idIndex] = 1.0
                rightX[instrIndex] = x
                matrixY[instrIndex][idIndex] = 1.0
                rightY[instrIndex] = y
            } else if (instruction.contains("from")) {
                val otherId = instruction[3]
                val (x, y) = instruction[2].split(",").map(String::toDouble)
                val otherIndex = idIndexMap[otherId]!!
                matrixX[instrIndex][idIndex] = 1.0
                matrixX[instrIndex][otherIndex] = -1.0
                rightX[instrIndex] = x
                matrixY[instrIndex][idIndex] = 1.0
                matrixY[instrIndex][otherIndex] = -1.0
                rightY[instrIndex] = y
            } else if (instruction.contains("between")) {
                val otherA = instruction[2]
                val otherB = instruction[3]
                val otherAIndex = idIndexMap[otherA]!!
                val otherBIndex = idIndexMap[otherB]!!
                matrixX[instrIndex][idIndex] = 2.0
                matrixX[instrIndex][otherAIndex] = -1.0
                matrixX[instrIndex][otherBIndex] = -1.0
                matrixY[instrIndex][idIndex] = 2.0
                matrixY[instrIndex][otherAIndex] = -1.0
                matrixY[instrIndex][otherBIndex] = -1.0
            }
        }

        val resultX = GaussianSolver.solveRref(matrixX, rightX)
        val resultY = GaussianSolver.solveRref(matrixY, rightY)

        val idX = idIndexMap["X"]!!
        val x = (resultX as GaussianSolver.LinearSystemResult.Infinite).particular[idX].toInt()
        val y = (resultY as GaussianSolver.LinearSystemResult.Infinite).particular[idX].toInt()

        return "$x,$y"
    }

}
