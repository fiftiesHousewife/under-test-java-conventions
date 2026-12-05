package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * The bundled signatures, such as jdk-unsafe's String.format without a Locale, in every source set; and a use marked
 * deliberate.
 */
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

    @Test
    fun `a use marked with the repo's own SuppressForbidden annotation passes`(@TempDir dir: File) {
        val result = SampleProject(dir)
            .main(
                "com/example/quality/SuppressForbidden.java",
                """
                package com.example.quality;

                import java.lang.annotation.ElementType;
                import java.lang.annotation.Retention;
                import java.lang.annotation.RetentionPolicy;
                import java.lang.annotation.Target;

                @Retention(RetentionPolicy.CLASS)
                @Target({ElementType.METHOD, ElementType.TYPE})
                public @interface SuppressForbidden {
                }
                """,
            )
            .main(
                "com/example/Formats.java",
                """
                package com.example;

                import com.example.quality.SuppressForbidden;

                public class Formats {
                    @SuppressForbidden
                    public String hex(final int c) {
                        return String.format("%04x", c);
                    }
                }
                """,
            )
            .build("forbiddenApisMain", "--configuration-cache")
        assertThat(result.task(":forbiddenApisMain")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    @Test
    fun `the bundled JDK signatures are checked with the configuration cache too`(@TempDir dir: File) {
        val result = SampleProject(dir).main("com/example/Formats.java", format)
            .buildAndFail("forbiddenApisMain", "--configuration-cache")
        assertThat(result.output).contains("java.lang.String#format(java.lang.String,java.lang.Object[])")
    }

    @Test
    fun `the JDK's exported HTTP server is allowed, and its internal classes are not`(@TempDir dir: File) {
        val result = SampleProject(dir).main(
            "com/example/Serve.java",
            """
            package com.example;

            import com.sun.net.httpserver.HttpServer;
            import java.io.IOException;
            import java.net.InetSocketAddress;

            public class Serve {
                public HttpServer start() throws IOException {
                    return HttpServer.create(new InetSocketAddress(0), 0);
                }

                public sun.misc.Unsafe unsafe() {
                    return null;
                }
            }
            """,
        ).buildAndFail("forbiddenApisMain")
        assertThat(result.output).contains("sun.misc.Unsafe").doesNotContain("com.sun.net.httpserver")
    }
}
