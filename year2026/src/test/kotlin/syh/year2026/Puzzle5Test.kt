package syh.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Puzzle5Test {

    private val subject = Puzzle5()

    @Test
    fun a() {
        assertEquals("4268", subject.doA("test"))
        assertEquals("23672", subject.doA("actual"))
    }

    @Test
    fun b() {
        assertEquals("35332647", subject.doB("test"))
        assertEquals("40676585", subject.doB("actual"))
    }
}
