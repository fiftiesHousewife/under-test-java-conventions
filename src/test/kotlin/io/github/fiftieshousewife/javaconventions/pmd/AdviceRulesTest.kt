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

    // Each loop marked "advised" is worth a stream; the others stay loops.
    private val moreLoops = """
        package com.example;

        import java.util.List;

        public class MoreLoops {
            private int seen;

            public void stops(final List<String> names) {
                for (final String name : names) {
                    if (name.isEmpty()) {
                        break;
                    }
                }
            }

            public void skips(final List<String> names) {
                for (final String name : names) {
                    if (name.isEmpty()) {
                        continue;
                    }
                    seen++;
                }
            }

            public void refuses(final List<String> names) {
                for (final String name : names) {
                    if (name.isEmpty()) {
                        throw new IllegalArgumentException("a name is empty");
                    }
                }
            }

            public void countsInAField(final List<String> names) {
                for (final String name : names) { // advised
                    this.seen = name.length();
                }
            }

            public void fillsAnArray(final List<String> names, final int[] lengths) {
                for (final String name : names) { // advised
                    lengths[0] = name.length();
                }
            }

            public void keepsItsOwn(final List<String> names) {
                for (final String name : names) { // advised
                    int length = 0;
                    length = name.length();
                }
            }

            public void doesThreeThings(final List<String> names) {
                for (final String name : names) {
                    final int length = name.length();
                    seen += length;
                    System.identityHashCode(length);
                }
            }

            public void pairs(final List<String> names, final List<String> others) {
                for (final String name : names) {
                    for (final String other : others) { // advised
                        System.identityHashCode(name + other);
                    }
                }
            }

            public String appends(final List<String> names) {
                final StringBuilder text = new StringBuilder();
                for (final String name : names)
                    text.append(name);
                return text.toString();
            }

            public void appendsToTwo(final List<String> names, final StringBuilder a, final StringBuilder b) {
                for (final String name : names) { // advised
                    a.append(name);
                    b.append(name);
                }
            }

            public void doesNothing(final List<String> names) {
                for (final String name : names) { // advised
                }
            }
        }
    """

    @Test
    fun `loops that exit early, keep a value or build one string stay loops, and the rest are advised`() {
        val advised = moreLoops.trimIndent().lines().withIndex()
            .filter { (_, line) -> line.endsWith("// advised") }.map { (index, _) -> index + 1 }
        assertThat(PmdRuns.advice("PreferStreamsToForEachLoops", moreLoops)).isEqualTo(advised)
    }

    private val splits = """
        package com.example;

        import java.io.File;
        import java.util.regex.Pattern;

        public class Splits {
            private static final String COMMA = ",";

            public void all(final String text) {
                text.split(",");
                text.split(COMMA);
                text.split(File.pathSeparator);
                text.split(File.separator);
                text.split("\\.");
                text.split("\\s+"); // advised
                text.split(Pattern.quote(COMMA)); // advised
            }
        }
    """

    @Test
    fun `a split by a regular expression is advised, and not one by a plain character, constant or File's`() {
        val advised = splits.trimIndent().lines().withIndex()
            .filter { (_, line) -> line.endsWith("// advised") }.map { (index, _) -> index + 1 }
        assertThat(PmdRuns.advice("SplitCompilesARegularExpression", splits)).isEqualTo(advised)
    }

    private val lookupsAroundAChange = """
        package com.example;

        import java.nio.file.Files;
        import java.nio.file.Path;

        public class Lookups {
            public long sizes(final Path folder, final Runnable change) throws java.io.IOException {
                final long before = Files.size(folder.resolve("a"));
                change.run();
                final long after = Files.size(folder.resolve("a"));
                final Path b = folder.resolve("b");
                final Path again = folder.resolve("b");
                return before + after + b.hashCode() + again.hashCode();
            }
        }
    """

    @Test
    fun `a lookup repeated after a statement that may change what it finds is not advised`() {
        assertThat(PmdRuns.advice("RepeatedLookup", lookupsAroundAChange)).containsExactly(12)
    }
}
