package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle9Test {

    private val subject = Puzzle9()

    @Test
    fun a() {
        assertEquals("50104", subject.doA("testA"))
        assertEquals("290521", subject.doA("testB"))
        assertEquals("1853455", subject.doA("testC"))
        assertEquals("7917554176", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("662985", subject.doB("testB"))
        assertEquals("2663193", subject.doB("testC"))
        assertEquals("", subject.doB("actual"))
    }
}
