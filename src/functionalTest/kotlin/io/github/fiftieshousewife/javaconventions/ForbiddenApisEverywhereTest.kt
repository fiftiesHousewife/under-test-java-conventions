package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** The bundled signatures, such as jdk-unsafe's String.format without a Locale, in every source set. */
class ForbiddenApisEverywhereTest {

    private val format = """
        package com.example;

        public class Formats {
            public String hex(final int c) {
                return String.format("%04x", c);
            }
        }
    """

    @Test
    fun `every source set, even one compiled for Java 8 or added after the plugin, is checked`(@TempDir dir: File) {
        val checks = listOf(
            ":forbiddenApisMain", ":forbiddenApisTest", ":forbiddenApisIntegrationTest", ":forbiddenApisAcceptanceTest",
        )
        val project = SampleProject(dir).buildScript(
            """
            sourceSets.create("acceptanceTest")
            tasks.named<JavaCompile>("compileJava") { options.release = 8 }
            """,
        )
        listOf("main", "test", "integrationTest", "acceptanceTest").forEach { sourceSet ->
            project.write("src/$sourceSet/java/com/example/Formats.java", format)
        }
        val result = project.buildAndFail(*checks.map { it.drop(1) }.toTypedArray(), "--continue")
        assertAll(
            checks.map { task ->
                Executable { assertThat(result.task(task)?.outcome).`as`(task).isEqualTo(TaskOutcome.FAILED) }
            },
        )
    }
}
