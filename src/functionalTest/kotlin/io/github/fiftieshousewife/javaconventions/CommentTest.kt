package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import org.junit.jupiter.api.io.TempDir
import java.io.File

class CommentTest {

    // Comments that say more than the code: a @param tag left out, one that says more than its name, and comments
    // saying why, on their own line and after code.
    private val saysMore = """
        package com.example;

        /** Counts the words of a text, ignoring case. */
        public class Words {
            private int seen;

            /**
             * Counts a word once, however often it is added.
             *
             * @param word compared ignoring case, so "Hello" and "hello" are one word
             * @return whether it was new
             */
            public boolean add(final String word) {
                // Callers rely on each word being counted once.
                seen += word.isEmpty() ? 0 : 1;
                return seen > 0; // false only before the first word
            }

            /**
             * How many words have been added, each counted once.
             */
            public int count(final boolean includingEmpty) {
                return includingEmpty ? seen + 1 : seen;
            }
        }
    """

    @Test
    fun `comments that say more than the code, and Javadoc without a param tag, pass every check`(@TempDir dir: File) {
        val checks = listOf(":checkstyleMain", ":pmdMain")
        val result = SampleProject(dir).main("com/example/Words.java", saysMore)
            .build(*checks.map { it.drop(1) }.toTypedArray())
        assertAll(
            checks.map { task ->
                Executable { assertThat(result.task(task)?.outcome).`as`(task).isEqualTo(TaskOutcome.SUCCESS) }
            },
        )
    }
}
