package io.github.fiftieshousewife.javaconventions.pmd

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class TestRulesTest {

    private val publicTests = """
        package com.example;

        import org.jetbrains.lincheck.datastructures.Operation;
        import org.junit.jupiter.api.Test;

        public class BasketTest {
            @Test
            void totals() {
            }
        }

        public class BoxOfficeLincheckTest {
            private int sold;

            @Operation
            public void sell() {
                sold++;
            }

            @Test
            void isLinearizable() {
            }
        }
    """

    @Test
    fun `a public JUnit 5 test is reported, and a Lincheck test, which must be public, is not`() {
        assertThat(PmdRuns.failing("JUnitJupiterTestShouldBePackagePrivate", publicTests)).containsExactly(6)
    }
}
