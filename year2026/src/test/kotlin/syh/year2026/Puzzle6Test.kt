package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle6Test {

    private val subject = Puzzle6()

    @Test
    fun a() {
        assertEquals("6", subject.doA("test"))
        assertEquals("596", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("12,22", subject.doB("test"))
        assertEquals("46,58", subject.doB("actual"))
    }
}
