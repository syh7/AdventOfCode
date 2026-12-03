package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle1Test {

    private val subject = Puzzle1()

    @Test
    fun a() {
        assertEquals("186276", subject.doA("test"))
        assertEquals("687028804", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("193050", subject.doB("test"))
        assertEquals("312967830", subject.doB("actual"))
    }
}
