package syh.year2026

import syh.library.AbstractAocDay
import syh.library.Coord

class Puzzle3 : AbstractAocDay(2026, 3) {
    override fun doA(file: String): String {
        val lines = readSingleLineFile(file).map { it.split("").filter { s -> s.isNotEmpty() } }
        println(lines)

        val treeRows = lines
            .mapIndexed { row, line ->
                line.mapIndexedNotNull { column, place -> if (place == "#") Coord(row, column) else null }
            }
        println("read trees:")
        println(treeRows.joinToString("\n"))

        var totalSquares = 0

        for (row in treeRows) {
            for (tree in row) {
                println("checking tree $tree is part of squares")
                for (otherTree in row) {

                    // skip trees before current tree because the combination is already checked
                    if (otherTree.column <= tree.column) {
                        continue
                    }

                    // new possible combination
                    val stepsBetween = otherTree.column - tree.column
                    val otherSquareRow = stepsBetween + tree.row
                    println("checking steps: $stepsBetween to row: $otherSquareRow")
                    if (otherSquareRow in treeRows.indices
                        && treeRows[otherSquareRow].contains(Coord(otherSquareRow, tree.column))
                        && treeRows[otherSquareRow].contains(Coord(otherSquareRow, otherTree.column))
                    ) {
                        println("found squares: $tree and $otherTree")
                        totalSquares++
                    }
                }
            }
        }

        return totalSquares.toString()
    }

    override fun doB(file: String): String {
        val lines = readSingleLineFile(file).map { it.split("").filter { s -> s.isNotEmpty() } }
        println(lines.joinToString("\n"))

        val trees = lines
            .flatMapIndexed { row, line ->
                line.mapIndexedNotNull { column, place -> if (place == "#") Coord(row, column) else null }
            }
        println("read trees:")
        println(trees)

        var totalSquares = 0
        val totalSquareSets = mutableSetOf<Set<Coord>>()

        trees.forEachIndexed { index, tree ->
            trees.forEachIndexed { otherIndex, otherTree ->
                // only check new tree combinations
                if (otherIndex > index) {

                    val rowDiff = otherTree.row - tree.row
                    val colDiff = otherTree.column - tree.column

                    val thirdTreeRow = tree.row + colDiff
                    val thirdTreeCol = tree.column - rowDiff
                    val thirdTree = Coord(thirdTreeRow, thirdTreeCol)

                    val fourthTreeRow = otherTree.row + colDiff
                    val fourthTreeCol = otherTree.column - rowDiff
                    val fourthTree = Coord(fourthTreeRow, fourthTreeCol)

                    if (trees.contains(thirdTree) && trees.contains(fourthTree)) {
                        val square = setOf(tree, otherTree, thirdTree, fourthTree)
//                        println("found square: $tree $otherTree $thirdTree $fourthTree")
                        if (totalSquareSets.add(square)) {
//                            println("set $square is new")
                            totalSquares += 1
                        }
                    }

                }
            }
        }

        return totalSquares.toString()
    }
}