package syh.year2026

import syh.library.AbstractAocDay
import syh.library.Coord
import syh.library.Direction
import syh.library.Grid

class Puzzle9 : AbstractAocDay(9) {
    override fun doA(file: String): String {
        val input = readSingleLineFile(file)
            .map { it.split("").filter { c -> c.isNotBlank() } }

        val grid = Grid<String>()
        grid.create(input) { it }
        grid.printValues()

        // fill grid with known  variables
        fillUnknownGridOptions(grid)

        println("filled grid:")
        grid.printValues()

        // count values
        return calculateGridValue(grid).toString()
    }

    override fun doB(file: String): String {
        return ""
    }

    private fun fillUnknownGridOptions(grid: Grid<String>) {
        var changed: Boolean
        do {
            changed = false
            for (rowIndex in grid.grid.indices) {
//                println("checking row $rowIndex")
                for (columnIndex in grid.grid[rowIndex].indices) {
//                    println("checking col $columnIndex")
                    val currentCoord = Coord(rowIndex, columnIndex)
                    val currentValue = grid.at(currentCoord)
                    if (currentValue == ".") {
//                        println("found .")
                        val neighbours = grid.findNeighboursWithValues(currentCoord)
                        val validNeighbours = filterValidNeighbours(currentCoord, neighbours)
//                        println("neighbours in grid: $neighbours")
//                        println("valid neighbours in grid: $validNeighbours")
                        if (validNeighbours.size == 2) {
                            val neighbourDirections = validNeighbours.map { currentCoord.calculateOffset(it.first) }
//                            println("found 2 neighbours with directions: $neighbourDirections")
                            val newValue = when {
                                neighbourDirections.containsAll(listOf(Direction.SOUTH, Direction.WEST)) -> "L"
                                neighbourDirections.containsAll(listOf(Direction.NORTH, Direction.WEST)) -> "F"
                                neighbourDirections.containsAll(listOf(Direction.NORTH, Direction.EAST)) -> "7"
                                neighbourDirections.containsAll(listOf(Direction.SOUTH, Direction.EAST)) -> "J"
                                neighbourDirections.containsAll(listOf(Direction.NORTH, Direction.SOUTH)) -> "|"
                                neighbourDirections.containsAll(listOf(Direction.EAST, Direction.WEST)) -> "-"
                                else -> throw IllegalArgumentException("unexpected neighbour directions $neighbourDirections")
                            }
                            grid.set(currentCoord, newValue)
                            changed = true
//                            println("changed to $newValue")
                        } else {
                            val westCoord = currentCoord.relative(Direction.WEST)
                            val hasWestForced = listOf("F", "L", "-").contains(validNeighbours.firstOrNull { it.first == westCoord }?.second)
                            val eastCoord = currentCoord.relative(Direction.EAST)
                            val hasEastForced = listOf("J", "7", "-").contains(validNeighbours.firstOrNull { it.first == eastCoord }?.second)
                            val southCoord = currentCoord.relative(Direction.SOUTH)
                            val hasSouthForced = listOf("J", "L", "|").contains(validNeighbours.firstOrNull { it.first == southCoord }?.second)
                            val northCoord = currentCoord.relative(Direction.NORTH)
                            val hasNorthForced = listOf("F", "7", "|").contains(validNeighbours.firstOrNull { it.first == northCoord }?.second)
                            var totalForced = 0
                            if (hasWestForced) totalForced++
                            if (hasEastForced) totalForced++
                            if (hasNorthForced) totalForced++
                            if (hasSouthForced) totalForced++

                            if (totalForced == 2) {

                                if (hasWestForced && hasEastForced) {
                                    grid.set(currentCoord, "-")
                                    changed = true
//                                    println("changed to - because neighbours are forced")
                                } else if (hasNorthForced && hasSouthForced) {
                                    grid.set(currentCoord, "|")
                                    changed = true
//                                    println("changed to | because neighbours are forced")

                                } else if (hasNorthForced && hasWestForced) {
                                    grid.set(currentCoord, "J")
                                    changed = true
//                                    println("changed to J because neighbours are forced")

                                } else if (hasNorthForced && hasEastForced) {
                                    grid.set(currentCoord, "L")
                                    changed = true
//                                    println("changed to L because neighbours are forced")

                                } else if (hasSouthForced && hasWestForced) {
                                    grid.set(currentCoord, "7")
                                    changed = true
//                                    println("changed to 7 because neighbours are forced")

                                } else if (hasSouthForced && hasEastForced) {
                                    grid.set(currentCoord, "F")
                                    changed = true
//                                    println("changed to F because neighbours are forced")

                                }
                            }
                        }
                    }
                }
            }
//            grid.printValues()

        } while (changed)
    }

    private fun filterValidNeighbours(current: Coord, neighbours: List<Pair<Coord, String>>): List<Pair<Coord, String>> {
        return neighbours.filterNot { (neighbourCoord, neighbourValue) ->
            if (neighbourValue == "#") {
                return@filterNot true
            }
            val neighbourDirection = neighbourCoord.calculateOffset(current)
            val neighbourBlocks =
                neighbourDirection !in Direction.CARDINAL_DIRECTIONS ||
                        (Direction.NORTH == neighbourDirection && neighbourValue in listOf("L", "-", "J")) ||
                        (Direction.SOUTH == neighbourDirection && neighbourValue in listOf("F", "-", "7")) ||
                        (Direction.EAST == neighbourDirection && neighbourValue in listOf("L", "|", "F")) ||
                        (Direction.WEST == neighbourDirection && neighbourValue in listOf("J", "|", "7"))

            neighbourBlocks
        }
    }

    private fun calculateGridValue(input: Grid<String>): Long {
        val gridValue = input.grid.mapIndexed { rowIndex, row ->
            val rowResult = row.mapIndexed { colIndex, cell ->
                val baseValue = getBaseValue(cell.second)
                val positionFactor = 1 + rowIndex + colIndex * 1000
                val cellResult = baseValue * positionFactor
//                println("cell: $cell at position $rowIndex $colIndex has $positionFactor for total $cellResult")
                cellResult
            }
//            println("rowresult: $rowResult")
            rowResult.sum()
        }
            .sum()
        return gridValue
    }

    private fun getBaseValue(str: String): Long {
        return when (str) {
            "|" -> 2
            "-" -> 3
            "F" -> 5
            "7" -> 7
            "L" -> 11
            "J" -> 13
            else -> 0
        }
    }
}