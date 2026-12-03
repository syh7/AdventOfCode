package syh.year2026

import syh.library.AbstractAocDay

class Puzzle2 : AbstractAocDay(2026, 2) {

    private val waypoints = "roygbvroygbvroygbvroygbvroygbvroygbvroygbvroygbv"

    override fun doA(file: String): String {

        val instructions = readSingleLineFile(file)[0].split("").filter { c -> c.isNotEmpty() }

        var startingIndex = 0
        var totalDistance = 0

        for (inst in instructions) {
            val (newStartingIndex, steps) = calculateStepDistanceAndNewStartingIndex(inst, startingIndex)
            startingIndex = newStartingIndex
            totalDistance += steps
        }

        return totalDistance.toString()
    }

    override fun doB(file: String): String {

        val instructions = readSingleLineFile(file)[0].split("").filter { c -> c.isNotEmpty() }

        val occurrencesMap = mutableMapOf<String, Int>()
        for (i in instructions) {
            occurrencesMap.putIfAbsent(i, 0)
            occurrencesMap[i] = occurrencesMap[i]!! + 1
        }

        println(occurrencesMap)

        var startingIndex = 0
        var totalDistance = 0

        // the waypoints of the same letter are always spaced 6 apart
        // so from the start choose the one that is furthest away
        // then follow that same letter until there are none left
        // then choose the next one that is furthest away, and now follow those 6-spaced distances
        // and so on until there are no letters left
        // preferred order because you start on r is rvgbyo

        val order = "rvbgyo"

        for (preference in order) {
            val prefStr = preference.toString()
            if (prefStr in occurrencesMap.keys) { // test files do not have all letters so check they exist
                val count = occurrencesMap[prefStr]!!
                val (newIndex, initialSteps) = calculateStepDistanceAndNewStartingIndex(prefStr, startingIndex)
                totalDistance += initialSteps + (count - 1) * 6
                println("inst $prefStr took $initialSteps steps left ${count - 1} *6 for total distance $totalDistance")
                startingIndex = newIndex
            }
        }


        return totalDistance.toString()
    }

    private fun calculateStepDistanceAndNewStartingIndex(inst: String, startingIndex: Int, minimalSteps: Int = 1): Pair<Int, Int> {
        var extra = 0
        var foundIndex = waypoints.indexOf(inst, startingIndex + minimalSteps)
        if (foundIndex == -1) {
            extra = waypoints.length
            foundIndex = waypoints.indexOf(inst)
        }
        val steps = foundIndex + extra - startingIndex

//            println("instruction $inst has steps $steps (fInd $foundIndex ex $extra stInd $startingIndex) and totalDistance $totalDistance")
        return foundIndex to steps
    }
}