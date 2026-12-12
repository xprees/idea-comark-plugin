package cz.xprees.comark.parser

import com.intellij.openapi.application.ApplicationManager
import cz.xprees.comark.settings.ComarkSettings

/**
 * Which character may come right before an inline component's colon. Nuxt Content and Comark disagree, so the rule follows
 * the configured [ComarkSettings.Dialect].
 */
object InlineComponentBoundary {
    /** remark-mdc's characters before an inline component's colon besides whitespace (`tokenizeInline`). */
    private const val REMARK_MDC_PREVIOUS = "[*_("

    /** comark 0.10's ASCII boundary characters before an inline component's colon (`component-boundary`). */
    private const val COMARK_ASCII_PREVIOUS = " \t\n\u000B\u000C\r([\"'*_]})>"

    /**
     * True when a character [previous] may precede an inline component's colon in [dialect]:
     * - remark-mdc (Nuxt Content and Studio): a markdown space or line ending, or one of `[ * _ (`;
     * - comark 0.10: ASCII whitespace, one of `( [ " ' * _ ] } ) >`, or a non-ASCII whitespace, opening punctuation (`Ps`)
     *   or quotation mark. Like JavaScript, a character is a UTF-16 unit, so a surrogate never matches.
     */
    fun isBoundary(previous: Char, dialect: ComarkSettings.Dialect = currentDialect()): Boolean = when (dialect) {
        ComarkSettings.Dialect.NUXT_CONTENT -> previous == ' ' || previous == '\t' || previous == '\n' || previous == '\r' || previous in REMARK_MDC_PREVIOUS
        ComarkSettings.Dialect.COMARK ->
            if (previous.code < 128) previous in COMARK_ASCII_PREVIOUS
            else isJsWhitespace(previous) || Character.getType(previous) == Character.START_PUNCTUATION.toInt() || previous in QUOTATION_MARKS
    }

    /** The configured dialect; Nuxt Content outside a running IDE. */
    fun currentDialect(): ComarkSettings.Dialect =
        ApplicationManager.getApplication()?.let { ComarkSettings.getInstance().dialect } ?: ComarkSettings.Dialect.NUXT_CONTENT

    /** Non-ASCII characters of JavaScript's `\s`. */
    private fun isJsWhitespace(c: Char): Boolean =
        c == '\u00A0' || c == '\u1680' || c in '\u2000'..'\u200A' || c == '\u2028' || c == '\u2029' || c == '\u202F' || c == '\u205F' ||
            c == '\u3000' || c == '\uFEFF'

    /** Non-ASCII characters with the Unicode `Quotation_Mark` property. */
    private const val QUOTATION_MARKS =
        "\u00AB\u00BB\u2018\u2019\u201A\u201B\u201C\u201D\u201E\u201F\u2039\u203A\u2E42\u300C\u300D\u300E\u300F" +
            "\u301D\u301E\u301F\uFE41\uFE42\uFE43\uFE44\uFF02\uFF07\uFF62\uFF63"
}
