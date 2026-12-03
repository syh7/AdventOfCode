package syh.year2026

import syh.library.AbstractAocDay

class Puzzle1 : AbstractAocDay(2026, 1) {

    override fun doA(file: String): String {

        val ints = readSingleLineFile(file).map { it.toLong() }

        val occurrencesMap = mutableMapOf<Long, Int>()
        for (i in ints) {
            occurrencesMap.putIfAbsent(i, 0)
            occurrencesMap[i] = occurrencesMap[i]!! + 1
        }

        val sortedOccurrences = occurrencesMap.toList().sortedBy { (_, v) -> v }.reversed()

        println(sortedOccurrences)

        val result = sortedOccurrences[0].first * sortedOccurrences[1].first * sortedOccurrences[2].first

        return result.toString()
    }

    override fun doB(file: String): String {

        val ints = readSingleLineFile(file).map { it.toLong() }

        val occurrencesMap = mutableMapOf<Long, Int>()
        for (i in ints) {
            occurrencesMap.putIfAbsent(i, 0)
            occurrencesMap[i] = occurrencesMap[i]!! + 1
        }

        val sortedOccurrences = occurrencesMap.toList().sortedBy { (_, v) -> v }

        println(sortedOccurrences)

        val result = sortedOccurrences[0].first * sortedOccurrences[1].first * sortedOccurrences[2].first

        return result.toString()
    }

}