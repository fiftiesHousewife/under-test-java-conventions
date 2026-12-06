package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** Error Prone in javac, with a chosen few of its warnings as errors, and NullAway in code marked @NullMarked. */
class ErrorProneTest {

    private val breaches = """
        package com.example;

        import org.jspecify.annotations.NullMarked;
        import org.jspecify.annotations.Nullable;

        @NullMarked
        public class Breaches {
            enum Colour { RED, GREEN, BLUE }

            private int last;

            public void ignores(final String text) {
                text.trim();
            }

            public void number(final Colour colour) {
                switch (colour) {
                    case RED -> last = 1;
                    case GREEN -> last = 2;
                }
            }

            public void prints(final String text) {
                try {
                    last = Integer.parseInt(text);
                } catch (NumberFormatException wrong) {
                    wrong.printStackTrace();
                }
            }

            public int length(final @Nullable String text) {
                return text.length() + last;
            }

            public String named(final Colour colour) {
                switch (colour) {
                    case RED:
                        return "red";
                    case GREEN:
                        return "green";
                    default:
                        return "blue";
                }
            }
        }
    """

    // Not @NullMarked, so NullAway leaves it alone; and nothing Error Prone reports as an error.
    private val unmarked = """
        package com.example;

        public class Unmarked {
            public int length(final String text) {
                return text == null ? 0 : text.length();
            }
        }
    """

    @Test
    fun `each check reports the breach made for it`(@TempDir dir: File) {
        val output = SampleProject(dir).main("com/example/Breaches.java", breaches).buildAndFail("compileJava").output
        assertAll(
            listOf(
                "[ReturnValueIgnored]", "[MissingCasesInEnumSwitch]", "[CatchAndPrintStackTrace]", "[NullAway]",
                "[StatementSwitchToExpressionSwitch]",
            )
                .map { check -> Executable { assertThat(output).contains(check) } },
        )
    }

    @Test
    fun `code not marked @NullMarked compiles`(@TempDir dir: File) {
        val result = SampleProject(dir).main("com/example/Unmarked.java", unmarked).build("compileJava")
        assertThat(result.task(":compileJava")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    @Test
    fun `with codeStyle NONE, Error Prone doesn't run`(@TempDir dir: File) {
        val result = SampleProject(dir).main("com/example/Breaches.java", breaches)
            .build("compileJava", "-PunderTest.codeStyle=NONE")
        assertThat(result.task(":compileJava")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }
}
