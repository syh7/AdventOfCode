package syh.library

abstract class AbstractAocDay(val day: Int) {

    fun readSingleLineFile(file: String): List<String> {
        return {}.javaClass.classLoader.getResource("day$day/$file.txt")!!.readText().split("\r\n")
    }

    fun readDoubleLineFile(file: String): List<String> {
        return {}.javaClass.classLoader.getResource("day$day/$file.txt")!!.readText().split("\r\n\r\n")
    }

    fun getFileNameToWrite(file: String, suffix: String? = null): String {
        return "src\\test\\resources\\day${day}\\${file}${if (suffix == null) "" else "_$suffix"}"
    }

    abstract fun doA(file: String): String
    abstract fun doB(file: String): String

}
