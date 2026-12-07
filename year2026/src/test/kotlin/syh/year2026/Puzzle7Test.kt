package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle7Test {

    private val subject = Puzzle7()

    @Test
    fun a() {
        assertEquals("10185,13797", subject.doA("test"))
        assertEquals("18360,14915", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("16807,12500", subject.doB("actual"))
    }
}
