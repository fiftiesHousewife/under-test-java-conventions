package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class PackageCycleCheckTest {

    private val settings = """
        package com.example;

        import com.example.json.Json;

        public class Settings {
            public String text() {
                return Json.quoted("name");
            }
        }
    """

    private val json = """
        package com.example.json;

        import com.example.Settings;

        public final class Json {
            private Json() {
            }

            public static String quoted(final String text) {
                return '"' + text + '"';
            }

            public static String of(final Settings settings) {
                return settings.text();
            }
        }
    """

    private val oneWayJson = """
        package com.example.json;

        public final class Json {
            private Json() {
            }

            public static String quoted(final String text) {
                return '"' + text + '"';
            }
        }
    """

    @Test
    fun `two packages importing each other fail`(@TempDir dir: File) {
        val result = SampleProject(dir).main("com/example/Settings.java", settings)
            .main("com/example/json/Json.java", json)
            .buildAndFail("checkPackageCycles")
        assertThat(result.output)
            .contains("Packages com.example, com.example.json in main import each other, in a cycle")
    }

    @Test
    fun `packages importing one way pass`(@TempDir dir: File) {
        val result = SampleProject(dir).main("com/example/Settings.java", settings)
            .main("com/example/json/Json.java", oneWayJson)
            .build("checkPackageCycles")
        assertThat(result.task(":checkPackageCycles")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }
}
