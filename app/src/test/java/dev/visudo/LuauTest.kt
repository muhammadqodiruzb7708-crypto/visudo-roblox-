package dev.visudo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LuauTest {
    @Test fun classifiesTokens() {
        val kinds = Luau.tokens("local x = \"end\" -- if\ny = 2").map { it.kind }
        assertEquals(listOf(Kind.KEYWORD, Kind.STRING, Kind.COMMENT, Kind.NUMBER), kinds)
    }

    @Test fun longStringDoesNotOverflow() {
        assertEquals(1, Luau.tokens("\"" + "a".repeat(100_000) + "\"").size)
    }

    @Test fun undoAndRedo() {
        val h = History()
        h.record("a")
        assertEquals("a", h.undo("ab"))
        assertEquals("ab", h.redo("a"))
        assertNull(h.redo("ab"))
    }
}
