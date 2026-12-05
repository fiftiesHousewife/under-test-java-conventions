package io.github.fiftieshousewife.javaconventions.pmd

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CommentRulesTest {

    private val restating = """
        package com.example;

        /** The deciders. */
        public class Decider {
            private int count;

            /** A decider. */
            public Decider() {
                count = 0;
            }

            /**
             * Whether a host may be reached, counting each time it is asked.
             *
             * @param host the host
             * @param retries how often to try again before giving up
             * @return true when it may
             */
            public boolean isAllowed(final String host, final int retries) {
                // increment the count
                count++;
                return host.length() + retries > count; // count
            }

            /** {@inheritDoc} */
            @Override
            public String toString() {
                // TODO count
                return "decider";
            }
        }
    """

    private val sayingMore = """
        package com.example;

        /** Counts the words of a text, ignoring case. */
        public class Words {
            private int seen;

            /**
             * Counts a word once, however often it is added.
             *
             * @param word compared ignoring case, so "Hello" and "hello" are one word
             */
            public void add(final String word) {
                // Callers rely on each word being counted once.
                // An empty word counts as none.
                seen += word.isEmpty() ? 0 : 1;
            }
        }
    """

    @Test
    fun `a Javadoc first sentence repeating the name it documents is reported`() {
        assertThat(PmdRuns.failing("JavadocSaysOnlyTheName", restating)).containsExactly(4, 8)
    }

    @Test
    fun `a param tag repeating its parameter is reported, and one saying more is not`() {
        assertThat(PmdRuns.failing("ParamTagSaysOnlyTheName", restating)).containsExactly(19)
    }

    @Test
    fun `a line comment repeating the code under or before it is reported, and a TODO is not`() {
        assertThat(PmdRuns.failing("CommentSaysOnlyTheCode", restating)).containsExactly(20, 22)
    }

    // A comment is about the next line of code, past blank lines and other comments; one at the end of the file is
    // about nothing, so says more than it.
    private val spaced = """
        package com.example;

        public class Counter {
            private int count;

            public void add() {
                // count

                // increment the count
                count++;
            }
        }
        // the end
    """

    @Test
    fun `a comment is compared with the next code, past blank lines and comments, and one at the end with none`() {
        assertThat(PmdRuns.failing("CommentSaysOnlyTheCode", spaced)).containsExactly(7, 9)
    }

    @Test
    fun `comments that say more than the code are not reported`() {
        assertThat(
            listOf("JavadocSaysOnlyTheName", "ParamTagSaysOnlyTheName", "CommentSaysOnlyTheCode")
                .flatMap { PmdRuns.failing(it, sayingMore) },
        ).isEmpty()
    }
}
