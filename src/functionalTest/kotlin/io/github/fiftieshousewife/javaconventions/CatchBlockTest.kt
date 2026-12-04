package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import org.junit.jupiter.api.io.TempDir
import java.io.File

class CatchBlockTest {

    private val saysWhy = """
        package com.example;

        import java.io.IOException;
        import java.io.InputStream;

        public class Quiet {
            public int parse(final String text) {
                try {
                    return Integer.parseInt(text);
                } catch (final NumberFormatException e) {
                    // Not a number: the default stands.
                }
                return 0;
            }

            public void close(final InputStream in) {
                try {
                    in.close();
                } catch (final IOException e) {
                    // Closing after everything was read: nothing is lost.
                }
            }
        }
    """

    @Test
    fun `a catch block doing nothing that says why in a comment passes every check`(@TempDir dir: File) {
        val checks = listOf(":checkstyleMain", ":pmdMain", ":spotbugsMain")
        val result = SampleProject(dir).main("com/example/Quiet.java", saysWhy)
            .build(*checks.map { it.drop(1) }.toTypedArray())
        assertAll(
            checks.map { task ->
                Executable { assertThat(result.task(task)?.outcome).`as`(task).isEqualTo(TaskOutcome.SUCCESS) }
            },
        )
    }
}
