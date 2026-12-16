package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** Java is laid out as Palantir Java Format lays it out (record 0083), unless a repo leaves it out (record 0084). */
class FormatTest {

    @Test
    fun `code laid out otherwise fails check`(@TempDir dir: File) {
        val result = unformatted(dir).buildAndFail("check")
        assertThat(result.output).contains("spotlessJavaCheck", "Greeting.java")
    }

    @Test
    fun `spotlessApply lays the code out so that check passes`(@TempDir dir: File) {
        val project = unformatted(dir)
        project.build("spotlessApply")
        assertThat(project.build("check").task(":check")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    @Test
    fun `with underTest format false, check leaves the layout out`(@TempDir dir: File) {
        val result = unformatted(dir).buildScript("underTest { format = false }").build("check")
        assertThat(result.task(":spotlessJavaCheck")).isNull()
    }

    @Test
    fun `generated code under the build folder is left as generated`(@TempDir dir: File) {
        val result = CleanSample.into(SampleProject(dir))
            .write("build/generated/sources/made/com/example/Made.java", GREETING.replace("Greeting", "Made"))
            .buildScript("sourceSets.main { java.srcDir(\"build/generated/sources/made\") }")
            .build("spotlessCheck")
        assertThat(result.task(":spotlessCheck")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    @Test
    fun `lines between spotless off and on are left as written`(@TempDir dir: File) {
        val result = CleanSample.into(SampleProject(dir)).main("com/example/Table.java", TABLE).build("spotlessCheck")
        assertThat(result.task(":spotlessCheck")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    private companion object {
        // The clean sample's class, its method's body indented by six spaces, not eight.
        val GREETING = CleanSample.GREETING.replace("            return", "          return")

        const val TABLE = """
            package com.example;

            public class Table {
                // spotless:off
                public static final int[][] CELLS = {
                    {1,  2},
                    {10, 20},
                };
                // spotless:on
            }
        """

        fun unformatted(dir: File): SampleProject =
            CleanSample.into(SampleProject(dir)).main("com/example/Greeting.java", GREETING)
    }
}
