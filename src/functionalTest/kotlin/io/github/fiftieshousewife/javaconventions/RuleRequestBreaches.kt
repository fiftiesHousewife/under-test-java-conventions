package io.github.fiftieshousewife.javaconventions

/**
 * Main-code samples for the rules on unused code, names, catch blocks, arrays, order, Javadoc, regular expressions and
 * comparisons, one breach each.
 */
object RuleRequestBreaches {

    val SAMPLES = mapOf(
        "com/example/Qualified.java" to """
            package com.example;

            public class Qualified {
                public java.util.Locale locale() {
                    return java.util.Locale.ROOT;
                }
            }
        """,
        "com/example/Imported.java" to """
            package com.example;

            import java.util.List;

            public class Imported {
                public java.util.List<String> none() {
                    return List.of();
                }
            }
        """,
        "com/example/UnusedParts.java" to """
            package com.example;

            public class UnusedParts {
                private final int spareField = 1;

                public int answer() {
                    final int spare = 2;
                    int overwritten = 3;
                    overwritten = 4;
                    return twice(overwritten, 3);
                }

                private int twice(final int value, final int factor) {
                    return value * 2;
                }

                private int neverCalled() {
                    return 5;
                }
            }
        """,
        "com/example/Closer.java" to """
            package com.example;

            import java.io.IOException;
            import java.io.InputStream;
            import java.nio.file.Files;
            import java.nio.file.Path;

            public class Closer {
                public int first(final Path path) throws IOException {
                    final InputStream in = Files.newInputStream(path);
                    try {
                        return in.read();
                    } finally {
                        in.close();
                    }
                }
            }
        """,
        "com/example/Caught.java" to """
            package com.example;

            public class Caught {
                private final Caught fallback = this;

                public int parse(final String text) {
                    try {
                        return Integer.parseInt(text);
                    } catch (final NumberFormatException e) {
                        fallback.getText();
                    }
                    return 0;
                }

                public String getText() {
                    return "0";
                }

                public int parseOrZero(final String text) {
                    try {
                        return Integer.parseInt(text);
                    } catch (final NumberFormatException e) {
                    }
                    return 0;
                }
            }
        """,
        "com/example/Positional.java" to """
            package com.example;

            public class Positional {
                public String describe(final String[] values) {
                    return values[0] + " " + values[1] + " " + values[2];
                }
            }
        """,
        "com/example/Outcomes.java" to """
            package com.example;

            import java.util.ArrayList;
            import java.util.HashMap;
            import java.util.List;
            import java.util.Map;

            public class Outcomes {
                private final Map<String, List<String>> lines = new HashMap<>();

                public void record(final String change, final String outcome) {
                    lines.computeIfAbsent(change, key -> new ArrayList<>()).add(outcome);
                }
            }
        """,
        "com/example/Ordered.java" to """
            package com.example;

            public class Ordered {
                private final int count = 2;
                private static final int MOST = 3;

                public int left() {
                    return MOST - count;
                }
            }
        """,
        "com/example/Documented.java" to """
            package com.example;

            public class Documented {
                /**
                 * Adds one.
                 *
                 * @param count what no parameter is called
                 */
                public int next(final int value) {
                    /** Not documenting anything. */
                    final int one = 1;
                    return value + one;
                }
            }
        """,
        "com/example/Simpler.java" to """
            package com.example;

            import java.math.BigDecimal;
            import java.util.regex.Pattern;

            public class Simpler {
                private static final Pattern CLOSED = Pattern.compile("\\{x\\}");

                public boolean positive(final BigDecimal value) {
                    return value.signum() >= -1 && CLOSED.matcher(value.toPlainString()).matches();
                }
            }
        """,
    )

    /** What each sample makes Checkstyle or PMD report. */
    val REPORTS = listOf(
        "FullyQualifiedNameWhereAnImportBelongs", "UnnecessaryFullyQualifiedName", "UnusedPrivateField",
        "UnusedLocalVariable", "UnusedAssignment", "UnusedFormalParameter", "UnusedPrivateMethod",
        "UseTryWithResources", "GetterCallDoesNothing", "[EmptyCatchBlock]", "ArrayAsParameterObject",
        "[DeclarationOrder]", "[JavadocMethod]", "[InvalidJavadocPosition]", "UnusedLambdaParameter",
        "RegularExpressionCanBeSimpler", "ComparisonAlwaysTheSame",
    )
}
