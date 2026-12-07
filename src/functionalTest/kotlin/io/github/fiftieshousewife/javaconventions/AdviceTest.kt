package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** The advice: reported, never failing the build. */
class AdviceTest {

    // One loop worth a stream, and one of each kind of loop clearer as it is.
    private val loops = """
        package com.example;

        import java.io.IOException;
        import java.nio.file.Files;
        import java.nio.file.Path;
        import java.util.ArrayList;
        import java.util.List;
        import java.util.Map;

        public class Loops {
            public List<String> trimmed(final List<String> names) {
                final List<String> trimmed = new ArrayList<>();
                for (final String name : names) {
                    trimmed.add(name.trim());
                }
                return trimmed;
            }

            public String firstLong(final List<String> names) {
                for (final String name : names) {
                    if (name.length() > 3) {
                        return name;
                    }
                }
                return "";
            }

            public int letters(final List<String> names) {
                int total = 0;
                for (final String name : names) {
                    total += name.length();
                }
                return total;
            }

            public long sizes(final List<Path> paths) throws IOException {
                final List<Long> sizes = new ArrayList<>();
                for (final Path path : paths) {
                    sizes.add(Files.size(path));
                }
                return sizes.size();
            }

            public String joined(final List<String> names) {
                final StringBuilder out = new StringBuilder();
                for (final String name : names) {
                    out.append(name).append(';');
                }
                return out.toString();
            }

            public int split(final Map<String, Integer> counts, final List<String> names) {
                final List<String> shortNames = new ArrayList<>();
                final List<String> longNames = new ArrayList<>();
                for (final String name : names) {
                    (name.length() > 3 ? longNames : shortNames).add(name);
                    counts.put(name, name.length());
                }
                return shortNames.size() + longNames.size();
            }
        }
    """

    private val lookups = """
        package com.example;

        import java.util.Map;

        public class Lookups {
            public int twice(final Map<String, Integer> counts, final String name) {
                return counts.get(name) == null ? 0 : counts.get(name) * 2;
            }

            public String[] words(final String text) {
                return text.split("\\s+");
            }

            public String[] fields(final String text) {
                return text.split(",");
            }
        }
    """

    // One stream opened and never closed, and one closed by try-with-resources.
    private val resources = """
        package com.example;

        import java.io.FileInputStream;
        import java.io.IOException;
        import java.io.InputStream;

        public class Resources {
            public int leaked(final String path) throws IOException {
                final InputStream in = new FileInputStream(path);
                return in.read();
            }

            public int closed(final String path) throws IOException {
                try (InputStream in = new FileInputStream(path)) {
                    return in.read();
                }
            }
        }
    """

    private fun advice(project: SampleProject): String = project.file("build/reports/pmd/advice.xml").readText()

    @Test
    fun `only the for-each loop worth a stream is advised`(@TempDir dir: File) {
        val project = SampleProject(dir).main("com/example/Loops.java", loops)
        project.build("pmdAdvice")
        assertThat(Regex("rule=\"PreferStreamsToForEachLoops\"").findAll(advice(project)).count()).isEqualTo(1)
    }

    @Test
    fun `a lookup made twice in a method is advised once`(@TempDir dir: File) {
        val project = SampleProject(dir).main("com/example/Lookups.java", lookups)
        project.build("pmdAdvice")
        assertThat(Regex("rule=\"RepeatedLookup\"").findAll(advice(project)).count()).isEqualTo(1)
    }

    @Test
    fun `a split by a regular expression is advised, and one by a plain character is not`(@TempDir dir: File) {
        val project = SampleProject(dir).main("com/example/Lookups.java", lookups)
        project.build("pmdAdvice")
        assertThat(Regex("rule=\"SplitCompilesARegularExpression\"").findAll(advice(project)).count()).isEqualTo(1)
    }

    @Test
    fun `a resource never closed is advised, and one closed by try-with-resources is not`(@TempDir dir: File) {
        val project = SampleProject(dir).main("com/example/Resources.java", resources)
        project.build("pmdAdvice")
        assertThat(Regex("rule=\"CloseResource\"").findAll(advice(project)).count()).isEqualTo(1)
    }

    @Test
    fun `the paths in adviceExcludes are left out of the advice`(@TempDir dir: File) {
        val project = SampleProject(dir).main("com/example/Loops.java", loops)
            .main("com/example/Lookups.java", lookups)
            .buildScript("underTest { adviceExcludes = listOf(\"**/Loops.java\") }")
        project.build("pmdAdvice")
        assertThat(advice(project)).doesNotContain("PreferStreamsToForEachLoops").contains("RepeatedLookup")
    }

    @Test
    fun `adviceExcludes can be a Gradle property`(@TempDir dir: File) {
        val project = SampleProject(dir).main("com/example/Loops.java", loops)
            .main("com/example/Lookups.java", lookups)
        project.build("pmdAdvice", "-PunderTest.adviceExcludes=**/Other.java, **/Loops.java")
        assertThat(advice(project)).doesNotContain("PreferStreamsToForEachLoops").contains("RepeatedLookup")
    }

    @Test
    fun `a copy too small to fail the build is advised, and the build passes`(@TempDir dir: File) {
        val result = SampleProject(dir)
            .main("com/example/First.java", smallCopy("First"))
            .main("com/example/Second.java", smallCopy("Second"))
            .build("cpdCheck", "cpdAdvice")
        assertThat(result.output)
            .contains("Copy-paste advice: 1 copy of 25 tokens or more; see build/reports/cpd/advice.txt")
    }

    @Test
    fun `a method only tests call is advised`(@TempDir dir: File) {
        val project = CleanSample.into(SampleProject(dir))
        project.build("testOnlyCodeAdvice")
        assertThat(project.file("build/reports/advice/test-only-code.txt").readText())
            .contains("src/main/java/com/example/Greeting.java: greet is called only by tests")
    }

    @Test
    fun `a public class only its own package uses is advised to be package-private`(@TempDir dir: File) {
        val project = CleanSample.into(SampleProject(dir))
        project.build("packagePrivacyAdvice")
        assertThat(project.file("build/reports/advice/package-privacy.txt").readText())
            .contains("com.example.Greeting could be package-private")
    }

    // About 30 tokens: over the advice's 25, under the 50 that fail.
    private fun smallCopy(name: String) = """
        package com.example;

        public class $name {
            public int score(final int a, final int b) {
                final int sum = a + b;
                return sum > b ? sum - b : b - sum;
            }
        }
    """
}
