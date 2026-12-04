package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle4Test {

    private val subject = Puzzle4()

    @Test
    fun a() {
        assertEquals("16", subject.doA("testA"))
        assertEquals("8126", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("16", subject.doB("testB"))
        assertEquals("1746", subject.doB("actual"))
    }
}
