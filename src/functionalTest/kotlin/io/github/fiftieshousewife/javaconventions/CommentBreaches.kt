package io.github.fiftieshousewife.javaconventions

/** Main-code samples of comments that say only what the code says, one breach of each rule. */
object CommentBreaches {

    val SAMPLES = mapOf(
        "com/example/Decider.java" to """
            package com.example;

            /** The deciders. */
            public class Decider {
                private int count;

                /**
                 * Whether a host may be reached, counting each time it is asked.
                 *
                 * @param host the host
                 * @return true when it may
                 */
                public boolean isAllowed(final String host) {
                    // increment the count
                    count++;
                    return host.length() > count;
                }
            }
        """,
    )

    /** What the sample makes PMD report. */
    val REPORTS = listOf(
        "\tJavadocSaysOnlyTheName:\t", "\tParamTagSaysOnlyTheName:\t", "\tCommentSaysOnlyTheCode:\t",
    )
}
