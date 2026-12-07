package io.github.fiftieshousewife.javaconventions.pmd

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class RegexRulesTest {

    // Each line ending "// simpler" has one regular expression the rule reports once; the rest are as simple as can be.
    private val patterns = """
        package com.example;

        import java.util.regex.Pattern;

        public class Patterns {
            private static final String PART = "(?:\\[[^\\]]+]|\\w+)";
            private static final Pattern LINK = Pattern.compile("\\[([^\\]]+)]\\(([^)]+)\\)");
            private static final Pattern CLOSED = Pattern.compile("\\{lower \\$(\\d+)\\}"); // simpler
            private static final Pattern WORD = Pattern.compile("(?<![\\w])x"); // simpler
            private static final Pattern GROUPED = Pattern.compile("\\{today(?:([+-]\\d+))?}"); // simpler
            private static final Pattern QUOTED = Pattern.compile("^(\"|').*\\1$"); // simpler
            private static final Pattern COLUMN = Pattern.compile("(?m)^    (\\S+)"); // simpler
            private static final Pattern INDENTED = Pattern.compile("(?x) ^ \\  \\# (\\S+)");
            private static final Pattern NAMED = Pattern.compile("x" + PART + "y");
            private static final Pattern WHOLE = Pattern.compile(PART); // simpler
            private static final Pattern DOT = Pattern.compile("[\\.]"); // simpler
            private static final Pattern RANGE = Pattern.compile("[a-z\\-_]+(?i:x)(?=y)(?<name>z)\\k<name>");
            private static final Pattern QUOTE = Pattern.compile("\\Q]\\E\\p{Lu}[\\p{L}]"); // simpler
            private static final Pattern REPEATED = Pattern.compile("(?:ab)+(?:a+)?a{2,3}?[^]x]");

            public boolean checks(final String text) {
                return text.matches("a\\-b") // simpler
                    && text.split("\\s*,\\s*").length > 1
                    && text.replaceAll("(?:x)", "y").isEmpty() // simpler
                    && Pattern.compile("\\#  x", Pattern.COMMENTS).matcher(text).find()
                    && Pattern.compile("a  b", 0).matcher(text).find() // simpler
                    && Pattern.matches("x|y", text) // simpler
                    && text.matches(text + "\\]");
            }
        }
    """

    @Test
    fun `a regular expression that can be simpler is reported, and one as simple as it can be is not`() {
        assertThat(PmdRuns.failing("RegularExpressionCanBeSimpler", patterns)).isEqualTo(marked(patterns, "// simpler"))
    }

    @ParameterizedTest
    @CsvSource(
        delimiterString = " => ",
        textBlock = """
        \{a\} => \} needs no backslash
        [\.] => \. needs no backslash in a class
        [\w] => [\w] can be \w
        (?:ab) => (?:ab) needs no group
        (?:ab|c) => (?:ab|c) needs no group
        x(?:a)? => (?:a) needs no group
        (\?|:) => \?|: can be the class [?:]
        a|- => a|- can be the class [a\-]
        a   b => 3 spaces in a row can be " {3}"
        a\ => """,
    )
    fun `each finding says what is simpler`(regex: String, finding: String?) {
        assertThat(RegexChecks.of(regex, false)).isEqualTo(listOfNotNull(finding))
    }

    @ParameterizedTest
    @CsvSource(
        delimiterString = " => ",
        textBlock = """
        x(?:a|bc)y
        (?:a+)?
        [\]\[\-\^\\]
        \d{3}\p{Lu}\x{41}
        a\ b\#c
        (a|bc)
        \d|a
        ()|a
        [ab][^b]""",
    )
    fun `what is as simple as it can be has no finding, read with comments`(regex: String) {
        assertThat(RegexChecks.of(regex, true)).isEmpty()
    }

    private val comparisons = """
        package com.example;

        import java.math.BigDecimal;
        import java.util.List;
        import java.util.Map;

        public class Comparisons {
            public boolean checks(
                final String text, final BigDecimal value, final List<String> names, final Map<String, String> map) {
                return value.signum() >= -1 // always
                    && Integer.signum(names.size()) > 1 // always
                    && -2 < Long.signum(3L) // always
                    && text.indexOf('x') < -1 // always
                    && names.lastIndexOf(text) != -2 // always
                    && map.size() == -1 // always
                    && text.length() <= -1 // always
                    && new StringBuilder(text).indexOf("y") >= 0
                    && value.signum() > 0
                    && value.signum() == 1
                    && text.indexOf('x') >= -1L // always
                    && text.hashCode() >= -1
                    && text.length() > 0.5
                    && text.length() < Integer.MAX_VALUE
                    && 0 <= map.size(); // always
            }
        }
    """

    @Test
    fun `a comparison the call's range decides is reported, and one it doesn't is not`() {
        assertThat(PmdRuns.failing("ComparisonAlwaysTheSame", comparisons)).isEqualTo(marked(comparisons, "// always"))
    }

    private fun marked(source: String, mark: String): List<Int> = source.trimIndent().lines().withIndex()
        .filter { (_, line) -> line.endsWith(mark) }.map { (index, _) -> index + 1 }
}
