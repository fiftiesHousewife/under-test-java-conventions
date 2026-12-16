package io.github.fiftieshousewife.javaconventions.pmd

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SizeRulesTest {

    // The count is PMD's NCSS: the declaration counts one, and so does each statement in it.
    @ParameterizedTest
    @CsvSource("14, 0", "15, 1")
    fun `a method of more than 15 statements, its declaration counted, fails`(statements: Int, reports: Int) {
        val body = (1..statements).joinToString("\n") { "        total += $it;" }
        val source = "public class Sample {\n    public int sum() {\n$body\n    }\n}\n"
        assertThat(PmdRuns.failing("NcssCount", source.replace("total += 1;", "int total = 1;"))).hasSize(reports)
    }

    @ParameterizedTest
    @CsvSource("79, 0", "80, 1")
    fun `a class of more than 80 statements, its declaration counted, fails`(fields: Int, reports: Int) {
        val source = "public class Sample {\n" + (1..fields).joinToString("\n") { "    int field$it;" } + "\n}\n"
        assertThat(PmdRuns.failing("NcssCount", source)).hasSize(reports)
    }
}
