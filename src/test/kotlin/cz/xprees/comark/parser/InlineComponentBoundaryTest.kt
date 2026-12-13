package cz.xprees.comark.parser

import cz.xprees.comark.settings.ComarkSettings.Dialect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InlineComponentBoundaryTest {
    private fun allowed(dialect: Dialect, chars: String) = chars.filter { InlineComponentBoundary.isBoundary(it, dialect) }

    @Test
    fun nuxtContentFollowsRemarkMdc() {
        // remark-mdc tokenizeInline: markdownLineEndingOrSpace, or one of [ * _ (
        assertEquals(" \t\n\r[*_(", allowed(Dialect.NUXT_CONTENT, " \t\n\r[*_("))
        assertEquals("", allowed(Dialect.NUXT_CONTENT, "]})>\"'\u000B\u000Cax1:.,- “　（"))
    }

    @Test
    fun comarkFollowsComarkTen() {
        // comark 0.10 component-boundary: ASCII set, then \s, \p{Ps} and \p{Quotation_Mark} above ASCII
        assertEquals(" \t\n\u000B\u000C\r([\"'*_]})>", allowed(Dialect.COMARK, " \t\n\u000B\u000C\r([\"'*_]})>"))
        assertEquals("", allowed(Dialect.COMARK, "ax1:.,-{<!?/\\"))
        assertEquals(
            "  　﻿“«「（⁅",
            allowed(Dialect.COMARK, "  　﻿“«「（⁅"),
        )
        // closing punctuation, letters and lone surrogates (a UTF-16 unit in JavaScript) are not boundaries
        assertFalse(InlineComponentBoundary.isBoundary('）', Dialect.COMARK))
        assertFalse(InlineComponentBoundary.isBoundary('é', Dialect.COMARK))
        assertFalse(InlineComponentBoundary.isBoundary('\uD83D', Dialect.COMARK))
        assertFalse(InlineComponentBoundary.isBoundary('\uDE00', Dialect.COMARK))
        assertTrue(InlineComponentBoundary.isBoundary('‘', Dialect.COMARK))
    }
}
