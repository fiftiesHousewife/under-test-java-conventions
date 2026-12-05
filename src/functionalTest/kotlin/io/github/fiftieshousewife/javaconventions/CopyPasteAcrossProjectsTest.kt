package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** A build of two projects applying the plugin, the root applying none, as a multi-project build often is. */
class CopyPasteAcrossProjectsTest {

    // About 60 tokens: over the threshold of 50.
    private fun scorer(pkg: String) = """
        package com.example.$pkg;

        public class Scorer {
            public int score(final int a, final int b) {
                final int sum = a + b;
                final int product = a * b;
                final int difference = sum - product;
                final int total = sum + product;
                return difference > total ? difference - total : total - difference;
            }
        }
    """

    private fun twoProjects(dir: File, second: String): SampleProject = SampleProject(dir).apply {
        write("build.gradle.kts", "plugins {\n    id(\"io.github.fiftieshousewife.java-conventions\") apply false\n}\n")
        file("settings.gradle.kts").appendText("\ninclude(\"first\", \"second\")\n")
        listOf("first", "second").forEach { name ->
            write("$name/build.gradle.kts", "plugins {\n    id(\"io.github.fiftieshousewife.java-conventions\")\n}\n")
        }
        write("first/src/main/java/com/example/first/Scorer.java", scorer("first"))
        write("second/src/main/java/com/example/second/Scorer.java", second)
    }

    @Test
    fun `code copied from one project into another fails`(@TempDir dir: File) {
        val result = twoProjects(dir, scorer("second")).buildAndFail(":first:cpdAcrossProjects")
        assertThat(result.output).contains("duplication in the following files")
    }

    @Test
    fun `each project's own copy-paste check passes, as it sees only its own code`(@TempDir dir: File) {
        val result = twoProjects(dir, scorer("second")).build(":first:cpdCheck", ":second:cpdCheck")
        assertThat(result.task(":second:cpdCheck")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    @Test
    fun `only the first project applying the plugin checks across projects`(@TempDir dir: File) {
        val result = twoProjects(dir, scorer("second")).buildAndFail("cpdAcrossProjects", "--continue")
        assertThat(result.task(":second:cpdAcrossProjects")?.outcome).isEqualTo(TaskOutcome.SKIPPED)
    }

    @Test
    fun `a project with copiesAcrossProjects off is left out of the check across projects`(@TempDir dir: File) {
        val project = twoProjects(dir, scorer("second"))
        project.file("second/build.gradle.kts").appendText("underTest { copiesAcrossProjects = false }\n")
        val result = project.build(":first:cpdAcrossProjects", ":second:cpdCheck")
        assertThat(result.task(":first:cpdAcrossProjects")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }
}
