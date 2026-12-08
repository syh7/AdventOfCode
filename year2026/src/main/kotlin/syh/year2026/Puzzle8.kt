package syh.year2026

import kotlin.math.sqrt
import syh.library.AbstractAocDay

class Puzzle8 : AbstractAocDay(8) {
    override fun doA(file: String): String {
        val input = readSingleLineFile(file)

        val seed = input[0].split(" ")[1]
        val passwordStart = input[1].split(" ")[2].toInt()
        val passwordLength = input[2].split(" ")[2].toInt()
        println("seed = $seed")
        println("passwordStart = $passwordStart")
        println("passwordLength = $passwordLength")

        var extendedSeed = seed
        var run = 1
        while (extendedSeed.length < passwordStart + passwordLength) {
            val added = extendedSeed.substring(run - 1, run - 1 + run)
            extendedSeed += added.reversed()
            println("run $run added ${added.reversed()} for total $extendedSeed")
            run++
        }

        return extendedSeed.substring(passwordStart - 1, passwordStart - 1 + passwordLength)
    }

    override fun doB(file: String): String {
        val input = readSingleLineFile(file)

        val seed = input[0].split(": ")[1]
        val passwordStart = input[1].split(": ")[1].toInt() + 100000000000000
        val passwordLength = input[2].split(": ")[1].toInt()
        println("seed = $seed")
        println("passwordStart = $passwordStart")
        println("passwordLength = $passwordLength")

        // doing the regular way is too intensive
        // find out some math

        // nr 1-5 are just initial seed
        //        6       is     1
        //       7,8      is    3,2
        //     9,10,11    is   5,4,3
        //   12,13,14,15  is  7,6,5,4
        // 16,17,18,19,20 is 9,8,7,6,5

        // so this is a triangular formula
        // we can find the triangular root with a known formula
        // n = ( sqrt(8*T +1) -1 ) / 2
        // but then we might still be in the triangle, not the seed
        // so continue with the formula until we are in the seed

        var password = ""
        for (pwIndex in passwordStart - 1..<passwordStart - 1 + passwordLength) {
            var seedIndex = pwIndex.toDouble()

            while (seedIndex >= seed.length) {
                val x = seedIndex - seed.length
                val n = ((sqrt(8 * x + 1).toLong()) + 1) / 2
                val offset = x - n * (n - 1) / 2
                seedIndex = 2 * n - 2 - offset
            }

            val seedLetter = seed[seedIndex.toInt()]
            println("calculated $pwIndex to be seed $seedIndex: $seedLetter")
            password += seedLetter
        }


        return password
    }
}