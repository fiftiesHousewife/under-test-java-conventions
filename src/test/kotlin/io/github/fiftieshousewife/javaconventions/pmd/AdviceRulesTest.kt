package io.github.fiftieshousewife.javaconventions.pmd

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AdviceRulesTest {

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
                final List<String> out = new ArrayList<>();
                for (final String name : names) {
                    out.add(name.trim());
                }
                return out;
            }

            public String first(final List<String> names) {
                for (final String name : names) {
                    if (!name.isEmpty()) {
                        return name;
                    }
                }
                return "";
            }

            public int total(final List<Integer> values) {
                int sum = 0;
                for (final int value : values) {
                    sum += value;
                }
                return sum;
            }

            public void read(final List<Path> paths) throws IOException {
                for (final Path path : paths) {
                    Files.readString(path);
                }
            }

            public String joined(final List<String> names) {
                final StringBuilder text = new StringBuilder();
                for (final String name : names) {
                    text.append(name).append(',');
                }
                return text.toString();
            }

            public void split(final List<String> names, final List<String> few, final Map<String, String> all) {
                for (final String name : names) {
                    few.add(name);
                    all.put(name, name);
                }
            }

            public void counted(final List<String> names) {
                for (final String name : names) {
                    final Runnable each = () -> {
                        return;
                    };
                    each.run();
                }
            }
        }
    """

    private val lookups = """
        package com.example;

        import java.util.Map;

        public class Lookups {
            public int twice(final Map<String, Integer> counts, final String name) {
                return counts.get(name) == null ? 0 : counts.get(name) * 2 + counts.get(name);
            }

            public int once(final Map<String, Integer> counts, final String name) {
                return counts.getOrDefault(name, 0) + counts.get("other");
            }

            public int calls(final Map<String, Integer> counts, final String name) {
                return counts.get(name.trim()) + counts.get(name.trim());
            }
        }
    """

    @Test
    fun `only the for-each loops worth a stream are advised`() {
        assertThat(PmdRuns.advice("PreferStreamsToForEachLoops", loops)).containsExactly(13, 58)
    }

    @Test
    fun `a lookup with plain arguments made twice is advised once, at its second appearance`() {
        assertThat(PmdRuns.advice("RepeatedLookup", lookups)).containsExactly(7)
    }
}
