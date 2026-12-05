package syh.year2026

import syh.library.AbstractAocDay

class Puzzle5 : AbstractAocDay(5) {
    override fun doA(file: String): String {
        val instructions = readSingleLineFile(file)[0]
            .split(" ")
            .map {
                println(it)
                val instr = parseInstruction(it)
                println(instr)
                instr
            }

        val allResults = recurseInstructionsPartA(0, instructions, 0, 3)

        return allResults.distinct().sum().toString()
    }

    override fun doB(file: String): String {
        val instructions = readSingleLineFile(file)[0]
            .split(" ")
            .map {
                println(it)
                val instr = parseInstruction(it)
                println(instr)
                instr
            }

        val results = mutableSetOf<Long>()
        recurseInstructionsPartB(0, instructions, results)

        return results.sum().toString()
    }

    private fun recurseInstructionsPartA(initialValue: Long, instructions: List<(Long) -> Long>, currentDepth: Int, neededDepth: Int): List<Long> {
        if (currentDepth == neededDepth) {
            return listOf(initialValue)
        }

        return instructions.flatMap { instr ->
            print("instr: $instr with value $initialValue ")
            val newValue = instr(initialValue)
            println(" becomes $newValue")
            recurseInstructionsPartA(newValue, instructions, currentDepth + 1, neededDepth)
        }
    }

    private fun recurseInstructionsPartB(initialValue: Long, instructions: List<(Long) -> Long>, results: MutableSet<Long>) {
        instructions.forEach { instr ->
            print("instr: $instr with value $initialValue ")
            val newValue = instr(initialValue)
            println(" becomes $newValue")
            if (newValue > 9999) {
                println("calculation result over 9999 thus over four digits thus ignore the instruction")
            } else {
                if (results.add(newValue)) {
                    println("found new value, go deeper")
                    println(results)
                    recurseInstructionsPartB(newValue, instructions, results)
                } else {
                    println("value already known")
                }
            }
        }
    }

    private fun parseInstruction(str: String): (Long) -> Long {
        val withoutBrackets = str.removePrefix("[").removeSuffix("]")

        if (withoutBrackets == "oct") {
            return { l: Long ->
                var decimal = l
                var octalNumber = 0L
                var i = 1

                while (decimal != 0L) {
                    octalNumber += decimal % 8 * i
                    decimal /= 8
                    i *= 10
                }
                octalNumber
            }
        }

        if (withoutBrackets == "bksp") {
            return { l: Long ->
                val str = l.toString()
                if (str.length == 1) {
                    0
                } else {
                    str.dropLast(1).toLong()
                }
            }
        }

        if (withoutBrackets.startsWith("/")) {
            return { l: Long ->
                val divisor = withoutBrackets.drop(1).toBigDecimal()
                l.toBigDecimal().divide(divisor).toLong()
            }
        }

        if (withoutBrackets.startsWith("*")) {
            return { l: Long ->
                val multiplicand = withoutBrackets.drop(1).toBigDecimal()
                l.toBigDecimal().multiply(multiplicand).toLong()
            }
        }

        if (withoutBrackets.contains("->")) {
            return { l: Long ->
                val (a, b) = withoutBrackets.split("->")
                l.toString().replace(a, b).toLong()
            }
        }

        val longToAdd = try {
            withoutBrackets.toLong()
        } catch (e: NumberFormatException) {
            throw IllegalArgumentException(withoutBrackets, e)
        }

        return { l: Long ->
            (l.toString() + longToAdd).toLong()
        }
    }
}