package syh.year2026

import syh.library.AbstractAocDay
import syh.library.Coord
import syh.library.Direction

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
        val instructions = readSingleLineFile(file)
            .flatMap { parseInstruction(it) }

        val (locationInstructions, otherInstructions) = instructions.partition { it is Instruction.Location }

        val knownLocations = mutableMapOf<String, Coord>()
        locationInstructions.forEach {
            knownLocations[it.id()] = it.calculate(knownLocations)
        }

        val leftoverInstructions = mutableListOf<Instruction>()
        leftoverInstructions.addAll(otherInstructions)

        var runNr = 0
        while (!knownLocations.containsKey("X")) {
            println("calculating $runNr")
            val instructionsToCalculate = leftoverInstructions.filter { it.canCalculate(knownLocations) }
            if (instructionsToCalculate.isEmpty()) {
                println(knownLocations)
                throw IllegalStateException("No leftover instructions found")
            }
            instructionsToCalculate
                .forEach {
                    val id = it.id()
                    println("calculating $id with type ${it.javaClass}")
                    val newLocation = it.calculate(knownLocations)
                    knownLocations[id] = newLocation
                    leftoverInstructions.remove(it)
                }
            runNr++
        }

        val coord = knownLocations["X"]!!
        return "${coord.row},${coord.column}"
    }

    private fun dfsLocationB(instructions: List<String>, knownLocations: MutableMap<String, Coord>, current: String): Coord {
        // return location if already known
        if (knownLocations.containsKey(current)) {
            return knownLocations[current]!!
        }

        // calculate the location to add it to the map and return it
        val instructions = instructions.filter { it.contains(Regex("\\b$current\\b")) }
        println("calculating $current:")
        instructions.forEach { println(it) }
        val sortedInstructions = instructions.sortedBy { if (it.contains("at")) 1 else if (it.contains("from")) 2 else 3 }
        val instruction = sortedInstructions[0]

        if (instruction.contains("between")) {
            val split = instruction.split(" ")
            val locA = split[3]
            val locB = split[5]

            println("$current depends on '$locA' and '$locB'")
            val coordA = dfsLocationB(instructions, knownLocations, locA)
            val coordB = dfsLocationB(instructions, knownLocations, locB)
            val currentLocation = (coordA + coordB).divide(2)
            knownLocations[current] = currentLocation
            return currentLocation
        }

        if (instruction.contains("from")) {
            val split = instruction.split(" ")
            val offset = split[2]
            val otherId = split[4]

            println("$current depends is offset $offset from $otherId")
            val otherLocation = dfsLocationB(instructions, knownLocations, otherId)
            val (xOffset, yOffset) = offset.split(",").map(String::toInt)
            val currentLocation = otherLocation.relative(Direction(xOffset, yOffset))
            knownLocations[current] = currentLocation
            return currentLocation
        }

        val (x, y) = instruction.split(" ")[4].split(",").map { it.trim() }.map(String::toInt)
        val currentLocation = Coord(x, y)
        println("$current is at $currentLocation")
        knownLocations[current] = currentLocation
        return currentLocation
    }


    private fun parseInstruction(str: String): List<Instruction> {
        if (str.contains("at")) {
            val (id, rest) = str.split(" ", limit = 2).map { it.trim() }
            val (x, y) = rest.removePrefix("is at ").split(",").map { it.trim() }.map(String::toInt)
            return listOf(Instruction.Location(id, Coord(x, y)))
        }

        if (str.contains("from")) {
            val (id, rest) = str.split(" ", limit = 2).map { it.trim() }
            val (offset, otherId) = rest.removePrefix("is ").split(" from ").map { it.trim() }
            val (x, y) = offset.split(",").map(String::toInt)
            id to Direction(x, y)
            otherId to Direction(-x, -y)
            return listOf(
                Instruction.Offset(id, otherId, Direction(x, y)),
                Instruction.Offset(otherId, id, Direction(-x, -y)),
            )
        }

        if (str.contains("between")) {
            val split = str.split(" ")
            val idA = split[0]
            val idB = split[3]
            val idC = split[5]
            return listOf(
                Instruction.Between(idA, idB, idC),
                Instruction.Line(idB, idA, idC),
                Instruction.Line(idC, idA, idB),
            )
        }

        throw IllegalArgumentException("cannot parse $str to instruction")
    }

    interface Instruction {
        fun id(): String
        fun canCalculate(knownLocations: Map<String, Coord>): Boolean
        fun calculate(knownLocations: Map<String, Coord>): Coord

        data class Location(private val id: String, private val coord: Coord) : Instruction {
            override fun id(): String {
                return id
            }

            override fun canCalculate(knownLocations: Map<String, Coord>): Boolean {
                return true
            }

            override fun calculate(knownLocations: Map<String, Coord>): Coord {
                return coord
            }
        }

        data class Offset(private val id: String, private val other: String, private val offset: Direction) : Instruction {
            override fun id(): String {
                return id
            }

            override fun canCalculate(knownLocations: Map<String, Coord>): Boolean {
                return knownLocations.containsKey(other)
            }

            override fun calculate(knownLocations: Map<String, Coord>): Coord {
                val otherLocation = knownLocations[other]!!
                return otherLocation.relative(offset)
            }
        }

        data class Between(private val id: String, private val otherA: String, private val otherB: String) : Instruction {
            override fun id(): String {
                return id
            }

            override fun canCalculate(knownLocations: Map<String, Coord>): Boolean {
                return knownLocations.containsKey(otherA) && knownLocations.containsKey(otherB)
            }

            override fun calculate(knownLocations: Map<String, Coord>): Coord {
                val otherLocationA = knownLocations[otherA]!!
                val otherLocationB = knownLocations[otherB]!!
                return (otherLocationA + otherLocationB).divide(2)
            }
        }

        data class Line(private val id: String, private val middle: String, private val otherOutside: String) : Instruction {
            override fun id(): String {
                return id
            }

            override fun canCalculate(knownLocations: Map<String, Coord>): Boolean {
                return knownLocations.containsKey(middle) && knownLocations.containsKey(otherOutside)
            }

            override fun calculate(knownLocations: Map<String, Coord>): Coord {
                val middleLocation = knownLocations[middle]!!
                val otherOutsideLocation = knownLocations[otherOutside]!!
                val direction = middleLocation.calculateOffset(otherOutsideLocation)
                return middleLocation.relative(direction.multiply(-1))
            }
        }
    }

}