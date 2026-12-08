package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle8Test {

    private val subject = Puzzle8()

    @Test
    fun a() {
        assertEquals("dceacbed", subject.doA("test"))
        assertEquals("ktwbdknvwtcdktwb", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("edebcaac", subject.doB("test"))
        assertEquals("dctnvwwtkdctnvdb", subject.doB("actual"))
    }
}
