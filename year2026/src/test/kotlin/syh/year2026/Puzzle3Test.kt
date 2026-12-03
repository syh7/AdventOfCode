package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle3Test {

    private val subject = Puzzle3()

    @Test
    fun a() {
        assertEquals("1", subject.doA("testA"))
        assertEquals("1", subject.doA("testB"))
        assertEquals("2", subject.doA("testC"))
        assertEquals("5", subject.doA("testD"))
        assertEquals("267", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("1", subject.doB("testE"))
        assertEquals("1", subject.doB("testF"))
        assertEquals("6", subject.doB("testG"))
        assertEquals("5", subject.doB("testH"))
        assertEquals("893", subject.doB("actual"))
    }
}
