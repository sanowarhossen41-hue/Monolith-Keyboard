package com.monolith.keyboard.suggest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GenZSuggesterTest {
    @Test fun `main English shows vibe suggestions without prefix autocomplete`() {
        val baseFull = WordSuggestions("really", listOf("real"), null, true)
        val resFull = GenZSuggester.suggestForEnglish("really", baseFull)
        assertTrue("fr" in resFull.candidates)
        assertNull(resFull.autoCorrect)

        val basePrefix = WordSuggestions("delu", listOf("delude"), null, false)
        val resPrefix = GenZSuggester.suggestForEnglish("delu", basePrefix)
        assertFalse("delulu" in resPrefix.candidates)
    }

    @Test fun `dedicated Gen Z layout autocompletes slang prefixes on space without emojis`() {
        val base = WordSuggestions("delu", listOf("delude"), null, false)
        val res = GenZSuggester.autocompleteForGenZ("delu", base)
        assertEquals("delulu", res.candidates.first())
        assertEquals("delulu", res.autoCorrect)
        assertTrue(res.emoji.isEmpty())
    }

    @Test fun `blends Gen Z next-word phrases contextually`() {
        val next = GenZSuggester.blendNextWords("no", listOf("one", "more"))
        assertEquals("cap", next.first())
        assertTrue("one" in next)
    }
}
