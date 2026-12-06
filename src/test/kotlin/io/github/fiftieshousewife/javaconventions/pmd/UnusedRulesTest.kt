package io.github.fiftieshousewife.javaconventions.pmd

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class UnusedRulesTest {

    private val lambdas = """
        package com.example;

        import java.util.ArrayList;
        import java.util.HashMap;
        import java.util.List;
        import java.util.Map;

        public class Outcomes {
            private final Map<String, List<String>> outcomes = new HashMap<>();

            public void record(final String change, final String outcome) {
                outcomes.computeIfAbsent(change, key -> new ArrayList<>()).add(outcome); // unused
                outcomes.computeIfAbsent(change, ignored -> new ArrayList<>()).add(outcome);
                outcomes.computeIfAbsent(change, _ -> new ArrayList<>()).add(outcome);
                outcomes.computeIfAbsent(change, name -> new ArrayList<>(List.of(name))).add(outcome);
                outcomes.forEach((name, lines) -> lines.add(outcome)); // unused
            }
        }
    """

    @Test
    fun `a lambda parameter never used is reported, unless it is named to say so`() {
        val unused = lambdas.trimIndent().lines().withIndex()
            .filter { (_, line) -> line.endsWith("// unused") }.map { (index, _) -> index + 1 }
        assertThat(PmdRuns.failing("UnusedLambdaParameter", lambdas)).isEqualTo(unused)
    }
}
