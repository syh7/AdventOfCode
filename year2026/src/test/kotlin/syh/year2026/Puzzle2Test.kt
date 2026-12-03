package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle2Test {

    private val subject = Puzzle2()

    @Test
    fun a() {
        assertEquals("16", subject.doA("testA"))
        assertEquals("11", subject.doA("testB"))
        assertEquals("30", subject.doA("testC"))
        assertEquals("35", subject.doA("testD"))
        assertEquals("3743", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("32", subject.doB("testE"))
        assertEquals("33", subject.doB("testF"))
        assertEquals("55", subject.doB("testG"))
        assertEquals("103", subject.doB("testH"))
        assertEquals("6241", subject.doB("actual"))
    }
}
