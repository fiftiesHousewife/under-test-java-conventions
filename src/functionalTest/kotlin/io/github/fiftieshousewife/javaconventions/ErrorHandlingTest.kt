package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** Errors handled with their cause kept, and tests that run and check something: a breach of each rule. */
class ErrorHandlingTest {

    private val errors = """
        package com.example;

        import java.io.IOException;
        import java.nio.file.Files;
        import java.nio.file.Path;

        public class Errors {
            public String read(final Path path) {
                try {
                    return Files.readString(path);
                } catch (IOException e) {
                    throw new IllegalStateException("can't read " + path);
                }
            }

            public void fail() {
                throw new RuntimeException("failed");
            }

            public int parse(final String text) {
                try {
                    return Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    throw e;
                }
            }

            public boolean isNothing(final String text) {
                return text.equals(null);
            }

            public String toString() {
                return "errors";
            }
        }
    """

    private val tests = """
        package com.example;

        import static org.junit.jupiter.api.Assertions.assertTrue;

        import org.junit.jupiter.api.Test;

        public class ErrorsTest {
            @Test
            void alwaysPasses() {
                assertTrue(true);
            }

            public void testNeverRuns() {
                assertTrue(new Errors().isNothing("x"));
            }
        }
    """

    private val catchesAll = """
        package com.example;

        public class Guard {
            public int parse(final String text) {
                try {
                    return Integer.parseInt(text);
                } catch (RuntimeException notANumber) {
                    return 0;
                }
            }
        }
    """

    @Test
    fun `each rule reports the breach made for it`(@TempDir dir: File) {
        val output = SampleProject(dir).main("com/example/Errors.java", errors)
            .test("com/example/ErrorsTest.java", tests)
            .buildAndFail("pmdMain", "pmdTest", "--continue").output
        assertAll(
            listOf(
                "PreserveStackTrace", "AvoidThrowingRawExceptionTypes", "AvoidRethrowingException", "EqualsNull",
                "MissingOverride", "JUnitJupiterTestShouldBePackagePrivate", "DetachedTestCase",
                "UnitTestShouldUseTestAnnotation", "UnnecessaryBooleanAssertion",
            ).map { rule -> Executable { assertThat(output).contains("\t$rule:\t") } },
        )
    }

    @Test
    fun `catching RuntimeException is advice, never failing the build`(@TempDir dir: File) {
        val project = SampleProject(dir).main("com/example/Guard.java", catchesAll)
        project.build("pmdAdvice")
        assertThat(project.file("build/reports/pmd/advice.xml").readText())
            .contains("rule=\"AvoidCatchingGenericException\"")
    }
}
