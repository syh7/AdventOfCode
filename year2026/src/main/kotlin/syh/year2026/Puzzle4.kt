package syh.year2026

import syh.library.AbstractAocDay

class Puzzle4 : AbstractAocDay(4) {
    override fun doA(file: String): String {
        val barcodes = readSingleLineFile(file)
        return barcodes.sumOf { solveBarcode(it) }.toString()
    }

    override fun doB(file: String): String {
        val barcode = readSingleLineFile(file).joinToString("")
        return solveBarcode(barcode).toString()
    }

    private fun solveBarcode(barcode: String): Int {
        println("solving barcode: $barcode")

        for (i in 1..<barcode.length) {
            if (hasValidInstructionOfLength(barcode, i)) {
                println("found key of length $i")
                return i
            }
        }

        println("could not find key so use full length ${barcode.length}")
        return barcode.length
    }

    private fun hasValidInstructionOfLength(barcode: String, length: Int): Boolean {
        val key: Array<Char?> = Array(length) { null }

        for (barcodeIndex in barcode.indices) {
            if (barcode[barcodeIndex] == '?') {
                // can be any colour so this is valid
                continue
            }

            val keyIndex = barcodeIndex % key.size
            if (key[keyIndex] == null) {
                key[keyIndex] = barcode[barcodeIndex]
            }

            if (key[keyIndex] != barcode[barcodeIndex]) {
                return false
            }
        }

        println("found key: ${key.contentToString()}")
        return true
    }

}